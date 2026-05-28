package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.auth.EscolhaAcessoActivity;
import com.example.mapadointercambista.activity.pacotes.DetalhePacoteActivity;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppNotificationUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.PacoteImageUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeAgenciaActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;

    private TextView textoBoasVindasAgencia;
    private TextView textoPacotesAtivos;
    private TextView textoAvaliacaoMedia;
    private TextView textoComentarios;

    private LinearLayout containerPacotesAgencia;
    private TextView textoVazioPacotesAgencia;

    private View cardCriarNovoPacote;
    private View cardGerenciarPacotes;
    private View cardVerDesempenho;

    private boolean carregandoPacotes = false;
    private boolean avisoFallbackMostrado = false;

    private final List<PacoteIntercambio> pacotesDaAgencia = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_agencia);

        sessionManager = new SessionManager(this);
        pacoteStorage = new PacoteStorage(this);

        if (!validarAcessoAgencia()) {
            return;
        }

        aplicarModoImersivo();
        inicializarViews();
        configurarAcoesRapidas();
        aplicarMicrointeracoes();
        carregarDadosDaAgencia();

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

        AppNotificationUtils.notificarInteressesPacotesDaAgencia(this);
        carregarDadosDaAgencia();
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

    private void carregarDadosDaAgencia() {
        configurarBoasVindas();
        carregarPacotesDaApi();
    }

    private void configurarBoasVindas() {
        String nomeFantasia = sessionManager.getAgenciaNomeFantasia();

        if (nomeFantasia == null || nomeFantasia.trim().isEmpty()) {
            nomeFantasia = "Agência";
        }

        textoBoasVindasAgencia.setText("Olá, " + nomeFantasia);
    }

    private void carregarPacotesDaApi() {
        if (carregandoPacotes) {
            return;
        }

        String usernameAgencia = sessionManager.getAgenciaUsername();

        if (isBlank(usernameAgencia)) {
            Toast.makeText(
                    this,
                    "Não foi possível identificar o username da agência.",
                    Toast.LENGTH_LONG
            ).show();
            carregarPacotesLocaisComoFallback();
            return;
        }

        carregandoPacotes = true;
        aplicarEstadoCarregando();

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

    private void aplicarEstadoCarregando() {
        textoPacotesAtivos.setText("...");
        textoAvaliacaoMedia.setText("...");
        textoComentarios.setText("...");

        if (containerPacotesAgencia != null) {
            containerPacotesAgencia.removeAllViews();
        }

        if (textoVazioPacotesAgencia != null) {
            textoVazioPacotesAgencia.setVisibility(View.VISIBLE);
            textoVazioPacotesAgencia.setText("Carregando pacotes da agência...");
        }
    }

    private void carregarPacotesLocaisComoFallback() {
        List<PacoteIntercambio> locais = pacoteStorage.carregarPacotes();
        atualizarPacotesDaAgencia(locais);

        if (!avisoFallbackMostrado && !pacotesDaAgencia.isEmpty()) {
            avisoFallbackMostrado = true;
            Toast.makeText(
                    this,
                    "Não foi possível carregar a API. Exibindo dados salvos no app.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void atualizarPacotesDaAgencia(List<PacoteIntercambio> todosPacotes) {
        pacotesDaAgencia.clear();

        if (todosPacotes != null) {
            for (PacoteIntercambio pacote : todosPacotes) {
                if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
                    pacotesDaAgencia.add(pacote);
                }
            }
        }

        atualizarMetricas();
        carregarPacotesDaAgenciaNaTela();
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

        adicionarPacotesLocaisQueAindaNaoVieramDaApi(resultado);

        return resultado;
    }

    private void aplicarDadosLocaisNoPacoteApi(PacoteIntercambio pacoteApi,
                                               PacoteIntercambio pacoteLocal) {
        if (pacoteApi == null || pacoteLocal == null) {
            return;
        }

        if (!isBlank(pacoteLocal.getTitulo())) {
            pacoteApi.setTitulo(pacoteLocal.getTitulo());
        }

        if (!isBlank(pacoteLocal.getPais())) {
            pacoteApi.setPais(pacoteLocal.getPais());
        }

        if (!isBlank(pacoteLocal.getCidade())) {
            pacoteApi.setCidade(pacoteLocal.getCidade());
        }

        if (!isBlank(pacoteLocal.getDestinoId())) {
            pacoteApi.setDestinoId(pacoteLocal.getDestinoId());
        }

        if (!isBlank(pacoteLocal.getIdioma())) {
            pacoteApi.setIdioma(pacoteLocal.getIdioma());
        }

        if (!isBlank(pacoteLocal.getTipoPrograma())) {
            pacoteApi.setTipoPrograma(pacoteLocal.getTipoPrograma());
        }

        if (!isBlank(pacoteLocal.getDuracao())) {
            pacoteApi.setDuracao(pacoteLocal.getDuracao());
        }

        if (isBlank(pacoteApi.getImagemUri()) && !isBlank(pacoteLocal.getImagemUri())) {
            pacoteApi.setImagemUri(pacoteLocal.getImagemUri());
        }

        if (!isBlank(pacoteLocal.getPrecoFormatado())) {
            pacoteApi.setPrecoFormatado(pacoteLocal.getPrecoFormatado());
        }

        if (!isBlank(pacoteLocal.getDescricao())) {
            pacoteApi.setDescricao(pacoteLocal.getDescricao());
        }

        if (!isBlank(pacoteLocal.getAgenciaNome())) {
            pacoteApi.setAgenciaNome(pacoteLocal.getAgenciaNome());
        }

        if (!isBlank(pacoteLocal.getAgenciaUsername())) {
            pacoteApi.setAgenciaUsername(pacoteLocal.getAgenciaUsername());
        }

        if (!isBlank(pacoteLocal.getAgenciaEmail())) {
            pacoteApi.setAgenciaEmail(pacoteLocal.getAgenciaEmail());
        }

        pacoteApi.setAtivo(pacoteLocal.isAtivo());
        pacoteApi.setVisualizacoes(pacoteLocal.getVisualizacoes());

        if (pacoteLocal.getListaAvaliacoes() != null && !pacoteLocal.getListaAvaliacoes().isEmpty()) {
            pacoteApi.setListaAvaliacoes(pacoteLocal.getListaAvaliacoes());
        }
    }

    private void adicionarPacotesLocaisQueAindaNaoVieramDaApi(List<PacoteIntercambio> resultado) {
        List<PacoteIntercambio> locais = pacoteStorage.carregarPacotes();

        for (PacoteIntercambio pacoteLocal : locais) {
            if (pacoteLocal == null || isBlank(pacoteLocal.getId())) {
                continue;
            }

            boolean jaExiste = false;

            for (PacoteIntercambio pacoteResultado : resultado) {
                if (pacoteResultado != null
                        && pacoteResultado.getId() != null
                        && pacoteResultado.getId().equalsIgnoreCase(pacoteLocal.getId())) {
                    jaExiste = true;
                    break;
                }
            }

            if (!jaExiste && PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteLocal, sessionManager)) {
                resultado.add(pacoteLocal);
            }
        }
    }

    private void atualizarMetricas() {
        int pacotesAtivos = 0;
        int totalAvaliacoes = 0;
        float somaNotasPonderadas = 0f;

        for (PacoteIntercambio pacote : pacotesDaAgencia) {
            if (pacote == null) {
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
                ? String.format(Locale.getDefault(), "%.1f", media)
                : "0,0");
        textoComentarios.setText(String.valueOf(totalAvaliacoes));
    }

    private void carregarPacotesDaAgenciaNaTela() {
        containerPacotesAgencia.removeAllViews();

        if (pacotesDaAgencia.isEmpty()) {
            textoVazioPacotesAgencia.setVisibility(View.VISIBLE);
            textoVazioPacotesAgencia.setText("Você ainda não possui pacotes cadastrados. Crie seu primeiro pacote para começar.");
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

        LinearLayout conteudoHorizontal = new LinearLayout(this);
        conteudoHorizontal.setOrientation(LinearLayout.HORIZONTAL);
        conteudoHorizontal.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        conteudoHorizontal.setGravity(android.view.Gravity.CENTER_VERTICAL);

        ImageView imagem = new ImageView(this);
        LinearLayout.LayoutParams imagemParams = new LinearLayout.LayoutParams(
                dpToPx(86),
                dpToPx(82)
        );
        imagem.setLayoutParams(imagemParams);
        imagem.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imagem.setContentDescription("Imagem do pacote");

        PacoteImageUtils.carregarImagemPacote(this, imagem, pacote);

        LinearLayout conteudoTexto = new LinearLayout(this);
        conteudoTexto.setOrientation(LinearLayout.VERTICAL);
        conteudoTexto.setPadding(dpToPx(12), 0, 0, 0);

        LinearLayout.LayoutParams textoParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        conteudoTexto.setLayoutParams(textoParams);

        TextView titulo = new TextView(this);
        titulo.setText(textoSeguro(pacote.getTitulo(), "Pacote sem título"));
        titulo.setTextColor(getColor(R.color.text_primary));
        titulo.setTextSize(15);
        titulo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titulo.setMaxLines(2);
        titulo.setEllipsize(android.text.TextUtils.TruncateAt.END);

        TextView descricao = new TextView(this);
        descricao.setText(montarResumoPacote(pacote));
        descricao.setTextColor(getColor(R.color.text_secondary));
        descricao.setTextSize(12);
        descricao.setPadding(0, dpToPx(5), 0, 0);
        descricao.setMaxLines(2);
        descricao.setEllipsize(android.text.TextUtils.TruncateAt.END);

        TextView duracao = new TextView(this);
        duracao.setText(textoSeguro(pacote.getDuracao(), "Duração não informada"));
        duracao.setTextColor(getColor(R.color.text_secondary));
        duracao.setTextSize(12);
        duracao.setPadding(0, dpToPx(5), 0, 0);
        duracao.setMaxLines(1);
        duracao.setEllipsize(android.text.TextUtils.TruncateAt.END);

        TextView status = new TextView(this);
        status.setText(pacote.isAtivo() ? "Ativo" : "Inativo");
        status.setTextColor(getColor(pacote.isAtivo() ? R.color.green_like_active : R.color.text_secondary));
        status.setTextSize(12);
        status.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        status.setPadding(0, dpToPx(7), 0, 0);

        conteudoTexto.addView(titulo);
        conteudoTexto.addView(descricao);
        conteudoTexto.addView(duracao);
        conteudoTexto.addView(status);

        conteudoHorizontal.addView(imagem);
        conteudoHorizontal.addView(conteudoTexto);

        card.addView(conteudoHorizontal);

        card.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            Intent intent = new Intent(this, DetalhePacoteActivity.class);
            intent.putExtra("pacote", pacote);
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

    private void configurarAcoesRapidas() {
        cardCriarNovoPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, CriarPacoteAgenciaActivity.class));
            TransitionHelper.slideForward(this);
        });

        cardGerenciarPacotes.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, GerenciarPacotesAgenciaActivity.class));
            TransitionHelper.slideForward(this);
        });

        cardVerDesempenho.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, DashboardAgenciaActivity.class));
            TransitionHelper.slideForward(this);
        });
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(cardCriarNovoPacote);
        AnimationUtils.applyPressAnimation(cardGerenciarPacotes);
        AnimationUtils.applyPressAnimation(cardVerDesempenho);
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
        return texto.trim().isEmpty() ? fallback : texto.trim();
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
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
