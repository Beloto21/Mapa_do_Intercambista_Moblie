package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppNotificationUtils;
import com.example.mapadointercambista.util.DashboardChartUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardAgenciaActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;

    private TextView textoResumoDashboard;
    private TextView textoVisualizacoesDashboard;
    private TextView textoAvaliacaoDashboard;
    private TextView textoComentariosDashboard;
    private TextView textoPacotesAtivosDashboard;

    private TextView textoTopPacote1;
    private TextView textoTopPacote2;
    private TextView textoTopPacote3;

    private TextView textoVerTodosTopPacotes;
    private View botaoVoltarDashboardAgencia;

    private BarChart graficoVisualizacoesDashboard;
    private PieChart graficoStatusPacotesDashboard;
    private HorizontalBarChart graficoEngajamentoDashboard;

    private boolean carregandoMetricas = false;
    private boolean avisoFallbackMostrado = false;

    private final List<PacoteIntercambio> pacotesDaAgencia = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard_agencia);

        sessionManager = new SessionManager(this);
        pacoteStorage = new PacoteStorage(this);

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
            AppNotificationUtils.notificarInteressesPacotesDaAgencia(this);
            carregarMetricas();
        }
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
        textoResumoDashboard = findViewById(R.id.textoResumoDashboard);
        textoVisualizacoesDashboard = findViewById(R.id.textoVisualizacoesDashboard);
        textoAvaliacaoDashboard = findViewById(R.id.textoAvaliacaoDashboard);
        textoComentariosDashboard = findViewById(R.id.textoComentariosDashboard);
        textoPacotesAtivosDashboard = findViewById(R.id.textoPacotesAtivosDashboard);

        textoTopPacote1 = findViewById(R.id.textoTopPacote1);
        textoTopPacote2 = findViewById(R.id.textoTopPacote2);
        textoTopPacote3 = findViewById(R.id.textoTopPacote3);

        textoVerTodosTopPacotes = findViewById(R.id.textoVerTodosTopPacotes);
        botaoVoltarDashboardAgencia = findViewById(R.id.botaoVoltarDashboardAgencia);

        graficoVisualizacoesDashboard = findViewById(R.id.graficoVisualizacoesDashboard);
        graficoStatusPacotesDashboard = findViewById(R.id.graficoStatusPacotesDashboard);
        graficoEngajamentoDashboard = findViewById(R.id.graficoEngajamentoDashboard);
    }

    private void configurarAcoes() {
        botaoVoltarDashboardAgencia.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        textoVerTodosTopPacotes.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, GerenciarPacotesAgenciaActivity.class));
            TransitionHelper.slideForward(this);
        });

        AnimationUtils.applyPressAnimation(botaoVoltarDashboardAgencia);
        AnimationUtils.applyPressAnimation(textoVerTodosTopPacotes);
    }

    private void carregarMetricas() {
        if (carregandoMetricas) {
            return;
        }

        String usernameAgencia = sessionManager.getAgenciaUsername();

        if (isBlank(usernameAgencia)) {
            Toast.makeText(
                    this,
                    "Não foi possível identificar o username da agência.",
                    Toast.LENGTH_LONG
            ).show();
            carregarMetricasLocaisComoFallback();
            return;
        }

        carregandoMetricas = true;
        aplicarEstadoCarregando();

        ApiClient.getApiService(this)
                .getPacotesPorAgencia(usernameAgencia.trim().toLowerCase(java.util.Locale.ROOT))
                .enqueue(new Callback<List<DestinoResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<DestinoResponseDto>> call,
                                           Response<List<DestinoResponseDto>> response) {
                        carregandoMetricas = false;

                        if (response.isSuccessful() && response.body() != null) {
                            List<PacoteIntercambio> pacotesApi = PacoteApiMapper.mapearLista(response.body());
                            List<PacoteIntercambio> pacotesMesclados = mesclarComDadosLocais(pacotesApi);

                            atualizarDashboardComPacotes(pacotesMesclados);
                            return;
                        }

                        carregarMetricasLocaisComoFallback();
                    }

                    @Override
                    public void onFailure(Call<List<DestinoResponseDto>> call, Throwable t) {
                        carregandoMetricas = false;
                        carregarMetricasLocaisComoFallback();
                    }
                });
    }

    private void aplicarEstadoCarregando() {
        textoResumoDashboard.setText("Carregando desempenho dos seus pacotes...");

        textoVisualizacoesDashboard.setText("...");
        textoAvaliacaoDashboard.setText("...");
        textoComentariosDashboard.setText("...");
        textoPacotesAtivosDashboard.setText("...");

        textoTopPacote1.setText("1. Carregando pacotes...");
        textoTopPacote2.setText("2. Carregando pacotes...");
        textoTopPacote3.setText("3. Carregando pacotes...");

        limparGraficos();
    }

    private void limparGraficos() {
        if (graficoVisualizacoesDashboard != null) {
            graficoVisualizacoesDashboard.clear();
            graficoVisualizacoesDashboard.invalidate();
        }

        if (graficoStatusPacotesDashboard != null) {
            graficoStatusPacotesDashboard.clear();
            graficoStatusPacotesDashboard.invalidate();
        }

        if (graficoEngajamentoDashboard != null) {
            graficoEngajamentoDashboard.clear();
            graficoEngajamentoDashboard.invalidate();
        }
    }

    private void carregarMetricasLocaisComoFallback() {
        List<PacoteIntercambio> locais = pacoteStorage.carregarPacotes();
        atualizarDashboardComPacotes(locais);

        if (!avisoFallbackMostrado && !pacotesDaAgencia.isEmpty()) {
            avisoFallbackMostrado = true;
            Toast.makeText(
                    this,
                    "Não foi possível carregar a API. Exibindo métricas salvas no app.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void atualizarDashboardComPacotes(List<PacoteIntercambio> todosPacotes) {
        pacotesDaAgencia.clear();

        if (todosPacotes != null) {
            for (PacoteIntercambio pacote : todosPacotes) {
                if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
                    pacotesDaAgencia.add(pacote);
                }
            }
        }

        atualizarMetricasEGraficos();
        carregarTopPacotes();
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
        pacoteApi.setVisualizacoes(Math.max(pacoteLocal.getVisualizacoes(), pacoteApi.getVisualizacoes()));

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

    private void atualizarMetricasEGraficos() {
        int totalAvaliacoes = 0;
        float somaNotasPonderadas = 0f;
        int visualizacoes = 0;
        int pacotesAtivos = 0;
        int pacotesInativos = 0;

        for (PacoteIntercambio pacote : pacotesDaAgencia) {
            if (pacote == null) {
                continue;
            }

            if (pacote.isAtivo()) {
                pacotesAtivos++;
            } else {
                pacotesInativos++;
            }

            int avaliacoes = Math.max(pacote.getAvaliacoes(), 0);
            totalAvaliacoes += avaliacoes;

            if (avaliacoes > 0) {
                somaNotasPonderadas += pacote.getNota() * avaliacoes;
            }

            visualizacoes += Math.max(pacote.getVisualizacoes(), 0);
        }

        float media = totalAvaliacoes > 0 ? somaNotasPonderadas / totalAvaliacoes : 0f;

        textoVisualizacoesDashboard.setText(String.valueOf(visualizacoes));
        textoAvaliacaoDashboard.setText(totalAvaliacoes > 0
                ? String.format(Locale.getDefault(), "%.1f", media)
                : "0,0");
        textoComentariosDashboard.setText(String.valueOf(totalAvaliacoes));
        textoPacotesAtivosDashboard.setText(String.valueOf(pacotesAtivos));

        atualizarResumoDashboard(
                pacotesAtivos,
                pacotesInativos,
                visualizacoes,
                totalAvaliacoes,
                media
        );

        DashboardChartUtils.configurarGraficoVisualizacoes(
                this,
                graficoVisualizacoesDashboard,
                pacotesDaAgencia
        );

        DashboardChartUtils.configurarGraficoStatus(
                this,
                graficoStatusPacotesDashboard,
                pacotesAtivos,
                pacotesInativos
        );

        DashboardChartUtils.configurarGraficoEngajamento(
                this,
                graficoEngajamentoDashboard,
                pacotesDaAgencia
        );
    }

    private void atualizarResumoDashboard(int pacotesAtivos,
                                          int pacotesInativos,
                                          int visualizacoes,
                                          int totalAvaliacoes,
                                          float media) {
        int totalPacotes = pacotesAtivos + pacotesInativos;

        if (totalPacotes <= 0) {
            textoResumoDashboard.setText("Crie pacotes para começar a acompanhar o desempenho da sua agência.");
            return;
        }

        String resumo = totalPacotes == 1
                ? "1 pacote monitorado"
                : totalPacotes + " pacotes monitorados";

        resumo += " • " + pacotesAtivos + " ativos";

        if (visualizacoes > 0) {
            resumo += " • " + visualizacoes + " visualizações";
        }

        if (totalAvaliacoes > 0) {
            resumo += " • média " + String.format(Locale.getDefault(), "%.1f", media);
        }

        textoResumoDashboard.setText(resumo);
    }

    private void carregarTopPacotes() {
        List<PacoteIntercambio> ordenados = new ArrayList<>(pacotesDaAgencia);

        Collections.sort(ordenados, (a, b) -> {
            int porVisualizacoes = Integer.compare(
                    Math.max(b.getVisualizacoes(), 0),
                    Math.max(a.getVisualizacoes(), 0)
            );

            if (porVisualizacoes != 0) {
                return porVisualizacoes;
            }

            int porAvaliacoes = Integer.compare(
                    Math.max(b.getAvaliacoes(), 0),
                    Math.max(a.getAvaliacoes(), 0)
            );

            if (porAvaliacoes != 0) {
                return porAvaliacoes;
            }

            return Float.compare(
                    Math.max(b.getNota(), 0f),
                    Math.max(a.getNota(), 0f)
            );
        });

        textoTopPacote1.setText(montarLinhaTopPacote(ordenados, 0));
        textoTopPacote2.setText(montarLinhaTopPacote(ordenados, 1));
        textoTopPacote3.setText(montarLinhaTopPacote(ordenados, 2));
    }

    private String montarLinhaTopPacote(List<PacoteIntercambio> pacotes, int posicao) {
        if (pacotes == null || pacotes.size() <= posicao) {
            return (posicao + 1) + ". Nenhum pacote disponível";
        }

        PacoteIntercambio pacote = pacotes.get(posicao);

        String titulo = textoSeguro(pacote.getTitulo(), "Pacote sem título");
        int visualizacoes = Math.max(pacote.getVisualizacoes(), 0);
        int avaliacoes = Math.max(pacote.getAvaliacoes(), 0);

        if (visualizacoes > 0) {
            return (posicao + 1) + ". " + titulo + "    " + visualizacoes + " visualizações >";
        }

        if (avaliacoes > 0) {
            return (posicao + 1) + ". " + titulo + "    " + avaliacoes + " avaliações >";
        }

        return (posicao + 1) + ". " + titulo + "    recém-cadastrado >";
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
        return texto.trim().isEmpty() ? fallback : texto.trim();
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}
