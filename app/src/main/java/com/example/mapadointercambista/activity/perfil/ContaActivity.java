package com.example.mapadointercambista.activity.perfil;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mapadointercambista.BuildConfig;
import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.HomeAgenciaActivity;
import com.example.mapadointercambista.activity.agencia.GerenciarPacotesAgenciaActivity;
import com.example.mapadointercambista.adapter.destino.DestinoAdapter;
import com.example.mapadointercambista.adapter.pacote.PacoteAdapter;
import com.example.mapadointercambista.dto.request.AgenciaUpdateRequestDto;
import com.example.mapadointercambista.dto.request.IntercambistaUpdtRequestDto;
import com.example.mapadointercambista.dto.response.AgenciaResponseDto;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.dto.response.IntercambistaResponseDto;
import com.example.mapadointercambista.model.pacote.AvaliacaoPacote;
import com.example.mapadointercambista.model.destino.AvaliacaoDestino;
import com.example.mapadointercambista.model.destino.Destino;
import com.example.mapadointercambista.model.destino.DestinoStorage;
import com.example.mapadointercambista.model.destino.FavoritosStorage;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.pacote.PacoteFavoritosStorage;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.network.ApiService;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.AvatarImageUtils;
import com.example.mapadointercambista.util.AvatarUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContaActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private FavoritosStorage favoritosStorage;
    private PacoteFavoritosStorage pacoteFavoritosStorage;
    private DestinoStorage destinoStorage;
    private ForumStorage forumStorage;
    private PacoteStorage pacoteStorage;
    private TextView textoLabelResumo1Conta;
    private TextView textoLabelResumo2Conta;
    private TextView textoLabelResumo3Conta;
    private TextView textoAtalhoPrincipalConta;
    private TextView textoDescricaoAtalhoPrincipalConta;
    private TextView textoAtalhoEditarConta;
    private TextView textoDescricaoAtalhoEditarConta;
    private TextView textoAbrirConfiguracoesConta;
    private TextView textoDescricaoConfiguracoesConta;
    private ShapeableImageView imagemPerfilConta;
    private TextView textoNomeUsuarioConta;
    private TextView textoEmailUsuarioConta;
    private TextView textoAlterarFoto;
    private TextView textoResumoFavoritosConta;
    private TextView textoVazioFavoritosConta;
    private TextView textoVazioPacotesFavoritosConta;
    private TextView textoTituloSecaoConfiguracoes;
    private TextView textoSubtituloHeroConta;
    private TextView textoTituloConta;
    private TextView textoDescricaoConta;

    private TextView textoUsernameConta;
    private TextView textoIdadeConta;
    private boolean sincronizandoPerfil = false;
    private boolean atualizandoUsername = false;
    private boolean atualizandoAgencia = false;
    private RecyclerView listaFavoritosConta;
    private RecyclerView listaPacotesFavoritosConta;

    private MaterialButton botaoSairConta;
    private MaterialButton botaoEntrarConta;
    private MaterialButton botaoCriarConta;

    private View secaoAcoesVisitante;
    private View secaoAcoesLogado;
    private View cardVisitanteConta;
    private View cardFavoritosConta;
    private View blocoConfiguracoesConta;
    private View cardInformacoesPerfilConta;

    private LinearLayout atalhoFavoritos;
    private LinearLayout atalhoConversas;
    private LinearLayout atalhoEditarPerfil;
    private LinearLayout itemAbrirConfiguracoes;

    private DestinoAdapter favoritosAdapter;
    private final List<Destino> favoritosExibidos = new ArrayList<>();
    private PacoteAdapter pacotesFavoritosAdapter;
    private final List<PacoteIntercambio> pacotesFavoritosExibidos = new ArrayList<>();

    private TextView textoNumeroFavoritosConta;
    private TextView textoNumeroPostsConta;
    private TextView textoNumeroAvaliacoesConta;

    private ActivityResultLauncher<Intent> launcherGaleria;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_conta);

        sessionManager = new SessionManager(this);
        favoritosStorage = new FavoritosStorage(this);
        pacoteFavoritosStorage = new PacoteFavoritosStorage(this);
        destinoStorage = new DestinoStorage(this);
        forumStorage = new ForumStorage(this);
        pacoteStorage = new PacoteStorage(this);

        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
        configurarLauncherGaleria();
        inicializarViews();
        configurarListaFavoritos();
        configurarAcoes();
        aplicarMicrointeracoesConta();
        atualizarInterface();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_perfil);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
        atualizarInterface();
        tentarSincronizarPerfilApi();
        tentarSincronizarAgenciaApi();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            aplicarModoImersivo();
        }
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    private void tentarSincronizarAgenciaApi() {
        if (!sessionManager.estaLogado()
                || !sessionManager.isModoApi()
                || !sessionManager.isContaAgencia()) {
            return;
        }

        String username = sessionManager.getAgenciaUsername();

        if (isBlank(username)) {
            return;
        }

        if (sincronizandoPerfil) {
            return;
        }

        sincronizandoPerfil = true;

        ApiClient.getApiService(this).getAgencia(username.trim().toLowerCase(java.util.Locale.ROOT))
                .enqueue(new Callback<AgenciaResponseDto>() {
                    @Override
                    public void onResponse(Call<AgenciaResponseDto> call,
                                           Response<AgenciaResponseDto> response) {
                        sincronizandoPerfil = false;

                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        AgenciaResponseDto agencia = response.body();

                        sessionManager.salvarPerfilAgenciaApi(
                                !isBlank(agencia.getEmail()) ? agencia.getEmail() : sessionManager.getEmailUsuario(),
                                !isBlank(agencia.getUsername()) ? agencia.getUsername() : sessionManager.getAgenciaUsername(),
                                !isBlank(agencia.getNomeFantasia()) ? agencia.getNomeFantasia() : sessionManager.getAgenciaNomeFantasia(),
                                !isBlank(agencia.getRazaoSocial()) ? agencia.getRazaoSocial() : sessionManager.getAgenciaRazaoSocial(),
                                !isBlank(agencia.getCnpj()) ? agencia.getCnpj() : sessionManager.getAgenciaCnpj()
                        );

                        if (!isBlank(agencia.getUrlFotoPerfil())) {
                            sessionManager.salvarFotoAgencia(
                                    normalizarUrlArquivoApi(agencia.getUrlFotoPerfil())
                            );
                        }

                        if (!isFinishing() && !isDestroyed()) {
                            preencherDadosAgencia();
                            atualizarResumoDaAgencia();
                        }
                    }

                    @Override
                    public void onFailure(Call<AgenciaResponseDto> call, Throwable t) {
                        sincronizandoPerfil = false;
                    }
                });
    }

    private void configurarLauncherGaleria() {
        launcherGaleria = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                        return;
                    }

                    Uri uriSelecionada = result.getData().getData();

                    if (uriSelecionada == null) {
                        Toast.makeText(this, "Não foi possível obter a imagem.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        salvarPermissaoUri(uriSelecionada);

                        if (sessionManager.isContaAgencia()) {
                            if (sessionManager.isModoApi()) {
                                enviarFotoAgenciaApi(uriSelecionada);
                                return;
                            }

                            sessionManager.salvarFotoAgencia(uriSelecionada.toString());
                            preencherDadosAgencia();
                            Toast.makeText(this, "Foto da agência atualizada localmente.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (sessionManager.isModoApi()) {
                            enviarFotoPerfilApi(uriSelecionada);
                            return;
                        }

                        sessionManager.salvarFotoUsuario(uriSelecionada.toString());
                        sincronizarAutorUsuarioNoForum();
                        preencherDadosUsuario();
                        Toast.makeText(this, "Foto atualizada localmente.", Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        Toast.makeText(this, "Erro ao processar a foto.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void enviarFotoAgenciaApi(Uri uriSelecionada) {
        String username = sessionManager.getAgenciaUsername();

        if (isBlank(username)) {
            Toast.makeText(this, "Não foi possível identificar o username da agência.", Toast.LENGTH_LONG).show();
            return;
        }

        File arquivoTemporario;

        try {
            arquivoTemporario = criarArquivoTemporarioImagem(uriSelecionada);
        } catch (IOException e) {
            Toast.makeText(this, "Não foi possível preparar a imagem para envio.", Toast.LENGTH_LONG).show();
            return;
        }

        if (arquivoTemporario == null || !arquivoTemporario.exists()) {
            Toast.makeText(this, "Imagem inválida.", Toast.LENGTH_LONG).show();
            return;
        }

        String mimeType = obterMimeType(uriSelecionada);
        RequestBody requestBody = RequestBody.create(MediaType.parse(mimeType), arquivoTemporario);

        MultipartBody.Part imagemPart = MultipartBody.Part.createFormData(
                "image",
                arquivoTemporario.getName(),
                requestBody
        );

        textoAlterarFoto.setEnabled(false);
        imagemPerfilConta.setEnabled(false);

        Toast.makeText(this, "Enviando foto da agência...", Toast.LENGTH_SHORT).show();

        ApiClient.getApiService(this).uploadFotoAgencia(username.trim().toLowerCase(java.util.Locale.ROOT), imagemPart)
                .enqueue(new Callback<AgenciaResponseDto>() {
                    @Override
                    public void onResponse(Call<AgenciaResponseDto> call,
                                           Response<AgenciaResponseDto> response) {
                        textoAlterarFoto.setEnabled(true);
                        imagemPerfilConta.setEnabled(true);
                        apagarArquivoTemporario(arquivoTemporario);

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    ContaActivity.this,
                                    "Não foi possível salvar a foto da agência na API.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        AgenciaResponseDto agencia = response.body();

                        String urlFoto = agencia.getUrlFotoPerfil();

                        if (isBlank(urlFoto)) {
                            Toast.makeText(
                                    ContaActivity.this,
                                    "A API não retornou a URL da foto da agência.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        String fotoNormalizada = normalizarUrlArquivoApi(urlFoto);
                        sessionManager.salvarFotoAgencia(fotoNormalizada);

                        sessionManager.salvarPerfilAgenciaApi(
                                !isBlank(agencia.getEmail()) ? agencia.getEmail() : sessionManager.getEmailUsuario(),
                                !isBlank(agencia.getUsername()) ? agencia.getUsername() : sessionManager.getAgenciaUsername(),
                                !isBlank(agencia.getNomeFantasia()) ? agencia.getNomeFantasia() : sessionManager.getAgenciaNomeFantasia(),
                                !isBlank(agencia.getRazaoSocial()) ? agencia.getRazaoSocial() : sessionManager.getAgenciaRazaoSocial(),
                                !isBlank(agencia.getCnpj()) ? agencia.getCnpj() : sessionManager.getAgenciaCnpj()
                        );

                        preencherDadosAgencia();
                        atualizarResumoDaAgencia();

                        Toast.makeText(
                                ContaActivity.this,
                                "Foto da agência atualizada com sucesso!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onFailure(Call<AgenciaResponseDto> call, Throwable t) {
                        textoAlterarFoto.setEnabled(true);
                        imagemPerfilConta.setEnabled(true);
                        apagarArquivoTemporario(arquivoTemporario);

                        Toast.makeText(
                                ContaActivity.this,
                                "Falha ao enviar foto da agência. Verifique sua conexão.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void enviarFotoPerfilApi(Uri uriSelecionada) {
        String username = sessionManager.getUsernameUsuario();

        if (isBlank(username)) {
            Toast.makeText(this, "Não foi possível identificar seu username.", Toast.LENGTH_LONG).show();
            return;
        }

        File arquivoTemporario;

        try {
            arquivoTemporario = criarArquivoTemporarioImagem(uriSelecionada);
        } catch (IOException e) {
            Toast.makeText(this, "Não foi possível preparar a imagem para envio.", Toast.LENGTH_LONG).show();
            return;
        }

        if (arquivoTemporario == null || !arquivoTemporario.exists()) {
            Toast.makeText(this, "Imagem inválida.", Toast.LENGTH_LONG).show();
            return;
        }

        String mimeType = obterMimeType(uriSelecionada);
        RequestBody requestBody = RequestBody.create(MediaType.parse(mimeType), arquivoTemporario);

        MultipartBody.Part imagemPart = MultipartBody.Part.createFormData(
                "image",
                arquivoTemporario.getName(),
                requestBody
        );

        textoAlterarFoto.setEnabled(false);
        imagemPerfilConta.setEnabled(false);
        Toast.makeText(this, "Enviando foto...", Toast.LENGTH_SHORT).show();

        ApiClient.getApiService(this).uploadFotoPerfil(username, imagemPart)
                .enqueue(new Callback<IntercambistaResponseDto>() {
                    @Override
                    public void onResponse(Call<IntercambistaResponseDto> call,
                                           Response<IntercambistaResponseDto> response) {
                        textoAlterarFoto.setEnabled(true);
                        imagemPerfilConta.setEnabled(true);
                        apagarArquivoTemporario(arquivoTemporario);

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    ContaActivity.this,
                                    "Não foi possível salvar a foto na API.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        String urlFoto = response.body().getUrlFotoPerfil();

                        if (isBlank(urlFoto)) {
                            Toast.makeText(
                                    ContaActivity.this,
                                    "A API não retornou a URL da foto.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        sessionManager.salvarFotoUsuario(normalizarUrlArquivoApi(urlFoto));
                        sincronizarAutorUsuarioNoForum();
                        preencherDadosUsuario();

                        Toast.makeText(
                                ContaActivity.this,
                                "Foto atualizada com sucesso!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onFailure(Call<IntercambistaResponseDto> call, Throwable t) {
                        textoAlterarFoto.setEnabled(true);
                        imagemPerfilConta.setEnabled(true);
                        apagarArquivoTemporario(arquivoTemporario);

                        Toast.makeText(
                                ContaActivity.this,
                                "Falha ao enviar foto. Verifique sua conexão.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private File criarArquivoTemporarioImagem(Uri uri) throws IOException {
        String mimeType = obterMimeType(uri);
        String extensao = extensaoPorMime(mimeType);

        File arquivo = new File(
                getCacheDir(),
                "perfil_upload_" + System.currentTimeMillis() + extensao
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

    private String normalizarUrlArquivoApi(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "";
        }

        String urlSegura = url.trim();

        if (urlSegura.startsWith("https://")) {
            return urlSegura;
        }

        if (urlSegura.startsWith("http://")) {
            return "";
        }

        String baseUrl = BuildConfig.API_BASE_URL;

        if (baseUrl.endsWith("/") && urlSegura.startsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1) + urlSegura;
        }

        if (!baseUrl.endsWith("/") && !urlSegura.startsWith("/")) {
            return baseUrl + "/" + urlSegura;
        }

        return baseUrl + urlSegura;
    }

    private void apagarArquivoTemporario(File arquivo) {
        try {
            if (arquivo != null && arquivo.exists()) {
                arquivo.delete();
            }
        } catch (Exception ignored) {
        }
    }

    private void inicializarViews() {
        imagemPerfilConta = findViewById(R.id.imagemPerfilConta);
        textoNomeUsuarioConta = findViewById(R.id.textoNomeUsuarioConta);
        textoEmailUsuarioConta = findViewById(R.id.textoEmailUsuarioConta);
        textoAlterarFoto = findViewById(R.id.textoAlterarFoto);
        textoResumoFavoritosConta = findViewById(R.id.textoResumoFavoritosConta);
        textoVazioFavoritosConta = findViewById(R.id.textoVazioFavoritosConta);
        textoVazioPacotesFavoritosConta = findViewById(R.id.textoVazioPacotesFavoritosConta);
        textoTituloSecaoConfiguracoes = findViewById(R.id.textoTituloSecaoConfiguracoes);
        textoSubtituloHeroConta = findViewById(R.id.textoSubtituloHeroConta);
        textoTituloConta = findViewById(R.id.textoTituloConta);
        textoDescricaoConta = findViewById(R.id.textoDescricaoConta);

        textoLabelResumo1Conta = findViewById(R.id.textoLabelResumo1Conta);
        textoLabelResumo2Conta = findViewById(R.id.textoLabelResumo2Conta);
        textoLabelResumo3Conta = findViewById(R.id.textoLabelResumo3Conta);
        textoAtalhoPrincipalConta = findViewById(R.id.textoAtalhoPrincipalConta);
        textoDescricaoAtalhoPrincipalConta = findViewById(R.id.textoDescricaoAtalhoPrincipalConta);
        textoAtalhoEditarConta = findViewById(R.id.textoAtalhoEditarConta);
        textoDescricaoAtalhoEditarConta = findViewById(R.id.textoDescricaoAtalhoEditarConta);
        textoAbrirConfiguracoesConta = findViewById(R.id.textoAbrirConfiguracoesConta);
        textoDescricaoConfiguracoesConta = findViewById(R.id.textoDescricaoConfiguracoesConta);

        textoUsernameConta = findViewById(R.id.textoUsernameConta);
        textoIdadeConta = findViewById(R.id.textoIdadeConta);

        listaFavoritosConta = findViewById(R.id.listaFavoritosConta);
        listaPacotesFavoritosConta = findViewById(R.id.listaPacotesFavoritosConta);

        botaoSairConta = findViewById(R.id.botaoSairConta);
        botaoEntrarConta = findViewById(R.id.botaoEntrarConta);
        botaoCriarConta = findViewById(R.id.botaoCriarConta);

        secaoAcoesVisitante = findViewById(R.id.secaoAcoesVisitante);
        secaoAcoesLogado = findViewById(R.id.secaoAcoesLogado);
        cardVisitanteConta = findViewById(R.id.cardVisitanteConta);
        cardFavoritosConta = findViewById(R.id.cardFavoritosConta);
        blocoConfiguracoesConta = findViewById(R.id.blocoConfiguracoesConta);
        cardInformacoesPerfilConta = findViewById(R.id.cardInformacoesPerfilConta);

        atalhoFavoritos = findViewById(R.id.atalhoFavoritos);
        atalhoConversas = findViewById(R.id.atalhoConversas);
        atalhoEditarPerfil = findViewById(R.id.atalhoEditarPerfil);
        itemAbrirConfiguracoes = findViewById(R.id.itemAbrirConfiguracoes);

        textoNumeroFavoritosConta = findViewById(R.id.textoNumeroFavoritosConta);
        textoNumeroPostsConta = findViewById(R.id.textoNumeroPostsConta);
        textoNumeroAvaliacoesConta = findViewById(R.id.textoNumeroAvaliacoesConta);
    }

    private void configurarListaFavoritos() {
        listaFavoritosConta.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        listaFavoritosConta.setHasFixedSize(true);
        listaFavoritosConta.setItemViewCacheSize(6);
        listaFavoritosConta.setItemAnimator(null);

        favoritosAdapter = new DestinoAdapter(this, favoritosExibidos);
        listaFavoritosConta.setAdapter(favoritosAdapter);

        listaPacotesFavoritosConta.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        listaPacotesFavoritosConta.setHasFixedSize(true);
        listaPacotesFavoritosConta.setItemViewCacheSize(6);
        listaPacotesFavoritosConta.setItemAnimator(null);

        pacotesFavoritosAdapter = new PacoteAdapter(this, pacotesFavoritosExibidos);
        listaPacotesFavoritosConta.setAdapter(pacotesFavoritosAdapter);
    }

    private void configurarAcoes() {
        imagemPerfilConta.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para alterar a foto.", Toast.LENGTH_SHORT).show();
                return;
            }

            AnimationUtils.playBounce(v);
            selecionarFoto();
        });

        textoAlterarFoto.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para alterar a foto.", Toast.LENGTH_SHORT).show();
                return;
            }

            AnimationUtils.playBounce(v);
            selecionarFoto();
        });

        botaoEntrarConta.setOnClickListener(v -> abrirEscolhaAcesso());
        botaoCriarConta.setOnClickListener(v -> abrirEscolhaAcesso());

        botaoSairConta.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Nenhuma conta está logada no momento.", Toast.LENGTH_SHORT).show();
                atualizarInterface();
                return;
            }

            confirmarSaidaDaConta();
        });

        atalhoFavoritos.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para ver seus favoritos.", Toast.LENGTH_SHORT).show();
                return;
            }

            AnimationUtils.playBounce(v);

            if (sessionManager.isContaAgencia()) {
                startActivity(new Intent(this, GerenciarPacotesAgenciaActivity.class));
                TransitionHelper.slideForward(this);
                return;
            }

            if (favoritosExibidos.isEmpty() && pacotesFavoritosExibidos.isEmpty()) {
                Toast.makeText(this, "Você ainda não favoritou nenhum destino.", Toast.LENGTH_SHORT).show();
            } else {
                listaFavoritosConta.smoothScrollToPosition(0);
                Toast.makeText(this, "Seus favoritos estão logo abaixo.", Toast.LENGTH_SHORT).show();
            }
        });

        atalhoConversas.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            if (sessionManager.estaLogado() && sessionManager.isContaAgencia()) {
                startActivity(new Intent(this, HomeAgenciaActivity.class));
                TransitionHelper.slideForward(this);
                return;
            }

            Toast.makeText(this, "Suas conversas ficarão disponíveis em breve.", Toast.LENGTH_SHORT).show();
        });

        atalhoEditarPerfil.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para editar seu perfil.", Toast.LENGTH_SHORT).show();
                return;
            }

            AnimationUtils.playBounce(v);

            if (sessionManager.isContaAgencia()) {
                abrirDialogEditarPerfilAgencia();
            } else {
                abrirDialogCompletarPerfil();
            }
        });

        itemAbrirConfiguracoes.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, ConfiguracoesActivity.class));
            TransitionHelper.slideForward(this);
        });
    }

    private void aplicarMicrointeracoesConta() {
        AnimationUtils.applyPressAnimation(imagemPerfilConta);
        AnimationUtils.applyPressAnimation(textoAlterarFoto);

        AnimationUtils.applyPressAnimation(botaoEntrarConta);
        AnimationUtils.applyPressAnimation(botaoCriarConta);
        AnimationUtils.applyPressAnimation(botaoSairConta);

        AnimationUtils.applyPressAnimation(atalhoFavoritos);
        AnimationUtils.applyPressAnimation(atalhoConversas);
        AnimationUtils.applyPressAnimation(atalhoEditarPerfil);
        AnimationUtils.applyPressAnimation(itemAbrirConfiguracoes);
    }

    private void atualizarInterface() {
        if (sessionManager.sessaoApiExpirada()) {
            sessionManager.logout();
        }

        if (sessionManager.estaLogado()) {
            if (sessionManager.isContaAgencia()) {
                aplicarEstadoLogadoAgencia();
            } else {
                aplicarEstadoLogadoUsuario();
            }
        } else {
            aplicarEstadoVisitante();
        }
    }

    private void aplicarEstadoLogadoAgencia() {
        secaoAcoesVisitante.setVisibility(View.GONE);
        secaoAcoesLogado.setVisibility(View.VISIBLE);
        cardVisitanteConta.setVisibility(View.GONE);
        cardFavoritosConta.setVisibility(View.GONE);
        blocoConfiguracoesConta.setVisibility(View.VISIBLE);
        cardInformacoesPerfilConta.setVisibility(View.GONE);

        textoTituloConta.setText("Perfil da agência");
        textoDescricaoConta.setText("Gerencie os dados comerciais, pacotes e preferências da agência");
        textoTituloSecaoConfiguracoes.setText("Configurações da agência");
        textoSubtituloHeroConta.setText("Conta comercial no Mapa do Intercambista");
        textoAlterarFoto.setText("Alterar foto da agência");
        setTextSeguro(textoLabelResumo1Conta, "Pacotes");
        setTextSeguro(textoLabelResumo2Conta, "Visualizações");
        setTextSeguro(textoLabelResumo3Conta, "Avaliações");

        setTextSeguro(textoAtalhoPrincipalConta, "Painel da agência");
        setTextSeguro(textoDescricaoAtalhoPrincipalConta, "Acompanhe seus pacotes e métricas");

        setTextSeguro(textoAtalhoEditarConta, "Editar agência");
        setTextSeguro(textoDescricaoAtalhoEditarConta, "Atualize nome fantasia, razão social e username");

        setTextSeguro(textoAbrirConfiguracoesConta, "Configurações da agência");
        setTextSeguro(textoDescricaoConfiguracoesConta, "Preferências, segurança e suporte");
        botaoSairConta.setVisibility(View.VISIBLE);

        preencherDadosAgencia();
        atualizarResumoDaAgencia();
    }

    private void aplicarEstadoLogadoUsuario() {
        secaoAcoesVisitante.setVisibility(View.GONE);
        secaoAcoesLogado.setVisibility(View.VISIBLE);
        cardVisitanteConta.setVisibility(View.GONE);
        cardFavoritosConta.setVisibility(View.VISIBLE);
        blocoConfiguracoesConta.setVisibility(View.VISIBLE);
        cardInformacoesPerfilConta.setVisibility(View.GONE);

        textoTituloConta.setText("Perfil do usuário");
        textoDescricaoConta.setText("Gerencie seu perfil, favoritos e preferências");
        textoTituloSecaoConfiguracoes.setText("Configurações");
        textoSubtituloHeroConta.setText(obterSubtituloHeroLogado());
        textoAlterarFoto.setText("Alterar foto de perfil");
        setTextSeguro(textoLabelResumo1Conta, "Favoritos");
        setTextSeguro(textoLabelResumo2Conta, "Posts");
        setTextSeguro(textoLabelResumo3Conta, "Avaliações");

        setTextSeguro(textoAtalhoPrincipalConta, "Suas conversas");
        setTextSeguro(textoDescricaoAtalhoPrincipalConta, "Mensagens e interações em breve");

        setTextSeguro(textoAtalhoEditarConta, "Editar perfil");
        setTextSeguro(textoDescricaoAtalhoEditarConta, "Atualize seus dados principais");

        setTextSeguro(textoAbrirConfiguracoesConta, "Abrir configurações");
        setTextSeguro(textoDescricaoConfiguracoesConta, "Preferências, segurança e suporte");
        botaoSairConta.setVisibility(View.VISIBLE);

        preencherDadosUsuario();
        carregarFavoritos();
        atualizarResumoDoUsuario();
    }

    private void aplicarEstadoVisitante() {
        secaoAcoesVisitante.setVisibility(View.VISIBLE);
        secaoAcoesLogado.setVisibility(View.GONE);
        cardVisitanteConta.setVisibility(View.VISIBLE);
        cardFavoritosConta.setVisibility(View.GONE);
        blocoConfiguracoesConta.setVisibility(View.VISIBLE);
        cardInformacoesPerfilConta.setVisibility(View.GONE);

        textoTituloConta.setText("Perfil do usuário");
        textoDescricaoConta.setText("Gerencie seu perfil, favoritos e preferências");
        textoTituloSecaoConfiguracoes.setText("Configurações");
        textoNomeUsuarioConta.setText("Visitante");
        textoEmailUsuarioConta.setText("Entre para salvar favoritos, participar do fórum e personalizar seu perfil");
        textoAlterarFoto.setText("Faça login para personalizar seu perfil");
        textoSubtituloHeroConta.setText("Seu espaço no Mapa do Intercambista");
        botaoSairConta.setVisibility(View.GONE);

        textoUsernameConta.setText("@visitante");
        textoIdadeConta.setText("Sem conta ativa");
        setTextSeguro(textoLabelResumo1Conta, "Favoritos");
        setTextSeguro(textoLabelResumo2Conta, "Posts");
        setTextSeguro(textoLabelResumo3Conta, "Avaliações");

        setTextSeguro(textoAbrirConfiguracoesConta, "Abrir configurações");
        setTextSeguro(textoDescricaoConfiguracoesConta, "Preferências, segurança e suporte");

        AvatarImageUtils.carregarAvatarOuInicial(
                this,
                imagemPerfilConta,
                "",
                "Visitante",
                120
        );

        textoNumeroFavoritosConta.setText("0");
        textoNumeroPostsConta.setText("0");
        textoNumeroAvaliacoesConta.setText("0");

        favoritosExibidos.clear();
        pacotesFavoritosExibidos.clear();

        if (favoritosAdapter != null) {
            favoritosAdapter.notifyDataSetChanged();
        }

        if (pacotesFavoritosAdapter != null) {
            pacotesFavoritosAdapter.notifyDataSetChanged();
        }
    }

    private void preencherDadosAgencia() {
        String nomeFantasia = sessionManager.getAgenciaNomeFantasia();
        String razaoSocial = sessionManager.getAgenciaRazaoSocial();
        String email = sessionManager.getEmailUsuario();
        String username = sessionManager.getAgenciaUsername();
        String cnpj = sessionManager.getAgenciaCnpj();
        String fotoUri = sessionManager.getFotoAgencia();

        String nomeExibicao = !isBlank(nomeFantasia) ? nomeFantasia : "Agência";

        textoNomeUsuarioConta.setText(nomeExibicao);

        if (!isBlank(email)) {
            textoEmailUsuarioConta.setText(email);
        } else if (!isBlank(razaoSocial)) {
            textoEmailUsuarioConta.setText(razaoSocial);
        } else {
            textoEmailUsuarioConta.setText("Conta comercial ativa");
        }

        textoUsernameConta.setText(!isBlank(username) ? "@" + username.trim().toLowerCase(java.util.Locale.ROOT) : "@agencia");
        textoIdadeConta.setText(!isBlank(cnpj) ? "CNPJ: " + cnpj : "CNPJ não informado");

        Glide.with(this).clear(imagemPerfilConta);
        imagemPerfilConta.setImageDrawable(null);
        imagemPerfilConta.setImageTintList(null);

        if (!isBlank(fotoUri)) {
            Glide.with(this)
                    .load(Uri.parse(fotoUri))
                    .placeholder(R.drawable.ic_user)
                    .error(R.drawable.ic_user)
                    .override(240, 240)
                    .thumbnail(0.25f)
                    .circleCrop()
                    .dontAnimate()
                    .into(imagemPerfilConta);
        } else {
            Bitmap avatar = AvatarUtils.criarAvatarComInicial(this, nomeExibicao, 120);
            imagemPerfilConta.setImageBitmap(avatar);
        }
    }

    private void preencherDadosUsuario() {
        String nomeCompleto = sessionManager.getNomeUsuario();
        String email = sessionManager.getEmailUsuario();
        String fotoUri = sessionManager.getFotoUsuario();
        String username = sessionManager.getUsernameUsuario();
        int idade = sessionManager.getIdadeUsuario();

        textoNomeUsuarioConta.setText(!isBlank(nomeCompleto) ? nomeCompleto : "Usuário");
        textoEmailUsuarioConta.setText(!isBlank(email) ? email : "Conta ativa no aplicativo");
        textoAlterarFoto.setText("Alterar foto de perfil");
        textoUsernameConta.setText(formatarUsernameExibicao(username));
        textoIdadeConta.setText(formatarIdadeExibicao(idade));

        Glide.with(this).clear(imagemPerfilConta);
        imagemPerfilConta.setImageDrawable(null);
        imagemPerfilConta.setImageTintList(null);

        if (!isBlank(fotoUri)) {
            Glide.with(this)
                    .load(Uri.parse(fotoUri))
                    .placeholder(R.drawable.ic_user)
                    .error(R.drawable.ic_user)
                    .override(240, 240)
                    .thumbnail(0.25f)
                    .circleCrop()
                    .dontAnimate()
                    .into(imagemPerfilConta);
        } else {
            Bitmap avatar = AvatarUtils.criarAvatarComInicial(this, nomeCompleto, 120);
            imagemPerfilConta.setImageBitmap(avatar);
        }
    }

    private void atualizarResumoDaAgencia() {
        List<PacoteIntercambio> pacotes = pacoteStorage.carregarPacotes();

        int totalPacotes = 0;
        int visualizacoes = 0;
        int avaliacoes = 0;

        for (PacoteIntercambio pacote : pacotes) {
            if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacote, sessionManager)) {
                continue;
            }

            totalPacotes++;
            visualizacoes += Math.max(pacote.getVisualizacoes(), 0);
            avaliacoes += Math.max(pacote.getAvaliacoes(), 0);
        }

        textoNumeroFavoritosConta.setText(String.valueOf(totalPacotes));
        textoNumeroPostsConta.setText(String.valueOf(visualizacoes));
        textoNumeroAvaliacoesConta.setText(String.valueOf(avaliacoes));
    }

    private void carregarFavoritos() {
        favoritosExibidos.clear();
        pacotesFavoritosExibidos.clear();

        String emailUsuario = sessionManager.getEmailUsuario();
        Set<String> favoritosIds = favoritosStorage.carregarFavoritos(emailUsuario);
        Set<String> pacotesFavoritosIds = pacoteFavoritosStorage.carregarFavoritos(emailUsuario);
        List<Destino> todosDestinos = destinoStorage.carregarDestinos();
        List<PacoteIntercambio> todosPacotes = pacoteStorage.carregarPacotes();

        for (Destino destino : todosDestinos) {
            if (favoritosIds.contains(destino.getId())) {
                favoritosExibidos.add(destino);
            }
        }

        for (PacoteIntercambio pacote : todosPacotes) {
            if (pacote != null && pacotesFavoritosIds.contains(pacote.getId())) {
                pacotesFavoritosExibidos.add(pacote);
            }
        }

        favoritosAdapter.notifyDataSetChanged();
        pacotesFavoritosAdapter.notifyDataSetChanged();

        int quantidadeDestinos = favoritosExibidos.size();
        int quantidadePacotes = pacotesFavoritosExibidos.size();
        int quantidade = quantidadeDestinos + quantidadePacotes;
        textoNumeroFavoritosConta.setText(String.valueOf(quantidade));

        if (quantidade == 0) {
            textoResumoFavoritosConta.setText("Seus destinos e pacotes favoritos aparecerao aqui");
        } else {
            textoResumoFavoritosConta.setText(montarResumoFavoritos(quantidadeDestinos, quantidadePacotes));
        }

        boolean temDestinos = quantidadeDestinos > 0;
        boolean temPacotes = quantidadePacotes > 0;

        textoVazioFavoritosConta.setVisibility(temDestinos ? View.GONE : View.VISIBLE);
        textoVazioFavoritosConta.setText(quantidade == 0
                ? "Voce ainda nao salvou nenhum destino ou pacote. Explore opcoes e monte sua jornada."
                : "Nenhum destino salvo ainda.");
        listaFavoritosConta.setVisibility(temDestinos ? View.VISIBLE : View.GONE);

        textoVazioPacotesFavoritosConta.setVisibility(temPacotes ? View.GONE : View.VISIBLE);
        textoVazioPacotesFavoritosConta.setText(quantidade == 0
                ? "Voce ainda nao salvou nenhum pacote."
                : "Nenhum pacote salvo ainda.");
        listaPacotesFavoritosConta.setVisibility(temPacotes ? View.VISIBLE : View.GONE);
    }

    private String montarResumoFavoritos(int destinos, int pacotes) {
        String resumoDestinos = destinos == 1 ? "1 destino" : destinos + " destinos";
        String resumoPacotes = pacotes == 1 ? "1 pacote" : pacotes + " pacotes";

        if (destinos > 0 && pacotes > 0) {
            return resumoDestinos + " e " + resumoPacotes + " favoritados";
        }

        if (destinos > 0) {
            return resumoDestinos + " favoritados";
        }

        return resumoPacotes + " favoritados";
    }

    private void atualizarResumoDoUsuario() {
        String emailUsuario = sessionManager.getEmailUsuario();

        if (isBlank(emailUsuario)) {
            textoNumeroPostsConta.setText("0");
            textoNumeroAvaliacoesConta.setText("0");
            return;
        }

        int quantidadePosts = 0;
        List<PostForum> posts = forumStorage.carregarPosts();

        for (PostForum post : posts) {
            if (postPertenceAoUsuarioLogado(post)) {
                quantidadePosts++;
            }
        }

        int quantidadeAvaliacoes = 0;
        List<Destino> destinos = destinoStorage.carregarDestinos();

        for (Destino destino : destinos) {
            if (destino == null || destino.getListaAvaliacoes() == null) {
                continue;
            }

            for (AvaliacaoDestino avaliacao : destino.getListaAvaliacoes()) {
                if (avaliacao != null
                        && avaliacao.getAutorEmail() != null
                        && avaliacao.getAutorEmail().equalsIgnoreCase(emailUsuario)) {
                    quantidadeAvaliacoes++;
                }
            }
        }

        for (PacoteIntercambio pacote : pacoteStorage.carregarPacotes()) {
            if (pacote == null || pacote.getListaAvaliacoes() == null) {
                continue;
            }

            for (AvaliacaoPacote avaliacao : pacote.getListaAvaliacoes()) {
                if (avaliacao != null
                        && avaliacao.getAutorEmail() != null
                        && avaliacao.getAutorEmail().equalsIgnoreCase(emailUsuario)) {
                    quantidadeAvaliacoes++;
                }
            }
        }

        textoNumeroPostsConta.setText(String.valueOf(quantidadePosts));
        textoNumeroAvaliacoesConta.setText(String.valueOf(quantidadeAvaliacoes));

        atualizarResumoDoUsuarioComApiSePossivel(quantidadePosts);
    }

    private boolean postPertenceAoUsuarioLogado(PostForum post) {
        if (post == null || sessionManager == null) {
            return false;
        }

        String emailUsuario = textoNormalizado(sessionManager.getEmailUsuario());
        String usernameUsuario = textoNormalizado(sessionManager.getUsernameAutorForum());
        String autorEmail = textoNormalizado(post.getAutorEmail());
        String autorUsername = textoNormalizado(post.getAutorUsername());

        return (!emailUsuario.isEmpty() && emailUsuario.equals(autorEmail))
                || (!usernameUsuario.isEmpty()
                && (usernameUsuario.equals(autorEmail) || usernameUsuario.equals(autorUsername)));
    }

    private void atualizarResumoDoUsuarioComApiSePossivel(int quantidadePostsLocal) {
        if (!sessionManager.estaLogado() || !sessionManager.isModoApi()) {
            return;
        }

        String username = textoNormalizado(sessionManager.getUsernameAutorForum());
        if (username.isEmpty()) {
            return;
        }

        ApiClient.getApiService(this)
                .listarForuns()
                .enqueue(new Callback<List<ForumResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<ForumResponseDto>> call,
                                           Response<List<ForumResponseDto>> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        int postsApi = 0;
                        for (ForumResponseDto forum : response.body()) {
                            if (forum == null || forum.getIntercambista() == null) {
                                continue;
                            }

                            String autor = textoNormalizado(forum.getIntercambista().getUsername());
                            if (username.equals(autor)) {
                                postsApi++;
                            }
                        }

                        textoNumeroPostsConta.setText(String.valueOf(Math.max(quantidadePostsLocal, postsApi)));
                    }

                    @Override
                    public void onFailure(Call<List<ForumResponseDto>> call, Throwable t) {
                        // Mantem o resumo local quando a API nao responde.
                    }
                });
    }

    private void selecionarFoto() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        launcherGaleria.launch(intent);
    }

    private void salvarPermissaoUri(Uri uri) {
        try {
            final int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
            getContentResolver().takePersistableUriPermission(uri, flags);
        } catch (SecurityException ignored) {
        }
    }

    private void confirmarSaidaDaConta() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Sair da conta")
                .setMessage("Tem certeza que deseja sair da sua conta?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sair", (dialog, which) -> executarLogoutSeguro())
                .show();
    }

    private void executarLogoutSeguro() {
        sincronizandoPerfil = false;
        atualizandoUsername = false;
        atualizandoAgencia = false;

        limparEstadoGoogleCredentialManager();

        sessionManager.logout();

        favoritosExibidos.clear();
        pacotesFavoritosExibidos.clear();

        if (favoritosAdapter != null) {
            favoritosAdapter.notifyDataSetChanged();
        }

        if (pacotesFavoritosAdapter != null) {
            pacotesFavoritosAdapter.notifyDataSetChanged();
        }

        Glide.with(this).clear(imagemPerfilConta);
        imagemPerfilConta.setImageDrawable(null);
        imagemPerfilConta.setImageTintList(null);

        Toast.makeText(this, "Você saiu da conta.", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, com.example.mapadointercambista.activity.main.MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void limparEstadoGoogleCredentialManager() {
        CredentialManager credentialManager = CredentialManager.create(this);
        ClearCredentialStateRequest request = new ClearCredentialStateRequest();

        credentialManager.clearCredentialStateAsync(
                request,
                null,
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<Void, ClearCredentialException>() {
                    @Override
                    public void onResult(Void result) {
                        // Estado de credenciais limpo.
                    }

                    @Override
                    public void onError(@NonNull ClearCredentialException e) {
                        // Falha silenciosa: a sessao local ja foi encerrada.
                    }
                }
        );
    }

    private void abrirEscolhaAcesso() {
        startActivity(new Intent(this, com.example.mapadointercambista.activity.auth.EscolhaAcessoActivity.class));
        TransitionHelper.slideForward(this);
    }

    private void abrirDialogCompletarPerfil() {
        View view = getLayoutInflater().inflate(R.layout.dialog_completar_perfil_conta, null);

        EditText inputUsername = view.findViewById(R.id.inputUsernameCompletarPerfil);
        EditText inputIdade = view.findViewById(R.id.inputIdadeCompletarPerfil);

        String usernameAtual = sessionManager.getUsernameUsuario();
        int idadeAtual = sessionManager.getIdadeUsuario();

        inputUsername.setText(usernameAtual != null ? usernameAtual : "");

        if (idadeAtual > 0) {
            inputIdade.setText(String.valueOf(idadeAtual));
        }

        inputUsername.setFilters(new InputFilter[]{new InputFilter.LengthFilter(30)});
        inputIdade.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Completar perfil")
                .setView(view)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String novoUsername = normalizarUsername(inputUsername.getText().toString());
                    String idadeTexto = inputIdade.getText().toString().trim();

                    if (novoUsername.isEmpty()) {
                        Toast.makeText(this, "Digite um username.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (novoUsername.length() < 3) {
                        Toast.makeText(this, "O username deve ter pelo menos 3 caracteres.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!usernameValido(novoUsername)) {
                        Toast.makeText(this, "Use apenas letras, números, ponto e underline.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int novaIdade = 0;

                    if (!idadeTexto.isEmpty()) {
                        try {
                            novaIdade = Integer.parseInt(idadeTexto);
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Digite uma idade válida.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (novaIdade < 0 || novaIdade > 120) {
                            Toast.makeText(this, "Digite uma idade válida.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    salvarComplementoPerfil(novoUsername, novaIdade);
                })
                .show();
    }

    private void salvarComplementoPerfil(String novoUsername, int novaIdade) {
        if (sessionManager.isContaAgencia()) {
            Toast.makeText(this, "Use a edição de perfil da agência.", Toast.LENGTH_SHORT).show();
            return;
        }

        String usernameAtual = sessionManager.getUsernameUsuario();

        if (!sessionManager.usernameDisponivelLocalmente(novoUsername)
                && (usernameAtual == null || !usernameAtual.equalsIgnoreCase(novoUsername))) {
            Toast.makeText(this, "Esse username já está em uso localmente.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sessionManager.isModoApi()
                && usernameAtual != null
                && !usernameAtual.trim().isEmpty()
                && !usernameAtual.equalsIgnoreCase(novoUsername)) {
            atualizarUsernameApi(usernameAtual, novoUsername);
        } else {
            sessionManager.atualizarUsernameUsuario(usernameAtual, novoUsername);
        }

        sessionManager.salvarPerfilApi(
                sessionManager.getPrimeiroNomeUsuario(),
                sessionManager.getEmailUsuario(),
                novoUsername,
                sessionManager.getSobrenomeUsuario(),
                novaIdade
        );

        sincronizarAutorUsuarioNoForum();
        preencherDadosUsuario();
        textoSubtituloHeroConta.setText(obterSubtituloHeroLogado());

        Toast.makeText(this, "Perfil atualizado com sucesso.", Toast.LENGTH_SHORT).show();
    }

    private void abrirDialogEditarPerfilAgencia() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), 0);

        EditText inputNomeFantasia = criarInputDialogAgencia("Nome fantasia");
        EditText inputRazaoSocial = criarInputDialogAgencia("Razão social");
        EditText inputUsername = criarInputDialogAgencia("Username da agência");

        inputNomeFantasia.setText(sessionManager.getAgenciaNomeFantasia());
        inputRazaoSocial.setText(sessionManager.getAgenciaRazaoSocial());
        inputUsername.setText(sessionManager.getAgenciaUsername());

        inputNomeFantasia.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        inputRazaoSocial.setFilters(new InputFilter[]{new InputFilter.LengthFilter(100)});
        inputUsername.setFilters(new InputFilter[]{new InputFilter.LengthFilter(30)});

        container.addView(inputNomeFantasia);
        container.addView(inputRazaoSocial);
        container.addView(inputUsername);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Editar perfil da agência")
                .setView(container)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String nomeFantasia = InputSecurityUtils.sanitizeUserText(inputNomeFantasia.getText().toString());
                    String razaoSocial = InputSecurityUtils.sanitizeUserText(inputRazaoSocial.getText().toString());
                    String novoUsername = normalizarUsername(inputUsername.getText().toString());

                    if (nomeFantasia.length() < 2) {
                        Toast.makeText(this, "Digite um nome fantasia válido.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (razaoSocial.length() < 3) {
                        Toast.makeText(this, "Digite uma razão social válida.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (novoUsername.length() < 3) {
                        Toast.makeText(this, "O username deve ter pelo menos 3 caracteres.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!usernameValido(novoUsername)) {
                        Toast.makeText(this, "Use apenas letras, números, ponto e underline.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.containsSuspiciousPattern(nomeFantasia)
                            || InputSecurityUtils.containsSuspiciousPattern(razaoSocial)
                            || InputSecurityUtils.containsSuspiciousPattern(novoUsername)) {
                        Toast.makeText(this, "Os dados informados possuem conteúdo inválido.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    salvarPerfilAgencia(nomeFantasia, razaoSocial, novoUsername);
                })
                .show();
    }

    private EditText criarInputDialogAgencia(String hint) {
        EditText input = new EditText(this);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dpToPx(56)
        );
        params.setMargins(0, dpToPx(8), 0, dpToPx(8));

        input.setLayoutParams(params);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setMaxLines(1);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setBackgroundResource(R.drawable.bg_input);
        input.setPadding(dpToPx(14), 0, dpToPx(14), 0);
        input.setTextColor(getColor(R.color.text_primary));
        input.setHintTextColor(getColor(R.color.text_secondary));
        input.setTextSize(15);

        return input;
    }

    private void salvarPerfilAgencia(String nomeFantasia,
                                     String razaoSocial,
                                     String novoUsername) {
        if (atualizandoAgencia) {
            return;
        }

        String usernameAtual = sessionManager.getAgenciaUsername();
        String emailAgencia = sessionManager.getEmailUsuario();
        String cnpjAtual = sessionManager.getAgenciaCnpj();

        boolean usernameMudou = usernameAtual != null
                && !usernameAtual.trim().isEmpty()
                && !usernameAtual.equalsIgnoreCase(novoUsername);

        if (usernameMudou && !sessionManager.usernameAgenciaDisponivelLocalmente(novoUsername)) {
            Toast.makeText(this, "Esse username de agência já está em uso localmente.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sessionManager.isModoApi()) {
            if (isBlank(usernameAtual)) {
                Toast.makeText(this, "Não foi possível identificar o username atual da agência.", Toast.LENGTH_LONG).show();
                return;
            }

            if (isBlank(cnpjAtual)) {
                Toast.makeText(this, "Não foi possível identificar o CNPJ da agência para atualizar na API.", Toast.LENGTH_LONG).show();
                return;
            }

            atualizarAgenciaNaApi(
                    usernameAtual,
                    novoUsername,
                    nomeFantasia,
                    razaoSocial,
                    cnpjAtual,
                    emailAgencia
            );
            return;
        }

        boolean sucesso = sessionManager.atualizarPerfilAgenciaLocal(
                razaoSocial,
                nomeFantasia,
                novoUsername
        );

        if (!sucesso) {
            Toast.makeText(this, "Não foi possível atualizar a agência.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (usernameMudou) {
            pacoteStorage.atualizarUsernameAgenciaNosPacotes(
                    emailAgencia,
                    usernameAtual,
                    novoUsername
            );
        }

        preencherDadosAgencia();
        atualizarResumoDaAgencia();
        textoSubtituloHeroConta.setText("Conta comercial no Mapa do Intercambista");

        Toast.makeText(this, "Perfil da agência atualizado com sucesso.", Toast.LENGTH_SHORT).show();
    }

    private void atualizarAgenciaNaApi(String usernameAtual,
                                       String novoUsername,
                                       String nomeFantasia,
                                       String razaoSocial,
                                       String cnpj,
                                       String emailAgencia) {
        atualizandoAgencia = true;
        setEdicaoAgenciaHabilitada(false);

        AgenciaUpdateRequestDto request = new AgenciaUpdateRequestDto(
                usernameAtual,
                novoUsername,
                nomeFantasia,
                razaoSocial,
                cnpj
        );

        ApiClient.getApiService(this).updateAgencia(request)
                .enqueue(new Callback<AgenciaResponseDto>() {
                    @Override
                    public void onResponse(Call<AgenciaResponseDto> call,
                                           Response<AgenciaResponseDto> response) {
                        atualizandoAgencia = false;
                        setEdicaoAgenciaHabilitada(true);

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(
                                    ContaActivity.this,
                                    "Não foi possível atualizar a agência na API. Verifique se username, CNPJ ou razão social já estão em uso.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        AgenciaResponseDto agenciaAtualizada = response.body();

                        String usernameFinal = !isBlank(agenciaAtualizada.getUsername())
                                ? agenciaAtualizada.getUsername().trim().toLowerCase(java.util.Locale.ROOT)
                                : novoUsername;

                        String nomeFantasiaFinal = !isBlank(agenciaAtualizada.getNomeFantasia())
                                ? agenciaAtualizada.getNomeFantasia()
                                : nomeFantasia;

                        String razaoSocialFinal = !isBlank(agenciaAtualizada.getRazaoSocial())
                                ? agenciaAtualizada.getRazaoSocial()
                                : razaoSocial;

                        String cnpjFinal = !isBlank(agenciaAtualizada.getCnpj())
                                ? agenciaAtualizada.getCnpj()
                                : cnpj;

                        String emailFinal = !isBlank(agenciaAtualizada.getEmail())
                                ? agenciaAtualizada.getEmail()
                                : emailAgencia;

                        sessionManager.salvarPerfilAgenciaApi(
                                emailFinal,
                                usernameFinal,
                                nomeFantasiaFinal,
                                razaoSocialFinal,
                                cnpjFinal
                        );

                        if (!usernameAtual.equalsIgnoreCase(usernameFinal)) {
                            pacoteStorage.atualizarUsernameAgenciaNosPacotes(
                                    emailFinal,
                                    usernameAtual,
                                    usernameFinal
                            );
                        }

                        preencherDadosAgencia();
                        atualizarResumoDaAgencia();
                        textoSubtituloHeroConta.setText("Conta comercial no Mapa do Intercambista");

                        Toast.makeText(
                                ContaActivity.this,
                                "Perfil da agência atualizado com sucesso.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onFailure(Call<AgenciaResponseDto> call, Throwable t) {
                        atualizandoAgencia = false;
                        setEdicaoAgenciaHabilitada(true);

                        Toast.makeText(
                                ContaActivity.this,
                                "Falha ao conectar com a API para atualizar a agência.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void setEdicaoAgenciaHabilitada(boolean habilitado) {
        if (atalhoEditarPerfil != null) {
            atalhoEditarPerfil.setEnabled(habilitado);
            atalhoEditarPerfil.setAlpha(habilitado ? 1f : 0.55f);
        }

        if (textoAlterarFoto != null) {
            textoAlterarFoto.setEnabled(habilitado);
        }

        if (imagemPerfilConta != null) {
            imagemPerfilConta.setEnabled(habilitado);
        }
    }

    private void tentarSincronizarPerfilApi() {
        if (!sessionManager.estaLogado()
                || !sessionManager.isModoApi()
                || sessionManager.isContaAgencia()) {
            return;
        }

        String username = sessionManager.getUsernameUsuario();

        if (username == null || username.trim().isEmpty()) {
            return;
        }

        if (sincronizandoPerfil) {
            return;
        }

        sincronizandoPerfil = true;

        ApiService apiService = ApiClient.getApiService(this);
        apiService.getIntercambista(username).enqueue(new Callback<IntercambistaResponseDto>() {
            @Override
            public void onResponse(Call<IntercambistaResponseDto> call, Response<IntercambistaResponseDto> response) {
                sincronizandoPerfil = false;

                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                IntercambistaResponseDto body = response.body();

                String usernameRemoto = body.getUsername() != null ? body.getUsername() : username;
                String nomeRemoto = body.getNome() != null ? body.getNome() : sessionManager.getPrimeiroNomeUsuario();
                int idadeRemota = body.getIdade();

                sessionManager.salvarPerfilApi(
                        nomeRemoto,
                        sessionManager.getEmailUsuario(),
                        usernameRemoto,
                        sessionManager.getSobrenomeUsuario(),
                        idadeRemota
                );

                String fotoRemota = body.getUrlFotoPerfil();
                if (fotoRemota != null && !fotoRemota.trim().isEmpty()) {
                    sessionManager.salvarFotoUsuario(fotoRemota);
                }

                sincronizarAutorUsuarioNoForum();

                if (!isFinishing() && !isDestroyed()) {
                    preencherDadosUsuario();
                }
            }

            @Override
            public void onFailure(Call<IntercambistaResponseDto> call, Throwable t) {
                sincronizandoPerfil = false;
            }
        });
    }

    private void atualizarUsernameApi(String usernameAtual, String novoUsername) {
        if (atualizandoUsername) {
            return;
        }

        atualizandoUsername = true;

        ApiService apiService = ApiClient.getApiService(this);
        IntercambistaUpdtRequestDto request = new IntercambistaUpdtRequestDto(usernameAtual, novoUsername);

        apiService.updateIntercambista(request).enqueue(new Callback<IntercambistaResponseDto>() {
            @Override
            public void onResponse(Call<IntercambistaResponseDto> call, Response<IntercambistaResponseDto> response) {
                atualizandoUsername = false;

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ContaActivity.this, "Não foi possível atualizar o username.", Toast.LENGTH_SHORT).show();
                    return;
                }

                IntercambistaResponseDto body = response.body();

                String usernameFinal = body.getUsername() != null && !body.getUsername().trim().isEmpty()
                        ? body.getUsername().trim().toLowerCase(java.util.Locale.ROOT)
                        : novoUsername;

                sessionManager.atualizarUsernameUsuario(usernameAtual, usernameFinal);
                sessionManager.salvarPerfilApi(
                        body.getNome() != null ? body.getNome() : sessionManager.getPrimeiroNomeUsuario(),
                        sessionManager.getEmailUsuario(),
                        usernameFinal,
                        sessionManager.getSobrenomeUsuario(),
                        body.getIdade()
                );

                sincronizarAutorUsuarioNoForum();
                preencherDadosUsuario();
                textoSubtituloHeroConta.setText(obterSubtituloHeroLogado());

                Toast.makeText(ContaActivity.this, "Username atualizado com sucesso.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<IntercambistaResponseDto> call, Throwable t) {
                atualizandoUsername = false;
                Toast.makeText(ContaActivity.this, "Falha ao conectar para atualizar username.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String obterSubtituloHeroLogado() {
        String username = sessionManager.getUsernameUsuario();
        int idade = sessionManager.getIdadeUsuario();

        if (!isBlank(username) && idade > 0) {
            return "@" + username + " • " + idade + " anos";
        }

        if (!isBlank(username)) {
            return "@" + username + " • Perfil em configuração";
        }

        if (idade > 0) {
            return "Perfil ativo • " + idade + " anos";
        }

        return "Complete seu perfil no Mapa do Intercambista";
    }

    private String formatarUsernameExibicao(String username) {
        if (isBlank(username)) {
            return "Defina seu username";
        }

        return "@" + username.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String formatarIdadeExibicao(int idade) {
        if (idade <= 0) {
            return "Complete seu perfil";
        }

        return idade + " anos";
    }

    private String normalizarUsername(String valor) {
        if (valor == null) {
            return "";
        }

        return valor.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String textoNormalizado(String valor) {
        if (valor == null) {
            return "";
        }

        String texto = valor.trim().toLowerCase(java.util.Locale.ROOT);
        return texto.startsWith("@") ? texto.substring(1) : texto;
    }

    private boolean usernameValido(String username) {
        return username != null && username.matches("^[a-z0-9._]+$");
    }

    private void sincronizarAutorUsuarioNoForum() {
        if (forumStorage == null || sessionManager == null || !sessionManager.estaLogado() || sessionManager.isContaAgencia()) {
            return;
        }

        forumStorage.atualizarAutorNosPosts(
                sessionManager.getEmailUsuario(),
                sessionManager.getUsernameUsuario(),
                sessionManager.getNomeUsuario(),
                sessionManager.getFotoUsuario()
        );
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void setTextSeguro(TextView textView, String texto) {
        if (textView != null) {
            textView.setText(texto);
        }
    }

}
