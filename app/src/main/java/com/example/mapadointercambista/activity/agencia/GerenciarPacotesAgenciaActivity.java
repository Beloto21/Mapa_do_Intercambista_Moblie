package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.pacotes.DetalhePacoteActivity;
import com.example.mapadointercambista.adapter.pacote.PacoteAgenciaAdapter;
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
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GerenciarPacotesAgenciaActivity extends AppCompatActivity {

    private static final String FILTRO_TODOS = "todos";
    private static final String FILTRO_ATIVOS = "ativos";
    private static final String FILTRO_INATIVOS = "inativos";

    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;

    private RecyclerView listaPacotesAgencia;
    private LinearLayout containerVazioPacotesAgencia;

    private EditText barraPesquisaPacotesAgencia;
    private TextView textoResumoPacotesAgencia;

    private TextView abaTodosPacotesAgencia;
    private TextView abaAtivosPacotesAgencia;
    private TextView abaInativosPacotesAgencia;

    private View indicadorTodosPacotesAgencia;
    private View indicadorAtivosPacotesAgencia;
    private View indicadorInativosPacotesAgencia;

    private View botaoVoltarGerenciarPacotes;
    private MaterialButton botaoCriarNovoPacoteAgencia;

    private PacoteAgenciaAdapter adapter;

    private final List<PacoteIntercambio> pacotesOriginaisAgencia = new ArrayList<>();
    private final List<PacoteIntercambio> pacotesExibidosAgencia = new ArrayList<>();

    private String filtroStatusAtual = FILTRO_TODOS;
    private String textoBuscaAtual = "";

    private boolean carregandoPacotes = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gerenciar_pacotes_agencia);

        sessionManager = new SessionManager(this);
        pacoteStorage = new PacoteStorage(this);

        if (!validarAcessoAgencia()) {
            return;
        }

        aplicarModoImersivo();
        inicializarViews();
        configurarLista();
        configurarBusca();
        configurarAcoes();
        aplicarMicrointeracoes();
        carregarPacotesDaAgencia();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();

        if (sessionManager != null && sessionManager.estaLogado() && sessionManager.isContaAgencia()) {
            AppNotificationUtils.notificarInteressesPacotesDaAgencia(this);
            carregarPacotesDaAgencia();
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
        listaPacotesAgencia = findViewById(R.id.listaPacotesAgencia);
        containerVazioPacotesAgencia = findViewById(R.id.containerVazioPacotesAgencia);

        barraPesquisaPacotesAgencia = findViewById(R.id.barraPesquisaPacotesAgencia);
        textoResumoPacotesAgencia = findViewById(R.id.textoResumoPacotesAgencia);

        abaTodosPacotesAgencia = findViewById(R.id.abaTodosPacotesAgencia);
        abaAtivosPacotesAgencia = findViewById(R.id.abaAtivosPacotesAgencia);
        abaInativosPacotesAgencia = findViewById(R.id.abaInativosPacotesAgencia);

        indicadorTodosPacotesAgencia = findViewById(R.id.indicadorTodosPacotesAgencia);
        indicadorAtivosPacotesAgencia = findViewById(R.id.indicadorAtivosPacotesAgencia);
        indicadorInativosPacotesAgencia = findViewById(R.id.indicadorInativosPacotesAgencia);

        botaoVoltarGerenciarPacotes = findViewById(R.id.botaoVoltarGerenciarPacotes);
        botaoCriarNovoPacoteAgencia = findViewById(R.id.botaoCriarNovoPacoteAgencia);
    }

    private void configurarLista() {
        listaPacotesAgencia.setLayoutManager(new LinearLayoutManager(this));
        listaPacotesAgencia.setHasFixedSize(false);
        listaPacotesAgencia.setItemViewCacheSize(8);
        listaPacotesAgencia.setItemAnimator(null);

        adapter = new PacoteAgenciaAdapter(
                this,
                pacotesExibidosAgencia,
                new PacoteAgenciaAdapter.OnPacoteAgenciaClickListener() {
                    @Override
                    public void onAbrirDetalhe(PacoteIntercambio pacote) {
                        Intent intent = new Intent(GerenciarPacotesAgenciaActivity.this, DetalhePacoteActivity.class);
                        intent.putExtra("pacote", pacote);
                        startActivity(intent);
                    }

                    @Override
                    public void onEditar(PacoteIntercambio pacote) {
                        Intent intent = new Intent(GerenciarPacotesAgenciaActivity.this, CriarPacoteAgenciaActivity.class);
                        intent.putExtra(CriarPacoteAgenciaActivity.EXTRA_MODO_EDICAO, true);
                        intent.putExtra(CriarPacoteAgenciaActivity.EXTRA_PACOTE_ID, pacote.getId());
                        startActivity(intent);
                    }

                    @Override
                    public void onAlterarStatus(PacoteIntercambio pacote) {
                        confirmarAlteracaoStatus(pacote);
                    }

                    @Override
                    public void onExcluir(PacoteIntercambio pacote) {
                        confirmarExclusaoPacote(pacote);
                    }
                }
        );

        listaPacotesAgencia.setAdapter(adapter);
    }

    private void configurarBusca() {
        barraPesquisaPacotesAgencia.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBuscaAtual = InputSecurityUtils.sanitizeUserText(
                        s != null ? s.toString() : ""
                );

                aplicarFiltros();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void configurarAcoes() {
        botaoVoltarGerenciarPacotes.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        abaTodosPacotesAgencia.setOnClickListener(v -> {
            filtroStatusAtual = FILTRO_TODOS;
            aplicarFiltros();
        });

        abaAtivosPacotesAgencia.setOnClickListener(v -> {
            filtroStatusAtual = FILTRO_ATIVOS;
            aplicarFiltros();
        });

        abaInativosPacotesAgencia.setOnClickListener(v -> {
            filtroStatusAtual = FILTRO_INATIVOS;
            aplicarFiltros();
        });

        botaoCriarNovoPacoteAgencia.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, CriarPacoteAgenciaActivity.class));
        });
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(botaoVoltarGerenciarPacotes);
        AnimationUtils.applyPressAnimation(abaTodosPacotesAgencia);
        AnimationUtils.applyPressAnimation(abaAtivosPacotesAgencia);
        AnimationUtils.applyPressAnimation(abaInativosPacotesAgencia);
        AnimationUtils.applyPressAnimation(botaoCriarNovoPacoteAgencia);
        AnimationUtils.applyPressAnimation(barraPesquisaPacotesAgencia);
    }

    private void carregarPacotesDaAgencia() {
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
        setLoadingPacotes(true);

        ApiClient.getApiService(this)
                .getPacotesPorAgencia(usernameAgencia.trim().toLowerCase(java.util.Locale.ROOT))
                .enqueue(new Callback<List<DestinoResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<DestinoResponseDto>> call,
                                           Response<List<DestinoResponseDto>> response) {
                        carregandoPacotes = false;
                        setLoadingPacotes(false);

                        if (response.isSuccessful() && response.body() != null) {
                            List<PacoteIntercambio> pacotesApi = PacoteApiMapper.mapearLista(response.body());
                            List<PacoteIntercambio> pacotesMesclados = mesclarComDadosLocais(pacotesApi);

                            atualizarListaDaAgencia(pacotesMesclados);
                            return;
                        }

                        carregarPacotesLocaisComoFallback();
                    }

                    @Override
                    public void onFailure(Call<List<DestinoResponseDto>> call, Throwable t) {
                        carregandoPacotes = false;
                        setLoadingPacotes(false);
                        carregarPacotesLocaisComoFallback();
                    }
                });
    }

    private void atualizarListaDaAgencia(List<PacoteIntercambio> todosPacotes) {
        pacotesOriginaisAgencia.clear();

        if (todosPacotes != null) {
            for (PacoteIntercambio pacote : todosPacotes) {
                if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
                    pacotesOriginaisAgencia.add(pacote);
                }
            }
        }

        aplicarFiltros();
    }

    private void carregarPacotesLocaisComoFallback() {
        List<PacoteIntercambio> todosPacotes = pacoteStorage.carregarPacotes();
        atualizarListaDaAgencia(todosPacotes);

        if (!pacotesOriginaisAgencia.isEmpty()) {
            Toast.makeText(
                    this,
                    "Não foi possível carregar a API. Exibindo pacotes salvos no app.",
                    Toast.LENGTH_SHORT
            ).show();
        }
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
        if (!isBlank(pacoteLocal.getTitulo())) {
            pacoteApi.setTitulo(pacoteLocal.getTitulo());
        }

        if (!isBlank(pacoteLocal.getPais())) {
            pacoteApi.setPais(pacoteLocal.getPais());
        }

        if (!isBlank(pacoteLocal.getCidade())) {
            pacoteApi.setCidade(pacoteLocal.getCidade());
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

        if (!isBlank(pacoteLocal.getDescricao())) {
            pacoteApi.setDescricao(pacoteLocal.getDescricao());
        }

        if (!isBlank(pacoteLocal.getPrecoFormatado())) {
            pacoteApi.setPrecoFormatado(pacoteLocal.getPrecoFormatado());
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
        pacoteApi.setListaAvaliacoes(pacoteLocal.getListaAvaliacoes());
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

    private void confirmarAlteracaoStatus(PacoteIntercambio pacote) {
        if (pacote == null) {
            return;
        }

        if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
            Toast.makeText(this, "Você não tem permissão para alterar este pacote.", Toast.LENGTH_SHORT).show();
            carregarPacotesDaAgencia();
            return;
        }

        boolean novoStatus = !pacote.isAtivo();

        String titulo = novoStatus ? "Ativar pacote" : "Desativar pacote";
        String mensagem = novoStatus
                ? "Deseja ativar este pacote para que ele volte a aparecer como disponível?"
                : "Deseja desativar este pacote? Ele continuará salvo, mas será marcado como inativo.";

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensagem)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(novoStatus ? "Ativar" : "Desativar", (dialog, which) -> {
                    garantirPacoteExisteLocalmente(pacote);

                    boolean sucesso = pacoteStorage.atualizarStatusPacote(pacote.getId(), novoStatus);

                    if (sucesso) {
                        Toast.makeText(
                                this,
                                novoStatus
                                        ? "Pacote ativado localmente. A API ainda não sincroniza status."
                                        : "Pacote desativado localmente. A API ainda não sincroniza status.",
                                Toast.LENGTH_LONG
                        ).show();

                        carregarPacotesDaAgencia();
                    } else {
                        Toast.makeText(this, "Não foi possível alterar o status.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void confirmarExclusaoPacote(PacoteIntercambio pacote) {
        if (pacote == null) {
            return;
        }

        if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
            Toast.makeText(this, "Você não tem permissão para excluir este pacote.", Toast.LENGTH_SHORT).show();
            carregarPacotesDaAgencia();
            return;
        }

        if (isPacoteDaApi(pacote)) {
            Toast.makeText(
                    this,
                    "Exclusão online ainda não está disponível na API. Quando o backend liberar, conectamos essa ação.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Excluir pacote")
                .setMessage("Tem certeza que deseja excluir este pacote? Essa ação não pode ser desfeita.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    boolean sucesso = pacoteStorage.excluirPacote(pacote.getId());

                    if (sucesso) {
                        Toast.makeText(this, "Pacote excluído com sucesso.", Toast.LENGTH_SHORT).show();
                        carregarPacotesDaAgencia();
                    } else {
                        Toast.makeText(this, "Não foi possível excluir o pacote.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void garantirPacoteExisteLocalmente(PacoteIntercambio pacote) {
        if (pacote == null || isBlank(pacote.getId())) {
            return;
        }

        PacoteIntercambio local = pacoteStorage.buscarPacotePorId(pacote.getId());

        if (local == null) {
            pacoteStorage.adicionarPacote(pacote);
        }
    }

    private boolean isPacoteDaApi(PacoteIntercambio pacote) {
        if (pacote == null || isBlank(pacote.getId())) {
            return false;
        }

        return !pacote.getId().startsWith("pacote_");
    }

    private void aplicarFiltros() {
        pacotesExibidosAgencia.clear();

        String busca = textoSeguro(textoBuscaAtual).toLowerCase(java.util.Locale.ROOT);

        for (PacoteIntercambio pacote : pacotesOriginaisAgencia) {
            if (pacote == null) {
                continue;
            }

            boolean correspondeStatus;

            if (FILTRO_ATIVOS.equals(filtroStatusAtual)) {
                correspondeStatus = pacote.isAtivo();
            } else if (FILTRO_INATIVOS.equals(filtroStatusAtual)) {
                correspondeStatus = !pacote.isAtivo();
            } else {
                correspondeStatus = true;
            }

            boolean correspondeBusca = busca.isEmpty()
                    || textoSeguro(pacote.getTitulo()).toLowerCase(java.util.Locale.ROOT).contains(busca)
                    || textoSeguro(pacote.getPais()).toLowerCase(java.util.Locale.ROOT).contains(busca)
                    || textoSeguro(pacote.getCidade()).toLowerCase(java.util.Locale.ROOT).contains(busca)
                    || textoSeguro(pacote.getIdioma()).toLowerCase(java.util.Locale.ROOT).contains(busca)
                    || textoSeguro(pacote.getTipoPrograma()).toLowerCase(java.util.Locale.ROOT).contains(busca);

            if (correspondeStatus && correspondeBusca) {
                pacotesExibidosAgencia.add(pacote);
            }
        }

        atualizarAbas();
        atualizarEstadoTela();
        adapter.notifyDataSetChanged();
    }

    private void atualizarAbas() {
        boolean todos = FILTRO_TODOS.equals(filtroStatusAtual);
        boolean ativos = FILTRO_ATIVOS.equals(filtroStatusAtual);
        boolean inativos = FILTRO_INATIVOS.equals(filtroStatusAtual);

        abaTodosPacotesAgencia.setTextColor(ContextCompat.getColor(this, todos ? R.color.brand_blue : R.color.text_primary));
        abaAtivosPacotesAgencia.setTextColor(ContextCompat.getColor(this, ativos ? R.color.brand_blue : R.color.text_primary));
        abaInativosPacotesAgencia.setTextColor(ContextCompat.getColor(this, inativos ? R.color.brand_blue : R.color.text_primary));

        indicadorTodosPacotesAgencia.setVisibility(todos ? View.VISIBLE : View.INVISIBLE);
        indicadorAtivosPacotesAgencia.setVisibility(ativos ? View.VISIBLE : View.INVISIBLE);
        indicadorInativosPacotesAgencia.setVisibility(inativos ? View.VISIBLE : View.INVISIBLE);
    }

    private void atualizarEstadoTela() {
        int total = pacotesOriginaisAgencia.size();
        int exibidos = pacotesExibidosAgencia.size();

        if (textoBuscaAtual != null && !textoBuscaAtual.trim().isEmpty()) {
            textoResumoPacotesAgencia.setText(
                    exibidos == 1
                            ? "1 pacote encontrado na busca"
                            : exibidos + " pacotes encontrados na busca"
            );
        } else {
            textoResumoPacotesAgencia.setText(
                    total == 1
                            ? "1 pacote cadastrado pela sua agência"
                            : total + " pacotes cadastrados pela sua agência"
            );
        }

        boolean vazio = pacotesExibidosAgencia.isEmpty();

        containerVazioPacotesAgencia.setVisibility(vazio ? View.VISIBLE : View.GONE);
        listaPacotesAgencia.setVisibility(vazio ? View.GONE : View.VISIBLE);
    }

    private void setLoadingPacotes(boolean loading) {
        barraPesquisaPacotesAgencia.setEnabled(!loading);
        botaoCriarNovoPacoteAgencia.setEnabled(!loading);

        if (loading) {
            textoResumoPacotesAgencia.setText("Carregando pacotes da API...");
            containerVazioPacotesAgencia.setVisibility(View.GONE);
        }
    }

    private String textoSeguro(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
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
