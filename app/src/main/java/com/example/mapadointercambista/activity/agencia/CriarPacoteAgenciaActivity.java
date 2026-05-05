package com.example.mapadointercambista.activity.agencia;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.destino.Destino;
import com.example.mapadointercambista.model.destino.DestinoRepository;
import com.example.mapadointercambista.model.destino.DestinoStorage;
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

public class CriarPacoteAgenciaActivity extends AppCompatActivity {
    public static final String EXTRA_MODO_EDICAO = "modo_edicao";
    public static final String EXTRA_PACOTE_ID = "pacote_id";
    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;
    private EditText inputTituloPacote;
    private EditText inputCidadePacote;
    private EditText inputIdiomaPacote;
    private EditText inputTipoProgramaPacote;
    private EditText inputDuracaoPacote;
    private EditText inputPrecoPacote;
    private EditText inputDescricaoPacote;

    private Spinner spinnerDestinoPacote;
    private TextView textoTituloCriarPacote;
    private MaterialButton botaoSalvarPacote;
    private View botaoVoltarCriarPacote;
    private boolean modoEdicao = false;
    private String pacoteIdEdicao = "";
    private PacoteIntercambio pacoteEmEdicao;
    private final List<Destino> destinosDisponiveis = new ArrayList<>();
    private boolean salvandoPacote = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_criar_pacote_agencia);

        sessionManager = new SessionManager(this);
        pacoteStorage = new PacoteStorage(this);

        if (!validarAcessoAgencia()) {
            return;
        }

        aplicarModoImersivo();
        inicializarViews();
        carregarModoEdicao();
        configurarSpinnerDestinos();
        configurarAcoes();
        aplicarMicrointeracoes();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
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
            Toast.makeText(this, "Acesse com uma conta de agência para criar pacotes.", Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }

        return true;
    }

    private void inicializarViews() {
        inputTituloPacote = findViewById(R.id.inputTituloPacote);
        inputCidadePacote = findViewById(R.id.inputCidadePacote);
        inputIdiomaPacote = findViewById(R.id.inputIdiomaPacote);
        inputTipoProgramaPacote = findViewById(R.id.inputTipoProgramaPacote);
        inputDuracaoPacote = findViewById(R.id.inputDuracaoPacote);
        inputPrecoPacote = findViewById(R.id.inputPrecoPacote);
        inputDescricaoPacote = findViewById(R.id.inputDescricaoPacote);
        textoTituloCriarPacote = findViewById(R.id.textoTituloCriarPacote);
        spinnerDestinoPacote = findViewById(R.id.spinnerDestinoPacote);

        botaoSalvarPacote = findViewById(R.id.botaoSalvarPacote);
        botaoVoltarCriarPacote = findViewById(R.id.botaoVoltarCriarPacote);
    }

    private void carregarModoEdicao() {
        modoEdicao = getIntent().getBooleanExtra(EXTRA_MODO_EDICAO, false);
        pacoteIdEdicao = getIntent().getStringExtra(EXTRA_PACOTE_ID);

        if (!modoEdicao || pacoteIdEdicao == null || pacoteIdEdicao.trim().isEmpty()) {
            return;
        }

        pacoteEmEdicao = pacoteStorage.buscarPacotePorId(pacoteIdEdicao);

        if (pacoteEmEdicao == null) {
            Toast.makeText(this, "Pacote não encontrado para edição.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteEmEdicao, sessionManager)) {
            Toast.makeText(this, "Você não tem permissão para editar este pacote.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        botaoSalvarPacote.setText("Salvar alterações");
        textoTituloCriarPacote.setText("Editar pacote");
    }

    private boolean pacotePertenceAgenciaLogada(PacoteIntercambio pacote) {
        if (pacote == null) {
            return false;
        }

        String pacoteUsername = normalizar(pacote.getAgenciaUsername());
        String pacoteEmail = normalizar(pacote.getAgenciaEmail());
        String pacoteAgenciaNome = normalizar(pacote.getAgenciaNome());

        String usernameLogado = normalizar(sessionManager.getAgenciaUsername());
        String emailLogado = normalizar(sessionManager.getEmailUsuario());
        String nomeLogado = normalizar(sessionManager.getAgenciaNomeFantasia());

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

    private void configurarSpinnerDestinos() {
        DestinoStorage destinoStorage = new DestinoStorage(this);
        List<Destino> destinos = destinoStorage.carregarDestinos();

        if (destinos == null || destinos.isEmpty()) {
            destinos = DestinoRepository.getDestinos();
            destinoStorage.salvarDestinos(destinos);
        }

        destinosDisponiveis.clear();
        destinosDisponiveis.addAll(destinos);

        List<String> nomesDestinos = new ArrayList<>();

        for (Destino destino : destinosDisponiveis) {
            if (destino != null && destino.getNome() != null) {
                nomesDestinos.add(destino.getNome());
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                nomesDestinos
        );

        spinnerDestinoPacote.setAdapter(adapter);

        if (modoEdicao && pacoteEmEdicao != null) {
            preencherCamposEdicao();
        }
    }

    private void preencherCamposEdicao() {
        inputTituloPacote.setText(pacoteEmEdicao.getTitulo());
        inputCidadePacote.setText(pacoteEmEdicao.getCidade());
        inputIdiomaPacote.setText(pacoteEmEdicao.getIdioma());
        inputTipoProgramaPacote.setText(pacoteEmEdicao.getTipoPrograma());
        inputDuracaoPacote.setText(pacoteEmEdicao.getDuracao());
        inputPrecoPacote.setText(pacoteEmEdicao.getPrecoFormatado());
        inputDescricaoPacote.setText(pacoteEmEdicao.getDescricao());

        String destinoId = pacoteEmEdicao.getDestinoId();

        if (destinoId == null || destinoId.trim().isEmpty()) {
            return;
        }

        for (int i = 0; i < destinosDisponiveis.size(); i++) {
            Destino destino = destinosDisponiveis.get(i);

            if (destino != null
                    && destino.getId() != null
                    && destino.getId().equalsIgnoreCase(destinoId)) {
                spinnerDestinoPacote.setSelection(i);
                break;
            }
        }
    }

    private void configurarAcoes() {
        botaoVoltarCriarPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        botaoSalvarPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            salvarPacote();
        });
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(botaoVoltarCriarPacote);
        AnimationUtils.applyPressAnimation(botaoSalvarPacote);
    }

    private void salvarPacote() {
        if (salvandoPacote) {
            return;
        }

        Destino destinoSelecionado = obterDestinoSelecionado();

        if (destinoSelecionado == null) {
            Toast.makeText(this, "Selecione um destino válido.", Toast.LENGTH_SHORT).show();
            return;
        }

        String titulo = sanitizar(inputTituloPacote.getText().toString());
        String cidade = sanitizar(inputCidadePacote.getText().toString());
        String idioma = sanitizar(inputIdiomaPacote.getText().toString());
        String tipoPrograma = sanitizar(inputTipoProgramaPacote.getText().toString());
        String duracao = sanitizar(inputDuracaoPacote.getText().toString());
        String preco = sanitizar(inputPrecoPacote.getText().toString());
        String descricao = sanitizar(inputDescricaoPacote.getText().toString());

        if (titulo.length() < 3) {
            inputTituloPacote.setError("Digite um título válido");
            inputTituloPacote.requestFocus();
            return;
        }

        if (cidade.length() < 2) {
            inputCidadePacote.setError("Digite uma cidade válida");
            inputCidadePacote.requestFocus();
            return;
        }

        if (idioma.length() < 2) {
            inputIdiomaPacote.setError("Digite o idioma do pacote");
            inputIdiomaPacote.requestFocus();
            return;
        }

        if (tipoPrograma.length() < 3) {
            inputTipoProgramaPacote.setError("Digite o tipo do programa");
            inputTipoProgramaPacote.requestFocus();
            return;
        }

        if (duracao.length() < 2) {
            inputDuracaoPacote.setError("Digite a duração");
            inputDuracaoPacote.requestFocus();
            return;
        }

        if (preco.length() < 2) {
            inputPrecoPacote.setError("Digite o preço");
            inputPrecoPacote.requestFocus();
            return;
        }

        if (descricao.length() < 10) {
            inputDescricaoPacote.setError("Digite uma descrição com pelo menos 10 caracteres");
            inputDescricaoPacote.requestFocus();
            return;
        }

        if (conteudoSuspeito(titulo, cidade, idioma, tipoPrograma, duracao, preco, descricao)) {
            Toast.makeText(this, "Conteúdo inválido detectado.", Toast.LENGTH_SHORT).show();
            return;
        }

        salvandoPacote = true;
        setLoading(true);

        String nomeFantasia = sessionManager.getAgenciaNomeFantasia();
        String usernameAgencia = sessionManager.getAgenciaUsername();
        String emailAgencia = sessionManager.getEmailUsuario();

        if (nomeFantasia == null || nomeFantasia.trim().isEmpty()) {
            nomeFantasia = "Agência";
        }

        PacoteIntercambio pacoteParaSalvar;

        if (modoEdicao && pacoteEmEdicao != null) {
            pacoteEmEdicao.setTitulo(titulo);
            pacoteEmEdicao.setPais(destinoSelecionado.getPais());
            pacoteEmEdicao.setCidade(cidade);
            pacoteEmEdicao.setDestinoId(destinoSelecionado.getId());
            pacoteEmEdicao.setIdioma(idioma);
            pacoteEmEdicao.setTipoPrograma(tipoPrograma);
            pacoteEmEdicao.setDuracao(duracao);
            pacoteEmEdicao.setImagemNome(destinoSelecionado.getImagemNome());
            pacoteEmEdicao.setPrecoFormatado(formatarPreco(preco));
            pacoteEmEdicao.setDescricao(descricao);

            pacoteParaSalvar = pacoteEmEdicao;
        } else {
            pacoteParaSalvar = new PacoteIntercambio(
                    pacoteStorage.gerarNovoIdPacote(),
                    titulo,
                    destinoSelecionado.getPais(),
                    cidade,
                    destinoSelecionado.getId(),
                    idioma,
                    tipoPrograma,
                    duracao,
                    nomeFantasia,
                    usernameAgencia,
                    emailAgencia,
                    destinoSelecionado.getImagemNome(),
                    formatarPreco(preco),
                    descricao,
                    0f,
                    0,
                    true
            );
        }

        boolean sucesso = modoEdicao
                ? pacoteStorage.atualizarPacote(pacoteParaSalvar)
                : pacoteStorage.adicionarPacote(pacoteParaSalvar);

        setLoading(false);
        salvandoPacote = false;

        if (!sucesso) {
            Toast.makeText(
                    this,
                    modoEdicao ? "Não foi possível atualizar o pacote." : "Não foi possível criar o pacote.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Toast.makeText(
                this,
                modoEdicao ? "Pacote atualizado com sucesso!" : "Pacote criado com sucesso!",
                Toast.LENGTH_SHORT
        ).show();
        finish();
        TransitionHelper.slideBack(this);
    }

    private Destino obterDestinoSelecionado() {
        int posicao = spinnerDestinoPacote.getSelectedItemPosition();

        if (posicao < 0 || posicao >= destinosDisponiveis.size()) {
            return null;
        }

        return destinosDisponiveis.get(posicao);
    }

    private boolean conteudoSuspeito(String... valores) {
        for (String valor : valores) {
            if (InputSecurityUtils.containsSuspiciousPattern(valor)) {
                return true;
            }
        }

        return false;
    }

    private String sanitizar(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor != null ? valor : "").trim();
    }

    private String formatarPreco(String preco) {
        String valor = preco.trim();

        if (valor.toLowerCase().startsWith("r$")) {
            return valor;
        }

        return "R$ " + valor;
    }

    private void setLoading(boolean loading) {
        botaoSalvarPacote.setEnabled(!loading);
        if (loading) {
            botaoSalvarPacote.setText(modoEdicao ? "Salvando alterações..." : "Criando pacote...");
        } else {
            botaoSalvarPacote.setText(modoEdicao ? "Salvar alterações" : "Criar pacote");
        }

        inputTituloPacote.setEnabled(!loading);
        inputCidadePacote.setEnabled(!loading);
        inputIdiomaPacote.setEnabled(!loading);
        inputTipoProgramaPacote.setEnabled(!loading);
        inputDuracaoPacote.setEnabled(!loading);
        inputPrecoPacote.setEnabled(!loading);
        inputDescricaoPacote.setEnabled(!loading);
        spinnerDestinoPacote.setEnabled(!loading);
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