package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.auth.EscolhaAcessoActivity;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class HomeAgenciaActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    private TextView textoBoasVindasAgencia;
    private TextView textoPacotesAtivos;
    private TextView textoAvaliacaoMedia;
    private TextView textoComentarios;
    private LinearLayout containerPacotesAgencia;
    private TextView textoVazioPacotesAgencia;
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

        containerPacotesAgencia = findViewById(R.id.containerPacotesAgencia);
        textoVazioPacotesAgencia = findViewById(R.id.textoVazioPacotesAgencia);
    }

    private void configurarDadosDaAgencia() {
        String nomeFantasia = sessionManager.getAgenciaNomeFantasia();

        if (nomeFantasia == null || nomeFantasia.trim().isEmpty()) {
            nomeFantasia = "Agência";
        }

        textoBoasVindasAgencia.setText("Olá, " + nomeFantasia);

        List<PacoteIntercambio> pacotes = new PacoteStorage(this).carregarPacotes();

        int pacotesAtivos = 0;
        int totalAvaliacoes = 0;
        float somaNotasPonderadas = 0f;

        java.util.ArrayList<PacoteIntercambio> pacotesDaAgencia = new java.util.ArrayList<>();

        for (PacoteIntercambio pacote : pacotes) {
            if (!pacotePertenceAgenciaLogadaSeguro(pacote)) {
                continue;
            }

            pacotesDaAgencia.add(pacote);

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

        carregarPacotesDaAgenciaNaTela(pacotesDaAgencia);
    }

    private boolean pacotePertenceAgenciaLogadaSeguro(PacoteIntercambio pacote) {
        if (pacote == null) {
            return false;
        }

        String pacoteUsername = normalizar(pacote.getAgenciaUsername());
        String pacoteEmail = normalizar(pacote.getAgenciaEmail());

        String usernameLogado = normalizar(sessionManager.getAgenciaUsername());
        String emailLogado = normalizar(sessionManager.getEmailUsuario());

        if (!usernameLogado.isEmpty() && pacoteUsername.equals(usernameLogado)) {
            return true;
        }

        return !emailLogado.isEmpty() && pacoteEmail.equals(emailLogado);
    }

    private void carregarPacotesDaAgenciaNaTela(List<PacoteIntercambio> pacotesDaAgencia) {
        containerPacotesAgencia.removeAllViews();

        if (pacotesDaAgencia == null || pacotesDaAgencia.isEmpty()) {
            textoVazioPacotesAgencia.setVisibility(View.VISIBLE);
            return;
        }

        textoVazioPacotesAgencia.setVisibility(View.GONE);

        int limite = Math.min(pacotesDaAgencia.size(), 3);

        for (int i = 0; i < limite; i++) {
            containerPacotesAgencia.addView(criarCardPacoteAgencia(pacotesDaAgencia.get(i)));
        }
    }

    private View criarCardPacoteAgencia(PacoteIntercambio pacote) {
        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, dpToPx(10), 0, 0);

        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(getColor(R.color.card_background));
        card.setRadius(dpToPx(18));
        card.setCardElevation(dpToPx(2));
        card.setStrokeColor(getColor(R.color.divider_color));
        card.setStrokeWidth(dpToPx(1));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout conteudo = new LinearLayout(this);
        conteudo.setOrientation(LinearLayout.VERTICAL);
        conteudo.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));

        TextView titulo = new TextView(this);
        titulo.setText(textoSeguro(pacote.getTitulo(), "Pacote sem título"));
        titulo.setTextColor(getColor(R.color.text_primary));
        titulo.setTextSize(16);
        titulo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titulo.setMaxLines(2);

        TextView descricao = new TextView(this);
        descricao.setText(montarResumoPacote(pacote));
        descricao.setTextColor(getColor(R.color.text_secondary));
        descricao.setTextSize(13);
        descricao.setPadding(0, dpToPx(6), 0, 0);
        descricao.setMaxLines(2);

        TextView status = new TextView(this);
        status.setText(pacote.isAtivo() ? "Ativo" : "Inativo");
        status.setTextColor(getColor(pacote.isAtivo() ? R.color.green_like_active : R.color.text_secondary));
        status.setTextSize(12);
        status.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        status.setPadding(0, dpToPx(8), 0, 0);

        conteudo.addView(titulo);
        conteudo.addView(descricao);
        conteudo.addView(status);

        card.addView(conteudo);

        card.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            Intent intent = new Intent(this, CriarPacoteAgenciaActivity.class);
            intent.putExtra(CriarPacoteAgenciaActivity.EXTRA_MODO_EDICAO, true);
            intent.putExtra(CriarPacoteAgenciaActivity.EXTRA_PACOTE_ID, pacote.getId());
            startActivity(intent);
            TransitionHelper.slideForward(this);
        });

        return card;
    }

    private String montarResumoPacote(PacoteIntercambio pacote) {
        String cidade = textoSeguro(pacote.getCidade(), "");
        String pais = textoSeguro(pacote.getPais(), "");
        String preco = textoSeguro(pacote.getPrecoFormatado(), "");

        String local = cidade;

        if (!pais.isEmpty()) {
            local = local.isEmpty() ? pais : local + ", " + pais;
        }

        if (local.isEmpty()) {
            local = "Destino não informado";
        }

        if (!preco.isEmpty()) {
            return local + " • " + preco;
        }

        return local;
    }

    private String textoSeguro(String valor, String fallback) {
        if (valor == null || valor.trim().isEmpty()) {
            return fallback;
        }

        return valor.trim();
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

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}