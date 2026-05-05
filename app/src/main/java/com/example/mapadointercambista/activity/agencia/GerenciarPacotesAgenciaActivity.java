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
import com.example.mapadointercambista.adapter.pacote.PacoteAdapter;
import com.example.mapadointercambista.adapter.pacote.PacoteAgenciaAdapter;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class GerenciarPacotesAgenciaActivity extends AppCompatActivity {

    private static final String FILTRO_TODOS = "todos";
    private static final String FILTRO_ATIVOS = "ativos";
    private static final String FILTRO_INATIVOS = "inativos";

    private SessionManager sessionManager;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gerenciar_pacotes_agencia);

        sessionManager = new SessionManager(this);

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
                    boolean sucesso = new PacoteStorage(this).atualizarStatusPacote(pacote.getId(), novoStatus);

                    if (sucesso) {
                        Toast.makeText(
                                this,
                                novoStatus ? "Pacote ativado com sucesso." : "Pacote desativado com sucesso.",
                                Toast.LENGTH_SHORT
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

        new AlertDialog.Builder(this)
                .setTitle("Excluir pacote")
                .setMessage("Tem certeza que deseja excluir este pacote? Essa ação não pode ser desfeita.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    boolean sucesso = new PacoteStorage(this).excluirPacote(pacote.getId());

                    if (sucesso) {
                        Toast.makeText(this, "Pacote excluído com sucesso.", Toast.LENGTH_SHORT).show();
                        carregarPacotesDaAgencia();
                    } else {
                        Toast.makeText(this, "Não foi possível excluir o pacote.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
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
        pacotesOriginaisAgencia.clear();
        List<PacoteIntercambio> todosPacotes = new PacoteStorage(this).carregarPacotes();

        for (PacoteIntercambio pacote : todosPacotes) {
            if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
                pacotesOriginaisAgencia.add(pacote);
            }
        }

        aplicarFiltros();
    }

    private void aplicarFiltros() {
        pacotesExibidosAgencia.clear();

        String busca = textoSeguro(textoBuscaAtual).toLowerCase();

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
                    || textoSeguro(pacote.getTitulo()).toLowerCase().contains(busca)
                    || textoSeguro(pacote.getPais()).toLowerCase().contains(busca)
                    || textoSeguro(pacote.getCidade()).toLowerCase().contains(busca)
                    || textoSeguro(pacote.getIdioma()).toLowerCase().contains(busca)
                    || textoSeguro(pacote.getTipoPrograma()).toLowerCase().contains(busca);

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

    private String textoSeguro(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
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