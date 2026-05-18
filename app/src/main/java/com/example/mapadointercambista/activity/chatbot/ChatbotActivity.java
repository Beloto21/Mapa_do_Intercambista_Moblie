package com.example.mapadointercambista.activity.chatbot;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;

public class ChatbotActivity extends AppCompatActivity {

    private WebView webViewBotpress;
    private ProgressBar progressChatbot;

    private static final String BOTPRESS_WEBCHAT_URL =
            "https://cdn.botpress.cloud/webchat/v3.6/shareable.html?configUrl=https://files.bpcontent.cloud/2026/05/17/19/20260517191604-UGUZORIJ.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        configurarModoImersivo();
        inicializarViews();
        configurarWebView();
        configurarBotaoVoltar();

        webViewBotpress.loadUrl(BOTPRESS_WEBCHAT_URL);
    }

    private void inicializarViews() {
        webViewBotpress = findViewById(R.id.webViewBotpress);
        progressChatbot = findViewById(R.id.progressChatbot);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configurarWebView() {
        WebSettings settings = webViewBotpress.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        webViewBotpress.setWebChromeClient(new WebChromeClient());

        webViewBotpress.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressChatbot.setVisibility(View.VISIBLE);
                webViewBotpress.setVisibility(View.INVISIBLE);
                super.onPageStarted(view, url, favicon);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressChatbot.setVisibility(View.GONE);
                webViewBotpress.setVisibility(View.VISIBLE);
                super.onPageFinished(view, url);
            }

            @Override
            public void onReceivedError(
                    WebView view,
                    android.webkit.WebResourceRequest request,
                    android.webkit.WebResourceError error
            ) {
                super.onReceivedError(view, request, error);

                if (request != null && request.isForMainFrame()) {
                    progressChatbot.setVisibility(View.GONE);
                    Toast.makeText(
                            ChatbotActivity.this,
                            "Não foi possível carregar o chatbot. Verifique sua conexão.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }
        });
    }

    private void configurarBotaoVoltar() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webViewBotpress != null && webViewBotpress.canGoBack()) {
                    webViewBotpress.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private void configurarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    @Override
    protected void onDestroy() {
        if (webViewBotpress != null) {
            webViewBotpress.stopLoading();
            webViewBotpress.clearHistory();
            webViewBotpress.destroy();
            webViewBotpress = null;
        }

        super.onDestroy();
    }
}