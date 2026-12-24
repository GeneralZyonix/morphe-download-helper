package be.alterra.morphehelper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/** JVM tests for the dpaste.com upload client. */
public class DpasteUploaderTest {

    private static final class Response {
        final int status;
        final String body;
        final String location;

        Response(int status, String body, String location) {
            this.status = status;
            this.body = body;
            this.location = location;
        }
    }

    private interface Handler {
        Response handle(String body, Map<String, String> headers);
    }

    /** Minimal one-request HTTP server using only java.net, available in Android unit tests. */
    private static final class TestServer implements Closeable {
        private final ServerSocket socket;
        private final Thread thread;
        private final AtomicReference<Throwable> failure = new AtomicReference<>();

        TestServer(Handler handler) throws IOException {
            socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
            thread = new Thread(() -> {
                try (Socket client = socket.accept()) {
                    InputStream input = new BufferedInputStream(client.getInputStream());
                    String requestLine = readLine(input);
                    if (requestLine == null || !requestLine.startsWith("POST /api/v2/ ")) {
                        throw new IOException("Unexpected request line: " + requestLine);
                    }
                    Map<String, String> headers = new LinkedHashMap<>();
                    String line;
                    while ((line = readLine(input)) != null && !line.isEmpty()) {
                        int colon = line.indexOf(':');
                        if (colon > 0) {
                            headers.put(line.substring(0, colon).trim().toLowerCase(Locale.US),
                                    line.substring(colon + 1).trim());
                        }
                    }
                    int length = Integer.parseInt(
                            headers.getOrDefault("content-length", "0"));
                    byte[] bytes = new byte[length];
                    int read = 0;
                    while (read < length) {
                        int count = input.read(bytes, read, length - read);
                        if (count < 0) {
                            throw new IOException("Unexpected end of request body");
                        }
                        read += count;
                    }
                    Response response = handler.handle(
                            new String(bytes, StandardCharsets.UTF_8), headers);
                    byte[] body = response.body.getBytes(StandardCharsets.UTF_8);
                    StringBuilder head = new StringBuilder();
                    head.append("HTTP/1.1 ").append(response.status).append(" Test\r\n");
                    head.append("Content-Type: text/plain; charset=utf-8\r\n");
                    head.append("Content-Length: ").append(body.length).append("\r\n");
                    if (response.location != null) {
                        head.append("Location: ").append(response.location).append("\r\n");
                    }
                    head.append("Connection: close\r\n\r\n");
                    OutputStream output = client.getOutputStream();
                    output.write(head.toString().getBytes(StandardCharsets.US_ASCII));
                    output.write(body);
                    output.flush();
                } catch (Throwable error) {
                    if (!socket.isClosed()) {
                        failure.set(error);
                    }
                }
            }, "dpaste-test-server");
            thread.setDaemon(true);
            thread.start();
        }

        String endpoint() {
            return "http://127.0.0.1:" + socket.getLocalPort() + "/api/v2/";
        }

        void verifyNoServerError() throws Exception {
            thread.join(2_000L);
            Throwable error = failure.get();
            if (error != null) {
                throw new AssertionError("Test server failed", error);
            }
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }

    private static String readLine(InputStream input) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int previous = -1;
        while (true) {
            int value = input.read();
            if (value < 0) {
                return line.size() == 0 ? null
                        : line.toString(StandardCharsets.US_ASCII.name());
            }
            if (previous == '\r' && value == '\n') {
                byte[] bytes = line.toByteArray();
                return new String(bytes, 0, bytes.length - 1,
                        StandardCharsets.US_ASCII);
            }
            line.write(value);
            previous = value;
        }
    }

    @Test
    public void uploadsSanitizedLogAsSevenDayTextPaste() throws Exception {
        AtomicReference<String> requestBody = new AtomicReference<>();
        AtomicReference<String> contentType = new AtomicReference<>();
        AtomicReference<String> userAgent = new AtomicReference<>();
        TestServer server = new TestServer((body, headers) -> {
            requestBody.set(body);
            contentType.set(headers.get("content-type"));
            userAgent.set(headers.get("user-agent"));
            return new Response(201, "https://dpaste.com/ABC23456\n",
                    "https://dpaste.com/ABC23456");
        });
        try {
            String url = DpasteUploader.uploadTo(server.endpoint(),
                    "Request line\nAuthorization: Bearer secret-token\nline=kept",
                    "Test log");
            assertEquals("https://dpaste.com/ABC23456", url);
            server.verifyNoServerError();
        } finally {
            server.close();
        }

        String decoded = URLDecoder.decode(
                requestBody.get(), StandardCharsets.UTF_8.name());
        assertTrue(decoded.contains("Sanitized helper log."));
        assertTrue(decoded.contains("line=kept"));
        assertFalse(decoded.contains("secret-token"));
        assertTrue(decoded.contains("syntax=text"));
        assertTrue(decoded.contains("expiry_days=7"));
        assertTrue(decoded.contains("title=Test log"));
        assertTrue(contentType.get()
                .startsWith("application/x-www-form-urlencoded"));
        assertTrue(userAgent.get().startsWith("Morphe-Download-Helper/"));
    }

    @Test
    public void usesLocationHeaderWhenResponseBodyIsEmpty() throws Exception {
        TestServer server = new TestServer((body, headers) ->
                new Response(201, "", "https://dpaste.com/XYZ23456"));
        try {
            assertEquals("https://dpaste.com/XYZ23456",
                    DpasteUploader.uploadTo(server.endpoint(),
                            "line", "Test log"));
            server.verifyNoServerError();
        } finally {
            server.close();
        }
    }

    @Test
    public void reportsRateLimitAndRejectsUnexpectedLinks() throws Exception {
        TestServer server = new TestServer((body, headers) ->
                new Response(429, "slow down", null));
        try {
            DpasteUploader.uploadTo(server.endpoint(), "line", "Test log");
            fail("Expected rate limit error");
        } catch (IOException error) {
            assertTrue(error.getMessage().toLowerCase().contains("rate limit"));
        } finally {
            server.close();
        }

        TestServer badLink = new TestServer((body, headers) ->
                new Response(201, "https://evil.example/ABC23456", null));
        try {
            DpasteUploader.uploadTo(badLink.endpoint(), "line", "Test log");
            fail("Expected invalid link error");
        } catch (IOException error) {
            assertTrue(error.getMessage().contains("did not return a link"));
        } finally {
            badLink.close();
        }
    }

    @Test
    public void rejectsEmptyAndOversizedLogs() throws Exception {
        try {
            DpasteUploader.prepareContent("  \n ");
            fail("Expected empty log error");
        } catch (IOException error) {
            assertTrue(error.getMessage().contains("empty"));
        }
        String huge = "x".repeat(DpasteUploader.MAX_CONTENT_BYTES + 1);
        try {
            DpasteUploader.prepareContent(huge);
            fail("Expected oversized log error");
        } catch (IOException error) {
            assertTrue(error.getMessage().contains("too large"));
        }
    }
}
