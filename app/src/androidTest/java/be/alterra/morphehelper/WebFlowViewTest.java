package be.alterra.morphehelper;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;
import android.widget.FrameLayout;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Smoke test for the extracted WebView engine and its callbacks. */
@RunWith(AndroidJUnit4.class)
public class WebFlowViewTest {

    @Test
    public void loadsPageAndForwardsCallbacks() throws Exception {
        try (ActivityScenario<MorphePreviewActivity> scenario =
                     ActivityScenario.launch(MorphePreviewActivity.class)) {
            CountDownLatch done = new CountDownLatch(1);
            AtomicBoolean started = new AtomicBoolean();
            AtomicReference<String> error = new AtomicReference<>();
            AtomicReference<WebFlowView> holder = new AtomicReference<>();

            scenario.onActivity(activity -> {
                FrameLayout container = new FrameLayout(activity);
                activity.setContentView(container);
                WebFlowView view = new WebFlowView(activity, container,
                        new WebFlowView.Listener() {
                            @Override
                            public void onPageStarted(String url) {
                                started.set(true);
                            }

                            @Override
                            public boolean onUrlLoading(String url) {
                                return false;
                            }

                            @Override
                            public void onPageCommitVisible(String url) {
                            }

                            @Override
                            public void onPageFinished(String url) {
                                done.countDown();
                            }

                            @Override
                            public void onReceivedError(String url, int code,
                                                        String description) {
                                error.set(description);
                                done.countDown();
                            }

                            @Override
                            public void onReceivedHttpError(String url,
                                                            int status) {
                            }

                            @Override
                            public void onRendererGone(boolean crashed) {
                                error.set("renderer gone");
                                done.countDown();
                            }

                            @Override
                            public void onDownload(String url,
                                                   String userAgent,
                                                   String contentDisposition,
                                                   String mimeType,
                                                   long contentLength) {
                            }

                            @Override
                            public void onTouchFinished(String url) {
                            }

                            @Override
                            public void onBlockedRequest(String host) {
                            }
                        }, false, false, Color.BLACK, "MorpheTest/1.0");
                holder.set(view);
                view.load("data:text/html,<html><body>ok</body></html>");
            });

            assertTrue("page did not finish", done.await(15, TimeUnit.SECONDS));
            assertNull(error.get());
            assertTrue(started.get());

            scenario.onActivity(activity -> {
                WebFlowView view = holder.get();
                if (view != null) {
                    view.destroy();
                }
            });
        }
    }
}
