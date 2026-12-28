package com.example.preventive_maintenance;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String[] APP_URLS = {
        "https://www.epmsystem.online",
        "https://epmsystem.online",
        "https://v2.epmsystem.online"
    };

    private WebView webView;
    private int currentUrlIndex = 0;
    private boolean hasLoadedSuccessfully = false;
    private boolean currentLoadFailed = false;
    private boolean clearHistoryOnNextFinish = false;
    private String lastFailedUrl = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        
        // Optimization: Enable Hardware Acceleration at the view level
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        
        // Smooth scrolling optimizations
        webSettings.setAllowFileAccess(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setRenderPriority(WebSettings.RenderPriority.HIGH);
        webSettings.setEnableSmoothTransition(true);
        
        // Ensure content fits the screen correctly
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);

        // Add the printing interface
        webView.addJavascriptInterface(new WebAppInterface(this), "AndroidPrint");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                if (url == null || !url.equals(lastFailedUrl)) {
                    currentLoadFailed = false;
                }
            }

            @Override
            @RequiresApi(api = Build.VERSION_CODES.M)
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame()) {
                    handleInitialLoadFailure(request.getUrl() != null ? request.getUrl().toString() : null);
                }
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                    handleInitialLoadFailure(failingUrl);
                }
            }

            @Override
            @RequiresApi(api = Build.VERSION_CODES.M)
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                super.onReceivedHttpError(view, request, errorResponse);
                if (request != null && request.isForMainFrame() && errorResponse.getStatusCode() >= 500) {
                    handleInitialLoadFailure(request.getUrl() != null ? request.getUrl().toString() : null);
                }
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                handleInitialLoadFailure(error != null ? error.getUrl() : null);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (currentLoadFailed || url == null || url.equals(lastFailedUrl) || url.startsWith("chrome-error://")) {
                    return;
                }
                hasLoadedSuccessfully = true;
                if (clearHistoryOnNextFinish) {
                    view.clearHistory();
                    clearHistoryOnNextFinish = false;
                }
                view.evaluateJavascript("window.print = function() { AndroidPrint.print(); };", null);
            }
        });

        loadCurrentUrl();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void loadCurrentUrl() {
        currentLoadFailed = false;
        webView.loadUrl(APP_URLS[currentUrlIndex]);
    }

    private void handleInitialLoadFailure(String failingUrl) {
        if (hasLoadedSuccessfully || currentLoadFailed) {
            return;
        }
        if (failingUrl != null && !matchesCurrentHost(failingUrl)) {
            return;
        }
        currentLoadFailed = true;
        lastFailedUrl = failingUrl;
        if (currentUrlIndex + 1 < APP_URLS.length) {
            currentUrlIndex++;
            clearHistoryOnNextFinish = true;
            webView.post(this::loadCurrentUrl);
        }
    }

    private boolean matchesCurrentHost(String url) {
        String currentHost = Uri.parse(APP_URLS[currentUrlIndex]).getHost();
        String candidateHost = Uri.parse(url).getHost();
        return currentHost != null && currentHost.equalsIgnoreCase(candidateHost);
    }

    public class WebAppInterface {
        Context mContext;

        WebAppInterface(Context c) {
            mContext = c;
        }

        @JavascriptInterface
        public void print() {
            runOnUiThread(() -> {
                PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                String jobName = getString(R.string.app_name) + " Document";
                PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter(jobName);
                
                if (printManager != null) {
                    printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());
                }
            });
        }
    }
}