package com.example.mapadointercambista.activity.forum;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.adapter.forum.PostForumAdapter;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.dto.response.RespostaResponseDto;
import com.example.mapadointercambista.model.forum.ForumRepository;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.forum.RespostaForum;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppNotificationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.ForumApiMapper;
import com.example.mapadointercambista.util.ForumReactionStorage;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForumActivity extends AppCompatActivity {

    private static final String PREF_FORUM_UI = "forum_ui";
    private static final String KEY_ORDENACAO = "ordenacao";
    private static final int MAX_BUSCA = 80;
    private boolean carregandoApi = false;
    private RecyclerView listaTodosForuns;
    private ForumStorage forumStorage;
    private SessionManager sessionManager;
    private PostForumAdapter adapter;
    private final List<PostForum> postsOriginais = new ArrayList<>();
    private final List<PostForum> postsExibidos = new ArrayList<>();
    private String textoBusca = "";
    private String criterioOrdenacao = "recentes";
    private TextView textoResultadosForum;
    private TextView textoVazioForum;
    private View containerVazioForum;

    private ActivityResultLauncher<Intent> launcherNovoPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forum);

        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);

        forumStorage = new ForumStorage(this);
        sessionManager = new SessionManager(this);

        configurarLauncherNovoPost();

        listaTodosForuns = findViewById(R.id.listaTodosForuns);
        listaTodosForuns.setLayoutManager(new LinearLayoutManager(this));
        listaTodosForuns.setHasFixedSize(false);
        listaTodosForuns.setItemViewCacheSize(10);
        listaTodosForuns.setItemAnimator(null);

        adapter = new PostForumAdapter(this, postsExibidos, true);
        listaTodosForuns.setAdapter(adapter);

        textoResultadosForum = findViewById(R.id.textoResultadosForum);
        containerVazioForum = findViewById(R.id.containerVazioForum);
        textoVazioForum = findViewById(R.id.textoVazioForum);

        EditText barraPesquisa = findViewById(R.id.barraPesquisaForum);
        ImageView iconeFiltro = findViewById(R.id.iconeFiltroForum);

        barraPesquisa.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(MAX_BUSCA)
        });

        AnimationUtils.applyPressAnimation(barraPesquisa);
        AnimationUtils.applyPressAnimation(iconeFiltro);

        criterioOrdenacao = getSharedPreferences(PREF_FORUM_UI, MODE_PRIVATE)
                .getString(KEY_ORDENACAO, "recentes");

        barraPesquisa.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBusca = InputSecurityUtils.sanitizeSearchText(
                        s != null ? s.toString() : "",
                        MAX_BUSCA
                );
                aplicarBuscaEOrdenacao();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        iconeFiltro.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirBottomSheetFiltrosForum();
        });

        carregarPosts();

        View fabNovoPost = findViewById(R.id.fabNovoPost);
        AnimationUtils.applyPressAnimation(fabNovoPost);

        fabNovoPost.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para publicar.", Toast.LENGTH_SHORT).show();
                return;
            }

            AnimationUtils.playBounce(v);

            Intent intent = new Intent(this, NovaPublicacaoActivity.class);
            launcherNovoPost.launch(intent);
            TransitionHelper.slideForward(this);
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_forum);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
        carregarPosts();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            aplicarModoImersivo();
        }
    }

    private void carregarPosts() {
        sincronizarAutorLogadoNoStorage();
        carregarPostsHibridoApiLocal();
    }



    private void carregarPostsApi() {
        if (carregandoApi) {
            return;
        }

        carregandoApi = true;
        textoResultadosForum.setText(AppSettingsUtils.traduzir(this, "Carregando publicacoes..."));

        ApiClient.getApiService(this)
                .listarForuns()
                .enqueue(new Callback<List<ForumResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<ForumResponseDto>> call,
                                           Response<List<ForumResponseDto>> response) {
                        carregandoApi = false;

                        if (!response.isSuccessful() || response.body() == null) {
                            carregarPostsLocais();
                            return;
                        }

                        List<PostForum> postsApi = ForumApiMapper.mapearForuns(response.body());

                        postsOriginais.clear();
                        postsOriginais.addAll(postsApi);

                        AppNotificationUtils.notificarNovosPosts(ForumActivity.this, postsApi);
                        AppNotificationUtils.notificarInteracoesPostsSeNecessario(ForumActivity.this, postsApi);
                        aplicarBuscaEOrdenacao();
                    }

                    @Override
                    public void onFailure(Call<List<ForumResponseDto>> call, Throwable t) {
                        carregandoApi = false;
                        carregarPostsLocais();
                    }
                });
    }


    private void configurarLauncherNovoPost() {
        launcherNovoPost = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        sincronizarPosts();
                    }
                }
        );
    }

    private void carregarPostsHibridoApiLocal() {
        if (carregandoApi) {
            return;
        }

        carregandoApi = true;

        if (textoResultadosForum != null) {
            textoResultadosForum.setText(AppSettingsUtils.traduzir(this, "Carregando publicacoes..."));
        }

        ApiClient.getApiService(this)
                .listarForuns()
                .enqueue(new Callback<List<ForumResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<ForumResponseDto>> call,
                                           Response<List<ForumResponseDto>> response) {
                        carregandoApi = false;

                        if (!response.isSuccessful() || response.body() == null) {
                            carregarPostsLocais();
                            return;
                        }

                        List<PostForum> postsApi = ForumApiMapper.mapearForuns(response.body());
                        List<PostForum> postsLocais = forumStorage.carregarPosts();

                        List<PostForum> postsMesclados = mesclarPostsApiELocais(postsApi, postsLocais);

                        forumStorage.salvarPosts(postsMesclados);

                        postsOriginais.clear();
                        postsOriginais.addAll(postsMesclados);

                        AppNotificationUtils.notificarNovosPosts(ForumActivity.this, postsMesclados);
                        AppNotificationUtils.notificarInteracoesPostsSeNecessario(ForumActivity.this, postsMesclados);
                        aplicarBuscaEOrdenacao();
                        carregarContadoresRespostasApi(postsMesclados);
                    }

                    @Override
                    public void onFailure(Call<List<ForumResponseDto>> call, Throwable t) {
                        carregandoApi = false;
                        carregarPostsLocais();
                    }
                });
    }

    private void carregarPostsLocais() {
        List<PostForum> posts = forumStorage.carregarPosts();

        if (posts.isEmpty()) {
            posts = ForumRepository.criarPostsIniciais();
            forumStorage.salvarPosts(posts);
        }

        postsOriginais.clear();
        postsOriginais.addAll(posts);

        AppNotificationUtils.notificarInteracoesPostsSeNecessario(this, posts);
        aplicarBuscaEOrdenacao();
    }

    private List<PostForum> mesclarPostsApiELocais(List<PostForum> postsApi, List<PostForum> postsLocais) {
        Map<String, PostForum> mapa = new LinkedHashMap<>();
        Map<String, PostForum> locaisPorId = new LinkedHashMap<>();

        if (postsLocais != null) {
            for (PostForum postLocal : postsLocais) {
                if (postLocal == null || isBlank(postLocal.getId())) {
                    continue;
                }

                locaisPorId.put(postLocal.getId(), postLocal);
            }
        }

        if (postsApi != null) {
            for (PostForum post : postsApi) {
                if (post == null || isBlank(post.getId())) {
                    continue;
                }

                PostForum local = locaisPorId.get(post.getId());
                if (local != null) {
                    mesclarEstadoLocalNoPostApi(post, local);
                }
                aplicarAjustesReacaoApi(post);

                mapa.put(post.getId(), post);
            }
        }

        if (postsLocais != null) {
            for (PostForum postLocal : postsLocais) {
                if (postLocal == null || isBlank(postLocal.getId())) {
                    continue;
                }

                if (!mapa.containsKey(postLocal.getId())) {
                    mapa.put(postLocal.getId(), postLocal);
                }
            }
        }

        return new ArrayList<>(mapa.values());
    }

    private void mesclarEstadoLocalNoPostApi(PostForum postApi, PostForum postLocal) {
        if (postApi == null || postLocal == null) {
            return;
        }

        if (postLocal.getRespostas() != null && !postLocal.getRespostas().isEmpty()) {
            postApi.setRespostas(postLocal.getRespostas());
            postApi.setQuantidadeRespostasServidor(Math.max(
                    postApi.getQuantidadeRespostas(),
                    postLocal.getQuantidadeRespostas()
            ));
        }

        boolean temReacaoLocal = (postLocal.getUsuariosLike() != null && !postLocal.getUsuariosLike().isEmpty())
                || (postLocal.getUsuariosDislike() != null && !postLocal.getUsuariosDislike().isEmpty());

        if (temReacaoLocal) {
            postApi.setUsuariosLike(postLocal.getUsuariosLike());
            postApi.setUsuariosDislike(postLocal.getUsuariosDislike());
            postApi.setLikesServidor(postLocal.getLikes());
            postApi.setDislikesServidor(postLocal.getDislikes());
        }
    }

    private void aplicarAjustesReacaoApi(PostForum postApi) {
        if (postApi == null || isBlank(postApi.getId())) {
            return;
        }

        ForumReactionStorage reactionStorage = new ForumReactionStorage(this);
        String usuarioKey = getUsuarioReacaoKey();
        int ajusteLikes = reactionStorage.getAjusteLikePost(usuarioKey, postApi.getId());
        int ajusteDislikes = reactionStorage.getAjusteDislikePost(usuarioKey, postApi.getId());

        if (ajusteLikes != 0) {
            postApi.setLikesServidor(Math.max(postApi.getLikes() + ajusteLikes, 0));
        }

        if (ajusteDislikes != 0) {
            postApi.setDislikesServidor(Math.max(postApi.getDislikes() + ajusteDislikes, 0));
        }
    }

    private String getUsuarioReacaoKey() {
        if (sessionManager == null) {
            return "";
        }

        String email = sessionManager.getEmailUsuario();
        if (email != null && !email.trim().isEmpty()) {
            return email.trim().toLowerCase(java.util.Locale.ROOT);
        }

        String username = sessionManager.getUsernameAutorForum();
        return username != null ? username.trim().toLowerCase(java.util.Locale.ROOT) : "";
    }

    private void carregarContadoresRespostasApi(List<PostForum> posts) {
        if (posts == null || posts.isEmpty()) {
            return;
        }

        for (PostForum post : posts) {
            if (!postEhDaApi(post)) {
                continue;
            }

            ApiClient.getApiService(this)
                    .listarRespostasPorForum(post.getId())
                    .enqueue(new Callback<List<RespostaResponseDto>>() {
                        @Override
                        public void onResponse(Call<List<RespostaResponseDto>> call,
                                               Response<List<RespostaResponseDto>> response) {
                            if (!response.isSuccessful() || response.body() == null) {
                                return;
                            }

                            List<RespostaForum> respostasApi = ForumApiMapper.mapearRespostas(response.body());
                            PostForum local = forumStorage.buscarPostPorId(post.getId());
                            List<RespostaForum> respostasLocais = local != null
                                    ? local.getRespostas()
                                    : post.getRespostas();
                            List<RespostaForum> respostasMescladas = mesclarRespostasApiELocais(
                                    respostasApi,
                                    respostasLocais
                            );

                            AppNotificationUtils.notificarNovaRespostaSeNecessario(
                                    ForumActivity.this,
                                    post,
                                    respostasMescladas.size()
                            );
                            AppNotificationUtils.notificarInteracoesRespostasSeNecessario(
                                    ForumActivity.this,
                                    post,
                                    respostasMescladas
                            );
                            atualizarRespostasDoPost(post.getId(), respostasMescladas);
                        }

                        @Override
                        public void onFailure(Call<List<RespostaResponseDto>> call, Throwable t) {
                            // Mantém o contador local quando a API não responde.
                        }
                    });
        }
    }

    private List<RespostaForum> mesclarRespostasApiELocais(List<RespostaForum> respostasApi,
                                                           List<RespostaForum> respostasLocais) {
        Map<String, RespostaForum> respostasApiPorId = new LinkedHashMap<>();
        List<RespostaForum> resultado = new ArrayList<>();
        Set<String> idsAdicionados = new HashSet<>();

        if (respostasApi != null) {
            for (RespostaForum respostaApi : respostasApi) {
                if (respostaApi == null || isBlank(respostaApi.getId())) {
                    continue;
                }

                respostasApiPorId.put(respostaApi.getId(), respostaApi);
            }
        }

        if (respostasLocais != null) {
            for (RespostaForum respostaLocal : respostasLocais) {
                if (respostaLocal == null || isBlank(respostaLocal.getId())) {
                    continue;
                }

                RespostaForum respostaApi = respostasApiPorId.get(respostaLocal.getId());
                if (respostaApi != null) {
                    respostaApi.setNivel(respostaLocal.getNivel());
                    respostaApi.setVisivel(respostaLocal.isVisivel());
                    respostaApi.setTemRespostas(respostaLocal.isTemRespostas());
                    resultado.add(respostaApi);
                } else {
                    resultado.add(respostaLocal);
                }

                idsAdicionados.add(respostaLocal.getId());
            }
        }

        if (respostasApi != null) {
            for (RespostaForum respostaApi : respostasApi) {
                if (respostaApi == null || isBlank(respostaApi.getId())) {
                    continue;
                }

                if (!idsAdicionados.contains(respostaApi.getId())) {
                    resultado.add(respostaApi);
                }
            }
        }

        return resultado;
    }

    private void atualizarRespostasDoPost(String postId, List<RespostaForum> respostas) {
        List<PostForum> posts = forumStorage.carregarPosts();
        boolean alterouStorage = false;

        for (PostForum post : posts) {
            if (post != null && postId.equals(post.getId())) {
                post.setRespostas(respostas);
                post.setQuantidadeRespostasServidor(respostas != null ? respostas.size() : 0);
                alterouStorage = true;
                break;
            }
        }

        if (alterouStorage) {
            forumStorage.salvarPosts(posts);
        }

        for (PostForum post : postsOriginais) {
            if (post != null && postId.equals(post.getId())) {
                post.setRespostas(respostas);
                post.setQuantidadeRespostasServidor(respostas != null ? respostas.size() : 0);
                break;
            }
        }

        aplicarBuscaEOrdenacao();
    }

    private boolean postEhDaApi(PostForum post) {
        if (post == null || isBlank(post.getId())) {
            return false;
        }

        String autor = post.getAutorEmail();
        return autor != null && !autor.trim().isEmpty() && !autor.contains("@");
    }

    private void sincronizarAutorLogadoNoStorage() {
        if (forumStorage == null || sessionManager == null || !sessionManager.estaLogado()) {
            return;
        }

        forumStorage.atualizarAutorNosPosts(
                sessionManager.getEmailUsuario(),
                sessionManager.getUsernameAutorForum(),
                sessionManager.getNomeAutorForum(),
                sessionManager.getFotoAutorForum(),
                sessionManager.isAutorAgenciaForum()
        );
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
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

    private void carregarPostsIniciais() {
        List<PostForum> posts = forumStorage.carregarPosts();

        if (posts.isEmpty()) {
            posts = ForumRepository.criarPostsIniciais();
            forumStorage.salvarPosts(posts);
        }

        postsOriginais.clear();
        postsOriginais.addAll(posts);
        aplicarBuscaEOrdenacao();
    }

    private void sincronizarPosts() {
        List<PostForum> atualizados = forumStorage.carregarPosts();

        if (atualizados.size() == postsOriginais.size()) {
            boolean mudou = false;

            for (int i = 0; i < atualizados.size(); i++) {
                PostForum antigo = postsOriginais.get(i);
                PostForum novo = atualizados.get(i);

                if (!textoSeguro(antigo.getId()).equals(textoSeguro(novo.getId()))
                        || antigo.getLikes() != novo.getLikes()
                        || antigo.getDislikes() != novo.getDislikes()
                        || antigo.getQuantidadeRespostas() != novo.getQuantidadeRespostas()
                        || !textoSeguro(antigo.getTitulo()).equals(textoSeguro(novo.getTitulo()))
                        || !textoSeguro(antigo.getMensagem()).equals(textoSeguro(novo.getMensagem()))
                        || !textoSeguro(antigo.getImagemUri()).equals(textoSeguro(novo.getImagemUri()))) {
                    mudou = true;
                    break;
                }
            }

            if (!mudou) {
                return;
            }
        }

        postsOriginais.clear();
        postsOriginais.addAll(atualizados);
        aplicarBuscaEOrdenacao();
    }

    private void aplicarBuscaEOrdenacao() {
        List<PostForum> filtrados = new ArrayList<>();
        String busca = InputSecurityUtils.sanitizeSearchText(textoBusca, MAX_BUSCA).toLowerCase(java.util.Locale.ROOT);

        for (PostForum post : postsOriginais) {
            String autor = textoSeguro(post.getAutorNome()).toLowerCase(java.util.Locale.ROOT);
            String titulo = textoSeguro(post.getTitulo()).toLowerCase(java.util.Locale.ROOT);
            String mensagem = textoSeguro(post.getMensagem()).toLowerCase(java.util.Locale.ROOT);

            if (busca.isEmpty()
                    || autor.contains(busca)
                    || titulo.contains(busca)
                    || mensagem.contains(busca)) {
                filtrados.add(post);
            }
        }

        ordenarLista(filtrados);

        postsExibidos.clear();
        postsExibidos.addAll(filtrados);
        adapter.notifyDataSetChanged();

        int quantidade = filtrados.size();
        textoResultadosForum.setText(AppSettingsUtils.traduzirFormatado(
                this,
                quantidade == 1 ? "1 publicacao encontrada" : "%d publicacoes encontradas",
                quantidade == 1 ? "1 post found" : "%d posts found",
                quantidade == 1 ? "1 publicacion encontrada" : "%d publicaciones encontradas",
                quantidade
        ));

        boolean vazio = quantidade == 0;
        containerVazioForum.setVisibility(vazio ? View.VISIBLE : View.GONE);
        listaTodosForuns.setVisibility(vazio ? View.GONE : View.VISIBLE);

        if (vazio) {
            textoVazioForum.setText(AppSettingsUtils.traduzir(
                    this,
                    busca.isEmpty()
                            ? "Ainda nao existem publicacoes no forum."
                            : "Nenhuma publicacao encontrada."
            ));
        }
    }

    private void ordenarLista(List<PostForum> lista) {
        switch (criterioOrdenacao) {
            case "curtidos":
                Collections.sort(lista, (a, b) -> Integer.compare(b.getLikes(), a.getLikes()));
                break;

            case "respondidos":
                Collections.sort(lista, (a, b) -> Integer.compare(b.getQuantidadeRespostas(), a.getQuantidadeRespostas()));
                break;

            case "recentes":
            default:
                Collections.sort(lista, (a, b) -> Long.compare(b.getCriadoEm(), a.getCriadoEm()));
                break;
        }
    }

    private void abrirBottomSheetFiltrosForum() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        android.view.ViewGroup root = findViewById(android.R.id.content);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_filtros_forum, root, false);
        dialog.setContentView(view);

        View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            bottomSheet.setBackgroundResource(android.R.color.transparent);
        }

        RadioButton radioRecentes = view.findViewById(R.id.radioRecentesForum);
        RadioButton radioCurtidos = view.findViewById(R.id.radioCurtidosForum);
        RadioButton radioRespondidos = view.findViewById(R.id.radioRespondidosForum);

        View.OnClickListener selecionarUnico = v -> {
            radioRecentes.setChecked(v == radioRecentes);
            radioCurtidos.setChecked(v == radioCurtidos);
            radioRespondidos.setChecked(v == radioRespondidos);
        };

        radioRecentes.setOnClickListener(selecionarUnico);
        radioCurtidos.setOnClickListener(selecionarUnico);
        radioRespondidos.setOnClickListener(selecionarUnico);

        switch (criterioOrdenacao) {
            case "curtidos":
                radioCurtidos.setChecked(true);
                break;
            case "respondidos":
                radioRespondidos.setChecked(true);
                break;
            case "recentes":
            default:
                radioRecentes.setChecked(true);
                break;
        }

        view.findViewById(R.id.botaoFecharFiltrosForum).setOnClickListener(v -> dialog.dismiss());

        view.findViewById(R.id.botaoAplicarFiltrosForum).setOnClickListener(v -> {
            if (radioCurtidos.isChecked()) {
                criterioOrdenacao = "curtidos";
            } else if (radioRespondidos.isChecked()) {
                criterioOrdenacao = "respondidos";
            } else {
                criterioOrdenacao = "recentes";
            }

            getSharedPreferences(PREF_FORUM_UI, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_ORDENACAO, criterioOrdenacao)
                    .apply();

            aplicarBuscaEOrdenacao();
            dialog.dismiss();
        });

        dialog.show();
    }

    private String textoSeguro(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor);
    }
}
