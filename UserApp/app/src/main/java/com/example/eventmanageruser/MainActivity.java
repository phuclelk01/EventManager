
package com.example.eventmanageruser;

import android.os.Bundle;
import android.graphics.Bitmap;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.webkit.WebViewAssetLoader;

public class MainActivity extends AppCompatActivity {

    private WebView webView;

    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(

                findViewById(R.id.main),

                (view, insets) -> {

                    Insets bars = insets.getInsets(

                            WindowInsetsCompat.Type.systemBars()

                    );

                    view.setPadding(

                            bars.left,

                            bars.top,

                            bars.right,

                            bars.bottom

                    );

                    return insets;

                }
        );

        webView = findViewById(R.id.webView);

        progressBar = findViewById(R.id.progressBar);

        setupWebView();

        setupBackButton();

        webView.loadUrl(

                "https://appassets.androidplatform.net/"
                        + "assets/index.html"

        );
    }

    private void setupWebView() {

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);

        settings.setDomStorageEnabled(true);

        settings.setAllowFileAccess(false);

        settings.setAllowContentAccess(false);

        settings.setMixedContentMode(

                WebSettings.MIXED_CONTENT_NEVER_ALLOW

        );

        WebViewAssetLoader assetLoader =

                new WebViewAssetLoader.Builder()

                        .addPathHandler(

                                "/assets/",

                                new WebViewAssetLoader
                                        .AssetsPathHandler(this)

                        )

                        .build();

        webView.setWebViewClient(

                new WebViewClient() {

                    @Override
                    public WebResourceResponse shouldInterceptRequest(

                            WebView view,

                            WebResourceRequest request

                    ) {

                        return assetLoader.shouldInterceptRequest(

                                request.getUrl()

                        );
                    }

                    @Override
                    public boolean shouldOverrideUrlLoading(

                            WebView view,

                            WebResourceRequest request

                    ) {

                        String host =
                                request.getUrl().getHost();

                        return !"appassets.androidplatform.net"
                                .equals(host);
                    }

                    @Override
                    public void onPageStarted(

                            WebView view,

                            String url,

                            Bitmap favicon

                    ) {

                        progressBar.setVisibility(View.VISIBLE);

                    }

                    @Override
                    public void onPageFinished(

                            WebView view,

                            String url

                    ) {

                        progressBar.setVisibility(View.GONE);

                    }
                }
        );

        webView.setWebChromeClient(

                new WebChromeClient()

        );
    }

    private void setupBackButton() {

        getOnBackPressedDispatcher().addCallback(

                this,

                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        webView.evaluateJavascript(

                                "typeof handleBack === 'function'"
                                        + " ? handleBack() : false",

                                result -> {

                                    if (!"true".equals(result)) {

                                        finish();

                                    }

                                }
                        );
                    }
                }
        );
    }

    @Override
    protected void onDestroy() {

        if (webView != null) {

            webView.stopLoading();

            webView.destroy();

        }

        super.onDestroy();

    }
}
