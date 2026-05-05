package com.example.mapadointercambista.activity.agencia;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DashboardAgenciaActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    private TextView textoVisualizacoesDashboard;
    private TextView textoAvaliacaoDashboard;
    private TextView textoComentariosDashboard;

    private TextView textoTopPacote1;
    private TextView textoTopPacote2;
    private TextView textoTopPacote3;

    private TextView textoVerTodosTopPacotes;
    private View botaoVoltarDashboardAgencia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard_agencia);

        sessionManager = new SessionManager(this);

        if (!validarAcessoAgencia()) {
            return;
        }

        aplicarModoImersivo();
        inicializarViews();
        configurarAcoes();
        carregarMetricas();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();

        if (sessionManager != null && sessionManager.estaLogado() && sessionManager.isContaAgencia()) {
            carregarMetricas();
        }
    }

    private boolean validarAcessoAgencia() {
        if (sessionManager.sessaoApiExpirada()) {
            sessionManager.logout();
            Toast.makeText(this, "Sua sessão expirou. Faça login novamente.", Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }

        if (!sessionManager.estaLogado() || !sessionManager.isContaAgencia()) {
            Toast.makeText(this, "Acesse com uma conta de agência para continuar.", Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }

        return true;
    }

    private void inicializarViews() {
        textoVisualizacoesDashboard = findViewById(R.id.textoVisualizacoesDashboard);
        textoAvaliacaoDashboard = findViewById(R.id.textoAvaliacaoDashboard);
        textoComentariosDashboard = findViewById(R.id.textoComentariosDashboard);

        textoTopPacote1 = findViewById(R.id.textoTopPacote1);
        textoTopPacote2 = findViewById(R.id.textoTopPacote2);
        textoTopPacote3 = findViewById(R.id.textoTopPacote3);

        textoVerTodosTopPacotes = findViewById(R.id.textoVerTodosTopPacotes);
        botaoVoltarDashboardAgencia = findViewById(R.id.botaoVoltarDashboardAgencia);
    }

    private void configurarAcoes() {
        botaoVoltarDashboardAgencia.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        textoVerTodosTopPacotes.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            Toast.makeText(this, "Lista completa de desempenho em breve", Toast.LENGTH_SHORT).show();
        });

        AnimationUtils.applyPressAnimation(botaoVoltarDashboardAgencia);
        AnimationUtils.applyPressAnimation(textoVerTodosTopPacotes);
    }

    private void carregarMetricas() {
        String usernameAgencia = sessionManager.getAgenciaUsername();
        String emailAgencia = sessionManager.getEmailUsuario();
        String nomeFantasia = sessionManager.getAgenciaNomeFantasia();

        List<PacoteIntercambio> todos = new PacoteStorage(this).carregarPacotes();
        List<PacoteIntercambio> pacotesDaAgencia = new ArrayList<>();

        for (PacoteIntercambio pacote : todos) {
            if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
                pacotesDaAgencia.add(pacote);
            }
        }

        int totalAvaliacoes = 0;
        float somaNotasPonderadas = 0f;
        int visualizacoesEstimadas = 0;

        for (PacoteIntercambio pacote : pacotesDaAgencia) {
            int avaliacoes = Math.max(pacote.getAvaliacoes(), 0);
            totalAvaliacoes += avaliacoes;

            if (avaliacoes > 0) {
                somaNotasPonderadas += pacote.getNota() * avaliacoes;
            }

            // Temporário até existir campo real de visualizações vindo da API.
            visualizacoesEstimadas += Math.max(pacote.getVisualizacoes(), 0);
        }

        float media = totalAvaliacoes > 0 ? somaNotasPonderadas / totalAvaliacoes : 0f;

        textoVisualizacoesDashboard.setText(String.valueOf(visualizacoesEstimadas));
        textoAvaliacaoDashboard.setText(totalAvaliacoes > 0
                ? String.format(Locale.getDefault(), "%.1f", media)
                : "0,0");
        textoComentariosDashboard.setText(String.valueOf(totalAvaliacoes));

        carregarTopPacotes(pacotesDaAgencia);
    }

    private void carregarTopPacotes(List<PacoteIntercambio> pacotesDaAgencia) {
        Collections.sort(pacotesDaAgencia, (a, b) ->
                Integer.compare(Math.max(b.getVisualizacoes(), 0), Math.max(a.getVisualizacoes(), 0))
        );

        textoTopPacote1.setText(montarLinhaTopPacote(pacotesDaAgencia, 0));
        textoTopPacote2.setText(montarLinhaTopPacote(pacotesDaAgencia, 1));
        textoTopPacote3.setText(montarLinhaTopPacote(pacotesDaAgencia, 2));
    }

    private String montarLinhaTopPacote(List<PacoteIntercambio> pacotes, int posicao) {
        if (pacotes == null || pacotes.size() <= posicao) {
            return (posicao + 1) + ". Nenhum pacote disponível";
        }

        PacoteIntercambio pacote = pacotes.get(posicao);
        int visualizacoes = Math.max(pacote.getVisualizacoes(), 0);

        return (posicao + 1) + ". "
                + pacote.getTitulo()
                + "    "
                + visualizacoes
                + " visualizações >";
    }

    private int calcularVisualizacoesEstimadas(PacoteIntercambio pacote) {
        if (pacote == null) {
            return 0;
        }

        int avaliacoes = Math.max(pacote.getAvaliacoes(), 0);
        float nota = Math.max(pacote.getNota(), 0f);

        return Math.round((avaliacoes * 260) + (nota * 180));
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