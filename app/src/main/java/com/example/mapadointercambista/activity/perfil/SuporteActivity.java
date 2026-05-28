package com.example.mapadointercambista.activity.perfil;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.TransitionHelper;

public class SuporteActivity extends AppCompatActivity {

    private static final String EMAIL_SUPORTE = "suporte@mapadointercambista.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_suporte);

        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);

        findViewById(R.id.botaoVoltarSuporte).setOnClickListener(v -> {
            finish();
            TransitionHelper.slideBack(this);
        });

        findViewById(R.id.itemEmailSuporte).setOnClickListener(v -> abrirEmailSuporte());
        findViewById(R.id.itemFaqSuporte).setOnClickListener(v -> abrirFaqSuporte());
        findViewById(R.id.itemReportarProblemaSuporte).setOnClickListener(v -> abrirReporteProblema());

        View itemTermos = findViewById(R.id.itemTermosSuporte);
        if (itemTermos != null) {
            itemTermos.setOnClickListener(v -> {
                startActivity(new Intent(this, TermosUsoActivity.class));
                TransitionHelper.slideForward(this);
            });
        }
    }

    private void abrirEmailSuporte() {
        String corpo = "Ola, equipe Mapa do Intercambista.\n\n"
                + "Preciso de ajuda com:\n\n"
                + "Conta:\n"
                + "Dispositivo: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "Android: " + Build.VERSION.RELEASE + "\n";

        abrirEmail("Suporte - Mapa do Intercambista", corpo);
    }

    private void abrirReporteProblema() {
        String corpo = "Descreva o problema encontrado:\n\n"
                + "Passos para reproduzir:\n"
                + "1. \n"
                + "2. \n"
                + "3. \n\n"
                + "O que eu esperava que acontecesse:\n\n"
                + "Dispositivo: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "Android: " + Build.VERSION.RELEASE + "\n";

        abrirEmail("Reporte de problema - Mapa do Intercambista", corpo);
    }

    private void abrirEmail(String assunto, String corpo) {
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:" + EMAIL_SUPORTE));
            intent.putExtra(Intent.EXTRA_SUBJECT, assunto);
            intent.putExtra(Intent.EXTRA_TEXT, corpo);
            startActivity(Intent.createChooser(intent, "Enviar e-mail"));
        } catch (Exception e) {
            Toast.makeText(this, "Nao foi possivel abrir o aplicativo de e-mail.", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirFaqSuporte() {
        new AlertDialog.Builder(this)
                .setTitle("Central de ajuda")
                .setMessage(
                        "Como altero meus dados?\n"
                                + "Acesse Perfil > Configuracoes e use as opcoes de conta.\n\n"
                                + "Como salvo destinos e pacotes?\n"
                                + "Toque no icone de favorito em destinos ou pacotes enquanto estiver logado.\n\n"
                                + "Sou agencia. Onde gerencio meus pacotes?\n"
                                + "Entre como agencia e acesse o painel ou a tela Gerenciar pacotes.\n\n"
                                + "Quando devo reportar um problema?\n"
                                + "Sempre que notar erro de login, conteudo incorreto, pacote indisponivel ou falha visual."
                )
                .setPositiveButton("Entendi", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            aplicarModoImersivo();
        }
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
