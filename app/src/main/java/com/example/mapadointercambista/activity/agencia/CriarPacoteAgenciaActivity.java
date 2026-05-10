package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.KeyboardUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class CriarPacoteAgenciaActivity extends AppCompatActivity {
    public static final String EXTRA_MODO_EDICAO = "modo_edicao";
    public static final String EXTRA_PACOTE_ID = "pacote_id";
    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;
    private EditText inputTituloPacote;
    private EditText inputPaisPacote;
    private EditText inputCidadePacote;
    private EditText inputIdiomaPacote;
    private EditText inputTipoProgramaPacote;
    private EditText inputDuracaoPacote;
    private EditText inputPrecoPacote;
    private EditText inputDescricaoPacote;

    private TextView textoTituloCriarPacote;
    private MaterialButton botaoSalvarPacote;
    private View botaoVoltarCriarPacote;
    private boolean modoEdicao = false;
    private String pacoteIdEdicao = "";
    private PacoteIntercambio pacoteEmEdicao;
    private ImageView imagemPreviewPacote;
    private View overlayPreviewPacote;
    private TextView textoImagemPacotePlaceholder;
    private MaterialButton botaoSelecionarImagemPacote;
    private MaterialButton botaoRemoverImagemPacote;

    private String imagemPacoteUri = "";
    private ActivityResultLauncher<Intent> launcherImagemPacote;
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
        configurarLauncherImagemPacote();
        inicializarViews();

        KeyboardUtils.aplicarAjusteTeclado(
                this,
                findViewById(R.id.main),
                findViewById(R.id.scrollCriarPacoteAgencia)
        );

        carregarModoEdicao();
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
        inputPaisPacote = findViewById(R.id.inputPaisPacote);
        imagemPreviewPacote = findViewById(R.id.imagemPreviewPacote);
        overlayPreviewPacote = findViewById(R.id.overlayPreviewPacote);
        textoImagemPacotePlaceholder = findViewById(R.id.textoImagemPacotePlaceholder);
        botaoSelecionarImagemPacote = findViewById(R.id.botaoSelecionarImagemPacote);
        botaoRemoverImagemPacote = findViewById(R.id.botaoRemoverImagemPacote);

        botaoSalvarPacote = findViewById(R.id.botaoSalvarPacote);
        botaoVoltarCriarPacote = findViewById(R.id.botaoVoltarCriarPacote);
    }

    private void configurarLauncherImagemPacote() {
        launcherImagemPacote = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                        return;
                    }

                    Uri uriSelecionada = result.getData().getData();

                    if (uriSelecionada == null) {
                        Toast.makeText(this, "Não foi possível selecionar a imagem.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        final int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        getContentResolver().takePersistableUriPermission(uriSelecionada, flags);
                    } catch (SecurityException ignored) {
                    }

                    imagemPacoteUri = uriSelecionada.toString();
                    atualizarPreviewImagemPacote();
                }
        );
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
        preencherCamposEdicao();
    }

    private void preencherCamposEdicao() {
        inputTituloPacote.setText(pacoteEmEdicao.getTitulo());
        inputPaisPacote.setText(pacoteEmEdicao.getPais());
        inputCidadePacote.setText(pacoteEmEdicao.getCidade());
        inputIdiomaPacote.setText(pacoteEmEdicao.getIdioma());
        inputTipoProgramaPacote.setText(pacoteEmEdicao.getTipoPrograma());
        inputDuracaoPacote.setText(pacoteEmEdicao.getDuracao());
        inputPrecoPacote.setText(pacoteEmEdicao.getPrecoFormatado());
        inputDescricaoPacote.setText(pacoteEmEdicao.getDescricao());

        imagemPacoteUri = pacoteEmEdicao.getImagemUri();
        atualizarPreviewImagemPacote();
    }

    private void configurarAcoes() {
        botaoVoltarCriarPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        botaoSelecionarImagemPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            selecionarImagemPacote();
        });

        botaoRemoverImagemPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            imagemPacoteUri = "";
            atualizarPreviewImagemPacote();
        });

        botaoSalvarPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            salvarPacote();
        });
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(botaoVoltarCriarPacote);
        AnimationUtils.applyPressAnimation(botaoSalvarPacote);
        AnimationUtils.applyPressAnimation(botaoSelecionarImagemPacote);
        AnimationUtils.applyPressAnimation(botaoRemoverImagemPacote);
    }

    private void selecionarImagemPacote() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        launcherImagemPacote.launch(intent);
    }

    private void atualizarPreviewImagemPacote() {
        boolean temImagem = imagemPacoteUri != null && !imagemPacoteUri.trim().isEmpty();

        textoImagemPacotePlaceholder.setVisibility(temImagem ? View.GONE : View.VISIBLE);
        botaoRemoverImagemPacote.setVisibility(temImagem ? View.VISIBLE : View.GONE);

        if (overlayPreviewPacote != null) {
            overlayPreviewPacote.setVisibility(temImagem ? View.VISIBLE : View.GONE);
            overlayPreviewPacote.setAlpha(temImagem ? 0.08f : 0f);
        }

        if (temImagem) {
            imagemPreviewPacote.setAlpha(1f);
            imagemPreviewPacote.setPadding(0, 0, 0, 0);
            imagemPreviewPacote.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imagemPreviewPacote.setColorFilter(null);
            imagemPreviewPacote.setImageTintList(null);

            Glide.with(this)
                    .load(Uri.parse(imagemPacoteUri))
                    .centerCrop()
                    .placeholder(R.drawable.ic_world)
                    .error(R.drawable.ic_world)
                    .into(imagemPreviewPacote);
        } else {
            Glide.with(this).clear(imagemPreviewPacote);

            imagemPreviewPacote.setAlpha(0.32f);
            imagemPreviewPacote.setPadding(dpToPx(46), dpToPx(46), dpToPx(46), dpToPx(46));
            imagemPreviewPacote.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            imagemPreviewPacote.setImageResource(R.drawable.ic_world);
            imagemPreviewPacote.setColorFilter(getColor(R.color.brand_blue));
        }
    }

    private void salvarPacote() {
        if (salvandoPacote) {
            return;
        }

        String titulo = sanitizar(inputTituloPacote.getText().toString());
        String pais = sanitizar(inputPaisPacote.getText().toString());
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

        if (pais.length() < 2) {
            inputPaisPacote.setError("Digite um país válido");
            inputPaisPacote.requestFocus();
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

        if (conteudoSuspeito(titulo, pais, cidade, idioma, tipoPrograma, duracao, preco, descricao)) {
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
            pacoteEmEdicao.setPais(pais);
            pacoteEmEdicao.setCidade(cidade);
            pacoteEmEdicao.setDestinoId("");
            pacoteEmEdicao.setIdioma(idioma);
            pacoteEmEdicao.setTipoPrograma(tipoPrograma);
            pacoteEmEdicao.setDuracao(duracao);
            pacoteEmEdicao.setImagemUri(imagemPacoteUri);
            pacoteEmEdicao.setPrecoFormatado(formatarPreco(preco));
            pacoteEmEdicao.setDescricao(descricao);

            pacoteParaSalvar = pacoteEmEdicao;
        } else {
            pacoteParaSalvar = new PacoteIntercambio(
                    pacoteStorage.gerarNovoIdPacote(),
                    titulo,
                    pais,
                    cidade,
                    "",
                    idioma,
                    tipoPrograma,
                    duracao,
                    nomeFantasia,
                    usernameAgencia,
                    emailAgencia,
                    "",
                    formatarPreco(preco),
                    descricao,
                    0f,
                    0,
                    true
            );

            pacoteParaSalvar.setImagemUri(imagemPacoteUri);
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
        inputPaisPacote.setEnabled(!loading);
        botaoSelecionarImagemPacote.setEnabled(!loading);
        botaoRemoverImagemPacote.setEnabled(!loading);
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