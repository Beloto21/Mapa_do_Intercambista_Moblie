package com.example.mapadointercambista.activity.agencia;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.KeyboardUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.PaisApiUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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
    private boolean aplicandoMascaraPreco = false;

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
        configurarMascaraPreco();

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

    private void configurarMascaraPreco() {
        inputPrecoPacote.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (aplicandoMascaraPreco) {
                    return;
                }

                String digitos = s != null ? s.toString().replaceAll("\\D", "") : "";
                if (digitos.isEmpty()) {
                    return;
                }

                BigDecimal centavos = new BigDecimal(digitos).divide(new BigDecimal("100"));
                String formatado = formatarMoedaReal(centavos);

                aplicandoMascaraPreco = true;
                inputPrecoPacote.setText(formatado);
                inputPrecoPacote.setSelection(inputPrecoPacote.getText().length());
                aplicandoMascaraPreco = false;
            }
        });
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

        if (!modoEdicao && (imagemPacoteUri == null || imagemPacoteUri.trim().isEmpty())) {
            Toast.makeText(this, "Escolha uma imagem para o pacote.", Toast.LENGTH_SHORT).show();
            return;
        }

        BigDecimal precoApi = extrairPrecoBigDecimal(preco);

        if (precoApi == null || precoApi.compareTo(BigDecimal.ZERO) <= 0) {
            inputPrecoPacote.setError("Digite um preco valido. Ex: 12500 ou R$ 12.500,00");
            inputPrecoPacote.requestFocus();
            return;
        }

        String idPais = PaisApiUtils.obterIdPais(pais);

        DuracaoPacote duracaoApi = extrairDuracaoPacote(duracao);

        if (duracaoApi == null) {
            inputDuracaoPacote.setError("Digite uma duração válida. Ex: 8 semanas, 6 meses ou 1 ano");
            inputDuracaoPacote.requestFocus();
            return;
        }

        if (idPais.isEmpty()) {
            inputPaisPacote.setError("País não reconhecido pela API. Ex: Canadá, Reino Unido, Irlanda, Japão");
            inputPaisPacote.requestFocus();
            return;
        }

        if (modoEdicao && pacoteEmEdicao != null) {
            salvarEdicaoLocalTemporaria(titulo, pais, cidade, idioma, tipoPrograma, duracao, preco, descricao);
            return;
        }

        criarPacoteNaApi(
                titulo,
                pais,
                cidade,
                idioma,
                tipoPrograma,
                duracao,
                preco,
                descricao,
                idPais,
                precoApi,
                duracaoApi
        );
    }

    private void criarPacoteNaApi(String titulo,
                                  String pais,
                                  String cidade,
                                  String idioma,
                                  String tipoPrograma,
                                  String duracao,
                                  String preco,
                                  String descricao,
                                  String idPais,
                                  BigDecimal precoApi,
                                  DuracaoPacote duracaoApi) {
        String usernameAgencia = sessionManager.getAgenciaUsername();

        if (usernameAgencia == null || usernameAgencia.trim().isEmpty()) {
            Toast.makeText(this, "Não foi possível identificar o username da agência.", Toast.LENGTH_LONG).show();
            return;
        }

        File arquivoTemporario;

        try {
            arquivoTemporario = criarArquivoTemporarioImagem(Uri.parse(imagemPacoteUri));
        } catch (IOException e) {
            Toast.makeText(this, "Não foi possível preparar a imagem do pacote.", Toast.LENGTH_LONG).show();
            return;
        }

        if (arquivoTemporario == null || !arquivoTemporario.exists()) {
            Toast.makeText(this, "Imagem inválida.", Toast.LENGTH_LONG).show();
            return;
        }

        salvandoPacote = true;
        setLoading(true);

        String mimeType = obterMimeType(Uri.parse(imagemPacoteUri));
        RequestBody requestImagem = RequestBody.create(MediaType.parse(mimeType), arquivoTemporario);

        MultipartBody.Part imagemPart = MultipartBody.Part.createFormData(
                "image",
                arquivoTemporario.getName(),
                requestImagem
        );

        ApiClient.getApiService(this).criarPacote(
                criarTexto(usernameAgencia.trim().toLowerCase(java.util.Locale.ROOT)),
                criarTexto(duracaoApi.tipoDuracao),
                criarTexto(tipoPrograma),
                criarTexto(idPais),
                criarTexto(String.valueOf(duracaoApi.quantidade)),
                criarTexto(precoApi.toPlainString()),
                criarTexto(cidade),
                criarTexto(titulo),
                criarTexto(descricao),
                imagemPart
        ).enqueue(new Callback<DestinoResponseDto>() {
            @Override
            public void onResponse(Call<DestinoResponseDto> call, Response<DestinoResponseDto> response) {
                setLoading(false);
                salvandoPacote = false;
                apagarArquivoTemporario(arquivoTemporario);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(
                            CriarPacoteAgenciaActivity.this,
                            "Não foi possível criar o pacote na API. Verifique os dados e tente novamente.",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                PacoteIntercambio pacoteCriado = PacoteApiMapper.mapear(response.body());

                if (pacoteCriado != null) {
                    pacoteCriado.setTitulo(titulo);
                    pacoteCriado.setPais(pais);
                    pacoteCriado.setCidade(cidade);
                    pacoteCriado.setIdioma(idioma);
                    pacoteCriado.setTipoPrograma(tipoPrograma);
                    pacoteCriado.setDuracao(duracao);
                    pacoteCriado.setPrecoFormatado(formatarPreco(preco));
                    pacoteCriado.setDescricao(descricao);
                    pacoteCriado.setAgenciaNome(sessionManager.getAgenciaNomeFantasia());
                    pacoteCriado.setAgenciaUsername(usernameAgencia);
                    pacoteCriado.setAgenciaEmail(sessionManager.getEmailUsuario());
                    pacoteCriado.setAtivo(true);

                    if (pacoteCriado.getImagemUri() == null || pacoteCriado.getImagemUri().trim().isEmpty()) {
                        pacoteCriado.setImagemUri(imagemPacoteUri);
                    }

                    pacoteStorage.adicionarPacote(pacoteCriado);
                }

                Toast.makeText(
                        CriarPacoteAgenciaActivity.this,
                        "Pacote criado com sucesso na API!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
                TransitionHelper.slideBack(CriarPacoteAgenciaActivity.this);
            }

            @Override
            public void onFailure(Call<DestinoResponseDto> call, Throwable t) {
                setLoading(false);
                salvandoPacote = false;
                apagarArquivoTemporario(arquivoTemporario);

                Toast.makeText(
                        CriarPacoteAgenciaActivity.this,
                        "Falha ao conectar com a API. Verifique sua internet e tente novamente.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private RequestBody criarTexto(String valor) {
        String seguro = valor != null ? valor : "";
        return RequestBody.create(MediaType.parse("text/plain"), seguro);
    }

    private File criarArquivoTemporarioImagem(Uri uri) throws IOException {
        String mimeType = obterMimeType(uri);
        String extensao = extensaoPorMime(mimeType);

        File arquivo = new File(
                getCacheDir(),
                "pacote_upload_" + System.currentTimeMillis() + extensao
        );

        try (InputStream inputStream = getContentResolver().openInputStream(uri);
             FileOutputStream outputStream = new FileOutputStream(arquivo)) {

            if (inputStream == null) {
                throw new IOException("InputStream nulo");
            }

            byte[] buffer = new byte[8192];
            int bytesLidos;

            while ((bytesLidos = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesLidos);
            }
        }

        long tamanhoMaximo = 5L * 1024L * 1024L;

        if (arquivo.length() > tamanhoMaximo) {
            apagarArquivoTemporario(arquivo);
            throw new IOException("Imagem muito grande");
        }

        return arquivo;
    }

    private String obterMimeType(Uri uri) {
        String mimeType = getContentResolver().getType(uri);

        if (mimeType == null || mimeType.trim().isEmpty()) {
            return "image/jpeg";
        }

        if (!mimeType.startsWith("image/")) {
            return "image/jpeg";
        }

        return mimeType;
    }

    private String extensaoPorMime(String mimeType) {
        if ("image/png".equalsIgnoreCase(mimeType)) {
            return ".png";
        }

        if ("image/webp".equalsIgnoreCase(mimeType)) {
            return ".webp";
        }

        return ".jpg";
    }

    private void apagarArquivoTemporario(File arquivo) {
        try {
            if (arquivo != null && arquivo.exists()) {
                arquivo.delete();
            }
        } catch (Exception ignored) {
        }
    }

    private DuracaoPacote extrairDuracaoPacote(String textoDuracao) {
        if (textoDuracao == null) {
            return null;
        }

        String texto = textoDuracao.trim().toLowerCase(java.util.Locale.ROOT);

        if (texto.isEmpty()) {
            return null;
        }

        String apenasNumero = texto.replaceAll("[^0-9]", "");

        if (apenasNumero.isEmpty()) {
            return null;
        }

        int quantidade;

        try {
            quantidade = Integer.parseInt(apenasNumero);
        } catch (NumberFormatException e) {
            return null;
        }

        if (quantidade <= 0 || quantidade > 120) {
            return null;
        }

        String tipo;

        if (texto.contains("ano")) {
            tipo = quantidade == 1 ? "ano" : "anos";
        } else if (texto.contains("mês") || texto.contains("mes")) {
            tipo = quantidade == 1 ? "mês" : "meses";
        } else if (texto.contains("dia")) {
            tipo = quantidade == 1 ? "dia" : "dias";
        } else {
            tipo = quantidade == 1 ? "semana" : "semanas";
        }

        return new DuracaoPacote(quantidade, tipo);
    }

    private static class DuracaoPacote {
        final int quantidade;
        final String tipoDuracao;

        DuracaoPacote(int quantidade, String tipoDuracao) {
            this.quantidade = quantidade;
            this.tipoDuracao = tipoDuracao;
        }
    }

    private void salvarEdicaoLocalTemporaria(String titulo,
                                             String pais,
                                             String cidade,
                                             String idioma,
                                             String tipoPrograma,
                                             String duracao,
                                             String preco,
                                             String descricao) {
        salvandoPacote = true;
        setLoading(true);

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

        boolean sucesso = pacoteStorage.atualizarPacote(pacoteEmEdicao);

        setLoading(false);
        salvandoPacote = false;

        if (!sucesso) {
            Toast.makeText(this, "Não foi possível atualizar o pacote.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(
                this,
                "Alterações salvas localmente. A API ainda não possui edição de pacote.",
                Toast.LENGTH_LONG
        ).show();

        finish();
        TransitionHelper.slideBack(this);
    }

    private String montarDescricaoApi(String descricao,
                                      String idioma,
                                      String tipoPrograma,
                                      String duracao) {
        StringBuilder builder = new StringBuilder();

        builder.append(descricao.trim());

        builder.append("\n\n");
        builder.append("Informações adicionais:");
        builder.append("\nIdioma: ").append(idioma);
        builder.append("\nTipo de programa: ").append(tipoPrograma);
        builder.append("\nDuração: ").append(duracao);

        return builder.toString();
    }

    private BigDecimal extrairPrecoBigDecimal(String precoTexto) {
        if (precoTexto == null) {
            return null;
        }

        String valor = precoTexto
                .replace("R$", "")
                .replace("r$", "")
                .replaceAll("[^0-9,\\.]", "")
                .trim();

        if (valor.isEmpty()) {
            return null;
        }

        try {
            if (valor.contains(",") && valor.contains(".")) {
                valor = valor.replace(".", "").replace(",", ".");
            } else if (valor.contains(",")) {
                valor = valor.replace(",", ".");
            }

            BigDecimal preco = new BigDecimal(valor);

            if (preco.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }

            return preco;
        } catch (Exception e) {
            return null;
        }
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
        BigDecimal valor = extrairPrecoBigDecimal(preco);

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            return "Preco sob consulta";
        }

        return formatarMoedaReal(valor);
    }

    private String formatarMoedaReal(BigDecimal valor) {
        NumberFormat formatador = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return formatador.format(valor);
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
