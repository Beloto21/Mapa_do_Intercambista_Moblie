package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.pacotes.DetalhePacoteActivity;
import com.example.mapadointercambista.dto.response.AgenciaResponseDto;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AgenciaImageUtils;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.PacoteImageUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AgenciaPublicaActivity extends AppCompatActivity {

    public static final String EXTRA_AGENCIA_USERNAME = "extra_agencia_username";
    public static final String EXTRA_AGENCIA_NOME = "extra_agencia_nome";
    public static final String EXTRA_AGENCIA_EMAIL = "extra_agencia_email";
    public static final String EXTRA_AGENCIA_FOTO = "extra_agencia_foto";

    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;

    private ImageView botaoVoltarAgenciaPublica;
    private ImageView imagemAgenciaPublica;

    private TextView textoNomeAgenciaPublica;
    private TextView textoUsernameAgenciaPublica;
    private TextView textoEmailAgenciaPublica;
    private TextView textoResumoAgenciaPublica;

    private TextView textoPacotesAtivosAgenciaPublica;
    private TextView textoAvaliacaoAgenciaPublica;
    private TextView textoAvaliacoesAgenciaPublica;

    private TextView textoTituloPacotesAgenciaPublica;
    private TextView textoVazioPacotesAgenciaPublica;

    private LinearLayout containerPacotesAgenciaPublica;
    private MaterialButton botaoVerTodosPacotesAgenciaPublica;

    private String usernameAgencia = "";
    private String nomeAgencia = "";
    private String emailAgencia = "";
    private String fotoAgencia = "";

    private boolean carregandoPacotes = false;
    private boolean mostrandoTodosPacotes = false;

    private final List<PacoteIntercambio> pacotesDaAgencia = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agencia_publica);
        AppSettingsUtils.aplicarPreferencias(this);

        sessionManager = new SessionManager(this);
        pacoteStorage = new PacoteStorage(this);

        lerExtras();

        if (isBlank(usernameAgencia)) {
            Toast.makeText(this, "Agência não encontrada.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        aplicarLayoutPadrao();
        inicializarViews();
        configurarAcoes();
        preencherDadosIniciais();

        boolean perfilPrivado = isPerfilDaAgenciaLogada() && !AppSettingsUtils.perfilPublicoVisivel(this);
        if (perfilPrivado) {
            preencherPerfilPrivado();
        } else {
            carregarDadosAgencia();
            carregarPacotesAgencia();
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_mundo);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarLayoutPadrao();
        AppSettingsUtils.aplicarPreferencias(this);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            aplicarLayoutPadrao();
        }
    }

    private void lerExtras() {
        Intent intent = getIntent();

        if (intent == null) {
            return;
        }

        usernameAgencia = textoSeguro(intent.getStringExtra(EXTRA_AGENCIA_USERNAME), "");
        nomeAgencia = textoSeguro(intent.getStringExtra(EXTRA_AGENCIA_NOME), "");
        emailAgencia = textoSeguro(intent.getStringExtra(EXTRA_AGENCIA_EMAIL), "");
        fotoAgencia = textoSeguro(intent.getStringExtra(EXTRA_AGENCIA_FOTO), "");
    }

    private void inicializarViews() {
        botaoVoltarAgenciaPublica = findViewById(R.id.botaoVoltarAgenciaPublica);
        imagemAgenciaPublica = findViewById(R.id.imagemAgenciaPublica);

        textoNomeAgenciaPublica = findViewById(R.id.textoNomeAgenciaPublica);
        textoUsernameAgenciaPublica = findViewById(R.id.textoUsernameAgenciaPublica);
        textoEmailAgenciaPublica = findViewById(R.id.textoEmailAgenciaPublica);
        textoResumoAgenciaPublica = findViewById(R.id.textoResumoAgenciaPublica);

        textoPacotesAtivosAgenciaPublica = findViewById(R.id.textoPacotesAtivosAgenciaPublica);
        textoAvaliacaoAgenciaPublica = findViewById(R.id.textoAvaliacaoAgenciaPublica);
        textoAvaliacoesAgenciaPublica = findViewById(R.id.textoAvaliacoesAgenciaPublica);

        textoTituloPacotesAgenciaPublica = findViewById(R.id.textoTituloPacotesAgenciaPublica);
        textoVazioPacotesAgenciaPublica = findViewById(R.id.textoVazioPacotesAgenciaPublica);

        containerPacotesAgenciaPublica = findViewById(R.id.containerPacotesAgenciaPublica);
        botaoVerTodosPacotesAgenciaPublica = findViewById(R.id.botaoVerTodosPacotesAgenciaPublica);
    }

    private void configurarAcoes() {
        botaoVoltarAgenciaPublica.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        botaoVerTodosPacotesAgenciaPublica.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            mostrandoTodosPacotes = !mostrandoTodosPacotes;
            carregarPacotesNaTela();
        });

        AnimationUtils.applyPressAnimation(botaoVoltarAgenciaPublica);
        AnimationUtils.applyPressAnimation(botaoVerTodosPacotesAgenciaPublica);
    }

    private void preencherDadosIniciais() {
        if (isBlank(nomeAgencia)) {
            nomeAgencia = "Agência parceira";
        }

        textoNomeAgenciaPublica.setText(nomeAgencia);
        textoUsernameAgenciaPublica.setText("@" + usernameAgencia);

        if (isBlank(emailAgencia)) {
            textoEmailAgenciaPublica.setText("E-mail não informado");
        } else if (isPerfilDaAgenciaLogada() && !AppSettingsUtils.deveMostrarEmail(this)) {
            textoEmailAgenciaPublica.setText("E-mail oculto por privacidade");
        } else {
            textoEmailAgenciaPublica.setText(emailAgencia);
        }

        textoResumoAgenciaPublica.setText("Agência parceira cadastrada no Mapa do Intercambista.");

        AgenciaImageUtils.carregarImagemAgencia(
                this,
                imagemAgenciaPublica,
                fotoAgencia
        );

        textoPacotesAtivosAgenciaPublica.setText("...");
        textoAvaliacaoAgenciaPublica.setText("...");
        textoAvaliacoesAgenciaPublica.setText("...");
    }

    private void carregarDadosAgencia() {
        ApiClient.getApiService(this)
                .getAgencia(usernameAgencia.trim().toLowerCase(java.util.Locale.ROOT))
                .enqueue(new Callback<AgenciaResponseDto>() {
                    @Override
                    public void onResponse(Call<AgenciaResponseDto> call,
                                           Response<AgenciaResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        AgenciaResponseDto agencia = response.body();

                        if (!isBlank(agencia.getNomeFantasia())) {
                            nomeAgencia = agencia.getNomeFantasia();
                        }

                        if (!isBlank(agencia.getEmail())) {
                            emailAgencia = agencia.getEmail();
                        }

                        if (!isBlank(agencia.getUrlFotoPerfil())) {
                            fotoAgencia = PacoteApiMapper.normalizarUrlArquivoApi(
                                    agencia.getUrlFotoPerfil()
                            );
                        }

                        if (!isFinishing() && !isDestroyed()) {
                            preencherDadosIniciais();
                        }
                    }

                    @Override
                    public void onFailure(Call<AgenciaResponseDto> call, Throwable t) {
                        // Mantém os dados vindos do pacote.
                    }
                });
    }

    private void carregarPacotesAgencia() {
        if (carregandoPacotes) {
            return;
        }

        carregandoPacotes = true;
        aplicarEstadoCarregandoPacotes();

        ApiClient.getApiService(this)
                .getPacotesPorAgencia(usernameAgencia.trim().toLowerCase(java.util.Locale.ROOT))
                .enqueue(new Callback<List<DestinoResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<DestinoResponseDto>> call,
                                           Response<List<DestinoResponseDto>> response) {
                        carregandoPacotes = false;

                        if (response.isSuccessful() && response.body() != null) {
                            List<PacoteIntercambio> pacotesApi = PacoteApiMapper.mapearLista(response.body());
                            List<PacoteIntercambio> pacotesMesclados = mesclarComDadosLocais(pacotesApi);

                            atualizarPacotesDaAgencia(pacotesMesclados);
                            return;
                        }

                        carregarPacotesLocaisComoFallback();
                    }

                    @Override
                    public void onFailure(Call<List<DestinoResponseDto>> call, Throwable t) {
                        carregandoPacotes = false;
                        carregarPacotesLocaisComoFallback();
                    }
                });
    }

    private void aplicarEstadoCarregandoPacotes() {
        containerPacotesAgenciaPublica.removeAllViews();
        textoVazioPacotesAgenciaPublica.setVisibility(View.VISIBLE);
        textoVazioPacotesAgenciaPublica.setText("Carregando pacotes da agência...");

        textoTituloPacotesAgenciaPublica.setText("Pacotes da agência");
        botaoVerTodosPacotesAgenciaPublica.setVisibility(View.GONE);
    }

    private void carregarPacotesLocaisComoFallback() {
        List<PacoteIntercambio> locais = pacoteStorage.carregarPacotes();
        List<PacoteIntercambio> filtrados = new ArrayList<>();

        for (PacoteIntercambio pacote : locais) {
            if (pacote == null) {
                continue;
            }

            boolean mesmoUsername = !isBlank(pacote.getAgenciaUsername())
                    && pacote.getAgenciaUsername().equalsIgnoreCase(usernameAgencia);

            boolean mesmoEmail = !isBlank(emailAgencia)
                    && !isBlank(pacote.getAgenciaEmail())
                    && pacote.getAgenciaEmail().equalsIgnoreCase(emailAgencia);

            if ((mesmoUsername || mesmoEmail) && pacote.isAtivo()) {
                filtrados.add(pacote);
            }
        }

        atualizarPacotesDaAgencia(filtrados);
    }

    private void atualizarPacotesDaAgencia(List<PacoteIntercambio> pacotes) {
        pacotesDaAgencia.clear();

        if (pacotes != null) {
            for (PacoteIntercambio pacote : pacotes) {
                if (pacote == null || !pacote.isAtivo()) {
                    continue;
                }

                if (isBlank(pacote.getAgenciaFotoUri()) && !isBlank(fotoAgencia)) {
                    pacote.setAgenciaFotoUri(fotoAgencia);
                }

                pacotesDaAgencia.add(pacote);
            }
        }

        atualizarMetricas();
        carregarPacotesNaTela();
    }

    private List<PacoteIntercambio> mesclarComDadosLocais(List<PacoteIntercambio> pacotesApi) {
        List<PacoteIntercambio> resultado = new ArrayList<>();

        if (pacotesApi == null) {
            return resultado;
        }

        for (PacoteIntercambio pacoteApi : pacotesApi) {
            if (pacoteApi == null || isBlank(pacoteApi.getId())) {
                continue;
            }

            PacoteIntercambio pacoteLocal = pacoteStorage.buscarPacotePorId(pacoteApi.getId());

            if (pacoteLocal != null) {
                aplicarDadosLocaisNoPacoteApi(pacoteApi, pacoteLocal);
            }

            resultado.add(pacoteApi);
        }

        return resultado;
    }

    private void aplicarDadosLocaisNoPacoteApi(PacoteIntercambio pacoteApi,
                                               PacoteIntercambio pacoteLocal) {
        if (pacoteApi == null || pacoteLocal == null) {
            return;
        }

        if (isBlank(pacoteApi.getImagemUri()) && !isBlank(pacoteLocal.getImagemUri())) {
            pacoteApi.setImagemUri(pacoteLocal.getImagemUri());
        }

        if (isBlank(pacoteApi.getDuracao()) && !isBlank(pacoteLocal.getDuracao())) {
            pacoteApi.setDuracao(pacoteLocal.getDuracao());
        }

        if (isBlank(pacoteApi.getTipoPrograma()) && !isBlank(pacoteLocal.getTipoPrograma())) {
            pacoteApi.setTipoPrograma(pacoteLocal.getTipoPrograma());
        }

        if (isBlank(pacoteApi.getAgenciaFotoUri()) && !isBlank(pacoteLocal.getAgenciaFotoUri())) {
            pacoteApi.setAgenciaFotoUri(pacoteLocal.getAgenciaFotoUri());
        }

        pacoteApi.setVisualizacoes(Math.max(
                pacoteApi.getVisualizacoes(),
                pacoteLocal.getVisualizacoes()
        ));

        if (pacoteLocal.getListaAvaliacoes() != null
                && !pacoteLocal.getListaAvaliacoes().isEmpty()) {
            pacoteApi.setListaAvaliacoes(pacoteLocal.getListaAvaliacoes());
        }
    }

    private void atualizarMetricas() {
        int pacotesAtivos = pacotesDaAgencia.size();
        int totalAvaliacoes = 0;
        float somaNotasPonderadas = 0f;

        for (PacoteIntercambio pacote : pacotesDaAgencia) {
            int avaliacoes = Math.max(pacote.getAvaliacoes(), 0);
            totalAvaliacoes += avaliacoes;

            if (avaliacoes > 0) {
                somaNotasPonderadas += pacote.getNota() * avaliacoes;
            }
        }

        float media = totalAvaliacoes > 0 ? somaNotasPonderadas / totalAvaliacoes : 0f;

        textoPacotesAtivosAgenciaPublica.setText(String.valueOf(pacotesAtivos));
        textoAvaliacaoAgenciaPublica.setText(totalAvaliacoes > 0
                ? String.format(Locale.getDefault(), "%.1f", media)
                : "0,0");
        textoAvaliacoesAgenciaPublica.setText(String.valueOf(totalAvaliacoes));

        if (pacotesAtivos <= 0) {
            textoResumoAgenciaPublica.setText("Esta agência ainda não possui pacotes ativos publicados.");
        } else if (pacotesAtivos == 1) {
            textoResumoAgenciaPublica.setText("Esta agência possui 1 pacote ativo publicado no Mapa do Intercambista.");
        } else {
            textoResumoAgenciaPublica.setText(
                    "Esta agência possui " + pacotesAtivos + " pacotes ativos publicados no Mapa do Intercambista."
            );
        }
    }

    private void carregarPacotesNaTela() {
        containerPacotesAgenciaPublica.removeAllViews();

        if (pacotesDaAgencia.isEmpty()) {
            textoVazioPacotesAgenciaPublica.setVisibility(View.VISIBLE);
            textoVazioPacotesAgenciaPublica.setText("Nenhum pacote ativo disponível no momento.");
            botaoVerTodosPacotesAgenciaPublica.setVisibility(View.GONE);
            textoTituloPacotesAgenciaPublica.setText("Pacotes da agência");
            return;
        }

        textoVazioPacotesAgenciaPublica.setVisibility(View.GONE);

        int total = pacotesDaAgencia.size();
        int limite = mostrandoTodosPacotes ? total : Math.min(total, 3);

        textoTituloPacotesAgenciaPublica.setText(
                total == 1 ? "1 pacote disponível" : total + " pacotes disponíveis"
        );

        for (int i = 0; i < limite; i++) {
            containerPacotesAgenciaPublica.addView(criarCardPacote(pacotesDaAgencia.get(i)));
        }

        if (total > 3) {
            botaoVerTodosPacotesAgenciaPublica.setVisibility(View.VISIBLE);
            botaoVerTodosPacotesAgenciaPublica.setText(
                    mostrandoTodosPacotes ? "Mostrar menos" : "Ver todos os pacotes"
            );
        } else {
            botaoVerTodosPacotesAgenciaPublica.setVisibility(View.GONE);
        }
    }

    private View criarCardPacote(PacoteIntercambio pacote) {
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
        conteudo.setOrientation(LinearLayout.HORIZONTAL);
        conteudo.setGravity(Gravity.CENTER_VERTICAL);
        conteudo.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));

        ImageView imagem = new ImageView(this);
        LinearLayout.LayoutParams imagemParams = new LinearLayout.LayoutParams(
                dpToPx(92),
                dpToPx(82)
        );
        imagem.setLayoutParams(imagemParams);
        imagem.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imagem.setContentDescription("Imagem do pacote");

        PacoteImageUtils.carregarImagemPacote(this, imagem, pacote);

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.setPadding(dpToPx(12), 0, 0, 0);

        LinearLayout.LayoutParams textosParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        textos.setLayoutParams(textosParams);

        TextView titulo = new TextView(this);
        titulo.setText(textoSeguro(pacote.getTitulo(), "Pacote de intercâmbio"));
        titulo.setTextColor(getColor(R.color.text_primary));
        titulo.setTextSize(15);
        titulo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titulo.setMaxLines(2);
        titulo.setEllipsize(TextUtils.TruncateAt.END);

        TextView local = new TextView(this);
        local.setText(montarLocalPacote(pacote));
        local.setTextColor(getColor(R.color.text_secondary));
        local.setTextSize(12);
        local.setPadding(0, dpToPx(4), 0, 0);
        local.setMaxLines(1);
        local.setEllipsize(TextUtils.TruncateAt.END);

        TextView duracao = new TextView(this);
        duracao.setText(textoSeguro(pacote.getDuracao(), "Duração sob consulta"));
        duracao.setTextColor(getColor(R.color.text_secondary));
        duracao.setTextSize(12);
        duracao.setPadding(0, dpToPx(4), 0, 0);
        duracao.setMaxLines(1);
        duracao.setEllipsize(TextUtils.TruncateAt.END);

        TextView preco = new TextView(this);
        preco.setText(textoSeguro(pacote.getPrecoFormatado(), "Preço sob consulta"));
        preco.setTextColor(getColor(R.color.brand_blue));
        preco.setTextSize(14);
        preco.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        preco.setPadding(0, dpToPx(6), 0, 0);
        preco.setMaxLines(1);
        preco.setEllipsize(TextUtils.TruncateAt.END);

        textos.addView(titulo);
        textos.addView(local);
        textos.addView(duracao);
        textos.addView(preco);

        conteudo.addView(imagem);
        conteudo.addView(textos);

        card.addView(conteudo);

        card.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            Intent intent = new Intent(this, DetalhePacoteActivity.class);
            intent.putExtra("pacote", pacote);
            startActivity(intent);
            TransitionHelper.slideForward(this);
        });

        return card;
    }

    private String montarLocalPacote(PacoteIntercambio pacote) {
        String cidade = textoSeguro(pacote.getCidade(), "");
        String pais = textoSeguro(pacote.getPais(), "");

        if (!cidade.isEmpty() && !pais.isEmpty()) {
            return cidade + ", " + pais;
        }

        if (!cidade.isEmpty()) {
            return cidade;
        }

        if (!pais.isEmpty()) {
            return pais;
        }

        return "Destino internacional";
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
        return texto.trim().isEmpty() ? fallback : texto.trim();
    }

    private void preencherPerfilPrivado() {
        textoEmailAgenciaPublica.setText("E-mail oculto por privacidade");
        textoResumoAgenciaPublica.setText("Esta agência optou por manter o perfil comercial mais privado.");
        textoPacotesAtivosAgenciaPublica.setText("—");
        textoAvaliacaoAgenciaPublica.setText("—");
        textoAvaliacoesAgenciaPublica.setText("—");
        textoTituloPacotesAgenciaPublica.setVisibility(View.GONE);
        textoVazioPacotesAgenciaPublica.setVisibility(View.GONE);
        containerPacotesAgenciaPublica.setVisibility(View.GONE);
        botaoVerTodosPacotesAgenciaPublica.setVisibility(View.GONE);
    }

    private boolean isPerfilDaAgenciaLogada() {
        if (sessionManager == null || !sessionManager.estaLogado() || !sessionManager.isContaAgencia()) {
            return false;
        }

        String usernameLogado = textoSeguro(sessionManager.getAgenciaUsername(), "").toLowerCase(Locale.ROOT);
        String emailLogado = textoSeguro(sessionManager.getEmailSessaoAtual(), "").toLowerCase(Locale.ROOT);

        return (!usernameAgencia.isEmpty() && usernameAgencia.equalsIgnoreCase(usernameLogado))
                || (!emailAgencia.isEmpty() && emailAgencia.equalsIgnoreCase(emailLogado));
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void aplicarLayoutPadrao() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}
