package be.alterra.morphehelper;

import android.app.Activity;
import android.graphics.Bitmap;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/**
 * Owns the source WebView: settings, cookies, ad blocking, navigation
 * forwarding, download capture and lifecycle. Page-specific decisions stay in
 * the caller through {@link Listener}.
 */
final class WebFlowView {

    interface Listener {
        void onPageStarted(String url);

        boolean onUrlLoading(String url);

        void onPageCommitVisible(String url);

        void onPageFinished(String url);

        void onReceivedError(String url, int code, String description);

        void onReceivedHttpError(String url, int status);

        void onRendererGone(boolean crashed);

        void onDownload(String url, String userAgent,
                        String contentDisposition, String mimeType,
                        long contentLength);

        void onTouchFinished(String url);

        void onBlockedRequest(String host);
    }

    private final Activity activity;
    private final Listener listener;
    private final boolean blockAds;
    private final boolean liveAdGuard;
    private final WebView webView;

    WebFlowView(Activity activity, FrameLayout container, Listener listener,
                boolean blockAds, boolean liveAdGuard, int backgroundColor,
                String userAgent) {
        this.activity = activity;
        this.listener = listener;
        this.blockAds = blockAds;
        this.liveAdGuard = liveAdGuard;
        this.webView = new WebView(activity);
        webView.setBackgroundColor(backgroundColor);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUserAgentString(userAgent);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        // Keep cache and cookies: Cloudflare clearance is reused across loads.
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                listener.onPageStarted(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view,
                                                     WebResourceRequest request) {
                return listener.onUrlLoading(
                        request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return listener.onUrlLoading(url);
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view, WebResourceRequest request) {
                if (!blockAds || request.isForMainFrame()) {
                    return null;
                }
                String host = request.getUrl().getHost();
                if (WebAdBlocker.shouldBlock(activity, host)
                        || (liveAdGuard && WebAdBlocker.shouldBlockLive(
                        activity, host))) {
                    listener.onBlockedRequest(host);
                    return WebAdBlocker.emptyResponse();
                }
                return null;
            }

            @Override
            public void onPageCommitVisible(WebView view, String url) {
                listener.onPageCommitVisible(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                listener.onPageFinished(url);
            }

            @Override
            public void onReceivedError(WebView view,
                                        WebResourceRequest request,
                                        WebResourceError error) {
                if (request == null || !request.isForMainFrame()) {
                    return;
                }
                int code = error == null ? -1 : error.getErrorCode();
                String description = error == null
                        ? "unknown error"
                        : String.valueOf(error.getDescription());
                listener.onReceivedError(
                        request.getUrl().toString(), code, description);
            }

            @Override
            public void onReceivedHttpError(WebView view,
                                            WebResourceRequest request,
                                            WebResourceResponse response) {
                if (request == null || !request.isForMainFrame()
                        || response == null) {
                    return;
                }
                listener.onReceivedHttpError(
                        request.getUrl().toString(),
                        response.getStatusCode());
            }

            @Override
            public boolean onRenderProcessGone(WebView view,
                                               RenderProcessGoneDetail detail) {
                listener.onRendererGone(detail != null && detail.didCrash());
                return true;
            }
        });

        webView.setDownloadListener((downloadUrl, userAgentHeader,
                                     contentDisposition, mimeType,
                                     contentLength) ->
                listener.onDownload(downloadUrl, userAgentHeader,
                        contentDisposition, mimeType, contentLength));

        // Let the WebView scroll its page instead of the parent ScrollView.
        webView.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if (view.getParent() != null) {
                    view.getParent().requestDisallowInterceptTouchEvent(true);
                }
            } else if (event.getAction() == MotionEvent.ACTION_UP
                    || event.getAction() == MotionEvent.ACTION_CANCEL) {
                if (view.getParent() != null) {
                    view.getParent().requestDisallowInterceptTouchEvent(false);
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    listener.onTouchFinished(webView.getUrl());
                }
            }
            return false;
        });

        container.removeAllViews();
        container.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    WebView getWebView() {
        return webView;
    }

    void load(String url) {
        webView.loadUrl(url);
    }

    void evaluate(String script) {
        webView.evaluateJavascript(script, null);
    }

    void evaluate(String script, android.webkit.ValueCallback<String> callback) {
        webView.evaluateJavascript(script, callback);
    }

    void stop() {
        webView.stopLoading();
    }

    void destroy() {
        if (webView.getParent() != null) {
            ((ViewGroup) webView.getParent()).removeView(webView);
        }
        webView.destroy();
    }
}
