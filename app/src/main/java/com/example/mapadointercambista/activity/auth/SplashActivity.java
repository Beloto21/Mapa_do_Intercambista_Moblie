package com.example.mapadointercambista.activity.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.HomeAgenciaActivity;
import com.example.mapadointercambista.activity.main.MainActivity;
import com.example.mapadointercambista.model.user.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 700L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        aplicarModoImersivo();

        SessionManager sessionManager = new SessionManager(this);

        if (sessionManager.sessaoApiExpirada()) {
            sessionManager.logout();
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sessionAtual = new SessionManager(SplashActivity.this);

            if (sessionAtual.sessaoApiExpirada()) {
                sessionAtual.logout();
            }

            Intent intent;

            if (sessionAtual.estaLogado() && sessionAtual.isContaAgencia()) {
                intent = new Intent(SplashActivity.this, HomeAgenciaActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }, SPLASH_DELAY);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}