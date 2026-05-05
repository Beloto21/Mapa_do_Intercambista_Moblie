package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.auth.EscolhaAcessoActivity;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteRepository;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class HomeAgenciaActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    private TextView textoBoasVindasAgencia;
    private TextView textoPacotesAtivos;
    private TextView textoAvaliacaoMedia;
    private TextView textoComentarios;

    private View cardCriarNovoPacote;
    private View cardGerenciarPacotes;
    private View cardVerDesempenho;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_agencia);

        sessionManager = new SessionManager(this);

        if (!validarAcessoAgencia()) {
            return;
        }

        aplicarModoImersivo();
        inicializarViews();
        configurarDadosDaAgencia();
        configurarAcoesRapidas();
        aplicarMicrointeracoes();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();

        if (!validarAcessoAgencia()) {
            return;
        }

        configurarDadosDaAgencia();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            aplicarModoImersivo();
        }
    }

    private boolean validarAcessoAgencia() {
        if (sessionManager.sessaoApiExpirada()) {
            sessionManager.logout();
            Toast.makeText(this, "Sua sessão expirou. Faça login novamente.", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, EscolhaAcessoActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return false;
        }

        if (!sessionManager.estaLogado() || !sessionManager.isContaAgencia()) {
            Toast.makeText(this, "Acesse com uma conta de agência para continuar.", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, EscolhaAcessoActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return false;
        }

        return true;
    }

    private void inicializarViews() {
        textoBoasVindasAgencia = findViewById(R.id.textoBoasVindasAgencia);
        textoPacotesAtivos = findViewById(R.id.textoPacotesAtivos);
        textoAvaliacaoMedia = findViewById(R.id.textoAvaliacaoMedia);
        textoComentarios = findViewById(R.id.textoComentarios);

        cardCriarNovoPacote = findViewById(R.id.cardCriarNovoPacote);
        cardGerenciarPacotes = findViewById(R.id.cardGerenciarPacotes);
        cardVerDesempenho = findViewById(R.id.cardVerDesempenho);
    }

    private void configurarDadosDaAgencia() {
        String nomeFantasia = sessionManager.getAgenciaNomeFantasia();
        String usernameAgencia = sessionManager.getAgenciaUsername();
        String emailAgencia = sessionManager.getEmailUsuario();

        if (nomeFantasia == null || nomeFantasia.trim().isEmpty()) {
            nomeFantasia = "Agência";
        }

        textoBoasVindasAgencia.setText("Olá, " + nomeFantasia);

        List<PacoteIntercambio> pacotes = new PacoteStorage(this).carregarPacotes();

        int pacotesAtivos = 0;
        int totalAvaliacoes = 0;
        float somaNotasPonderadas = 0f;

        for (PacoteIntercambio pacote : pacotes) {
            if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
                continue;
            }

            if (pacote.isAtivo()) {
                pacotesAtivos++;
            }

            int avaliacoes = Math.max(pacote.getAvaliacoes(), 0);
            totalAvaliacoes += avaliacoes;

            if (avaliacoes > 0) {
                somaNotasPonderadas += pacote.getNota() * avaliacoes;
            }
        }

        float media = totalAvaliacoes > 0 ? somaNotasPonderadas / totalAvaliacoes : 0f;

        textoPacotesAtivos.setText(String.valueOf(pacotesAtivos));
        textoAvaliacaoMedia.setText(totalAvaliacoes > 0
                ? String.format(java.util.Locale.getDefault(), "%.1f", media)
                : "0,0");
        textoComentarios.setText(String.valueOf(totalAvaliacoes));
    }

    private boolean pacotePertenceAgenciaLogada(PacoteIntercambio pacote,
                                                String usernameAgencia,
                                                String emailAgencia,
                                                String nomeFantasia) {
        String pacoteUsername = normalizar(pacote.getAgenciaUsername());
        String pacoteEmail = normalizar(pacote.getAgenciaEmail());
        String pacoteAgenciaNome = normalizar(pacote.getAgenciaNome());

        String usernameLogado = normalizar(usernameAgencia);
        String emailLogado = normalizar(emailAgencia);
        String nomeLogado = normalizar(nomeFantasia);

        if (!usernameLogado.isEmpty() && pacoteUsername.equals(usernameLogado)) {
            return true;
        }

        if (!emailLogado.isEmpty() && pacoteEmail.equals(emailLogado)) {
            return true;
        }

        return !nomeLogado.isEmpty() && pacoteAgenciaNome.equals(nomeLogado);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }

    private void configurarAcoesRapidas() {
        cardCriarNovoPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, CriarPacoteAgenciaActivity.class));
        });

        cardGerenciarPacotes.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, GerenciarPacotesAgenciaActivity.class));
        });

        cardVerDesempenho.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, DashboardAgenciaActivity.class));
        });
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(cardCriarNovoPacote);
        AnimationUtils.applyPressAnimation(cardGerenciarPacotes);
        AnimationUtils.applyPressAnimation(cardVerDesempenho);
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