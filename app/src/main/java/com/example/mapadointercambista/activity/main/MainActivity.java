package com.example.mapadointercambista.activity.main;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.auth.LoginActivity;
import com.example.mapadointercambista.activity.chatbot.ChatbotActivity;
import com.example.mapadointercambista.activity.forum.ForumActivity;
import com.example.mapadointercambista.activity.pacotes.PacotesActivity;
import com.example.mapadointercambista.adapter.destino.DestinoAdapter;
import com.example.mapadointercambista.adapter.forum.PostForumAdapter;
import com.example.mapadointercambista.adapter.home.CarrosselAdapter;
import com.example.mapadointercambista.adapter.pacote.PacoteAdapter;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.model.destino.Destino;
import com.example.mapadointercambista.model.destino.DestinoRepository;
import com.example.mapadointercambista.model.destino.DestinoStorage;
import com.example.mapadointercambista.model.destino.FavoritosStorage;
import com.example.mapadointercambista.model.forum.ForumRepository;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppNotificationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.ForumApiMapper;
import com.example.mapadointercambista.util.ForumReactionStorage;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final long AUTO_SLIDE_DELAY_MS = 4500L;
    private static final int LIMITE_PACOTES_HOME = 3;
    private static final int LIMITE_POSTS_HOME = 3;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<PacoteIntercambio> pacotesHome = new ArrayList<>();
    private final List<PostForum> postsHome = new ArrayList<>();
    private final List<Destino> favoritosHome = new ArrayList<>();
    private final List<PacoteIntercambio> todosPacotesHome = new ArrayList<>();
    private final List<PostForum> todosPostsHome = new ArrayList<>();
    private final List<Destino> todosFavoritosHome = new ArrayList<>();
    private Runnable autoSlideRunnable;
    private ViewPager2 carrossel;
    private RecyclerView listaPacotesHome;
    private RecyclerView listaForum;
    private RecyclerView listaFavoritosHome;
    private PacoteAdapter adapterPacotes;
    private PostForumAdapter adapterForum;
    private DestinoAdapter adapterFavoritos;
    private boolean dadosCarregados = false;
    private LinearLayout indicadorCarrossel;
    private int totalBanners = 0;
    private LinearLayout secaoFavoritosHome;
    private LinearLayout secaoPacotesHome;
    private LinearLayout secaoForumHome;
    private TextView textoResumoFavoritosHome;
    private TextView verTodosDestinos;
    private TextView verTodosForum;
    private EditText barraPesquisa;
    private SessionManager sessionManager;
    private FavoritosStorage favoritosStorage;
    private String textoBuscaAtual = "";
    private LinearLayout containerVazioHome;
    private TextView textoTituloVazioHome;
    private TextView textoDescricaoVazioHome;
    private com.facebook.shimmer.ShimmerFrameLayout shimmerDestinosHome;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        if (sessionManager.sessaoApiExpirada()) {
            sessionManager.logout();
            Toast.makeText(this, "Sua sessão expirou. Faça login novamente.", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            TransitionHelper.slideForward(this);
            finish();
            return;
        }

        favoritosStorage = new FavoritosStorage(this);

        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
        configurarInsets();
        inicializarViews();
        configurarCarrossel();
        configurarListas();
        configurarBusca();
        configurarAcoes();
        aplicarMicrointeracoesHome();
        mostrarSkeletonHome(true);
        carregarDadosIniciais();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_home);
    }

    private void configurarInsets() {
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    0
            );

            return insets;
        });
    }

    private void inicializarViews() {
        carrossel = findViewById(R.id.carrossel);
        listaPacotesHome = findViewById(R.id.listaPacotesHome);
        listaForum = findViewById(R.id.listaForum);
        listaFavoritosHome = findViewById(R.id.listaFavoritosHome);
        indicadorCarrossel = findViewById(R.id.indicadorCarrossel);
        secaoFavoritosHome = findViewById(R.id.secaoFavoritosHome);
        textoResumoFavoritosHome = findViewById(R.id.textoResumoFavoritosHome);
        barraPesquisa = findViewById(R.id.barraPesquisa);
        verTodosDestinos = findViewById(R.id.verTodosDestinos);
        verTodosForum = findViewById(R.id.verTodosForum);
        containerVazioHome = findViewById(R.id.containerVazioHome);
        textoTituloVazioHome = findViewById(R.id.textoTituloVazioHome);
        textoDescricaoVazioHome = findViewById(R.id.textoDescricaoVazioHome);
        shimmerDestinosHome = findViewById(R.id.shimmerDestinosHome);

        secaoPacotesHome = (LinearLayout) listaPacotesHome.getParent();
        secaoForumHome = (LinearLayout) listaForum.getParent();
    }

    private void configurarCarrossel() {
        int[] imagens = {
                R.drawable.banner1,
                R.drawable.banner2,
                R.drawable.banner3
        };

        CarrosselAdapter adapterCarrossel = new CarrosselAdapter(imagens);
        carrossel.setAdapter(adapterCarrossel);
        totalBanners = imagens.length;
        configurarIndicadores(totalBanners);
        atualizarIndicador(0);

        carrossel.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                atualizarIndicador(position);
            }
        });

        carrossel.setOffscreenPageLimit(1);

        autoSlideRunnable = () -> {
            if (carrossel == null || carrossel.getAdapter() == null) return;

            int total = carrossel.getAdapter().getItemCount();
            if (total <= 1) return;

            int proximo = (carrossel.getCurrentItem() + 1) % total;
            carrossel.setCurrentItem(proximo, true);

            handler.postDelayed(autoSlideRunnable, AUTO_SLIDE_DELAY_MS);
        };
    }

    private void mostrarSkeletonHome(boolean mostrar) {
        if (mostrar) {
            shimmerDestinosHome.setVisibility(View.VISIBLE);
            shimmerDestinosHome.startShimmer();
            listaPacotesHome.setVisibility(View.GONE);
        } else {
            shimmerDestinosHome.stopShimmer();
            shimmerDestinosHome.setVisibility(View.GONE);
            listaPacotesHome.setVisibility(View.VISIBLE);
        }
    }

    private void configurarIndicadores(int quantidade) {
        if (indicadorCarrossel == null) return;

        indicadorCarrossel.removeAllViews();

        for (int i = 0; i < quantidade; i++) {
            View indicador = new View(this);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(20, 8);
            params.setMargins(6, 0, 6, 0);
            indicador.setLayoutParams(params);
            indicador.setBackgroundResource(R.drawable.bg_indicador_carrossel_inativo);

            indicadorCarrossel.addView(indicador);
        }
    }

    private void atualizarIndicador(int posicaoAtiva) {
        if (indicadorCarrossel == null) return;

        for (int i = 0; i < indicadorCarrossel.getChildCount(); i++) {
            View indicador = indicadorCarrossel.getChildAt(i);
            indicador.setBackgroundResource(
                    i == posicaoAtiva
                            ? R.drawable.bg_indicador_carrossel_ativo
                            : R.drawable.bg_indicador_carrossel_inativo
            );
        }
    }

    private void configurarBusca() {
        barraPesquisa.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                aplicarModoImersivo();
            }
        });

        barraPesquisa.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBuscaAtual = InputSecurityUtils.sanitizeUserText(
                        s != null ? s.toString() : ""
                );
                aplicarBuscaHome();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void configurarAcoes() {
        verTodosDestinos.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, PacotesActivity.class));
                TransitionHelper.slideForward(this);
        });

        verTodosForum.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, ForumActivity.class));
                TransitionHelper.slideForward(this);
        });

        View fabChatbot = findViewById(R.id.fabChatbot);
        AnimationUtils.applyPressAnimation(fabChatbot);

        fabChatbot.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(MainActivity.this, ChatbotActivity.class));
            TransitionHelper.slideForward(this);
        });
    }

    private void configurarListas() {
        listaFavoritosHome.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        listaFavoritosHome.setHasFixedSize(true);
        listaFavoritosHome.setItemViewCacheSize(6);

        adapterFavoritos = new DestinoAdapter(this, favoritosHome);
        listaFavoritosHome.setAdapter(adapterFavoritos);

        listaPacotesHome.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        listaPacotesHome.setHasFixedSize(true);
        listaPacotesHome.setItemViewCacheSize(6);

        adapterPacotes = new PacoteAdapter(this, pacotesHome);
        listaPacotesHome.setAdapter(adapterPacotes);

        listaForum.setLayoutManager(new LinearLayoutManager(this));
        listaForum.setHasFixedSize(false);
        listaForum.setItemViewCacheSize(8);
        listaForum.setItemAnimator(null);

        adapterForum = new PostForumAdapter(this, postsHome, false);
        listaForum.setAdapter(adapterForum);
    }

    private void aplicarMicrointeracoesHome() {
        AnimationUtils.applyPressAnimation(verTodosDestinos);
        AnimationUtils.applyPressAnimation(verTodosForum);
        AnimationUtils.applyPressAnimation(barraPesquisa);
    }

    private void carregarDadosIniciais() {
        if (dadosCarregados) return;

        carregarPacotesHomeBase();
        carregarForumHomeBase();
        carregarFavoritosHomeBase();
        aplicarBuscaHome();
        carregarDadosApiHome();
        listaPacotesHome.postDelayed(() -> mostrarSkeletonHome(false), 1200);

        dadosCarregados = true;
    }

    private void carregarDadosApiHome() {
        carregarPacotesHomeApi();
        carregarForumHomeApi();
    }

    private void carregarPacotesHomeApi() {
        ApiClient.getApiService(this)
                .getPacotes()
                .enqueue(new Callback<List<DestinoResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<DestinoResponseDto>> call,
                                           Response<List<DestinoResponseDto>> response) {
                        mostrarSkeletonHome(false);

                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        List<PacoteIntercambio> pacotesApi = PacoteApiMapper.mapearLista(response.body());
                        List<PacoteIntercambio> pacotesMesclados = mesclarPacotesHome(pacotesApi);

                        todosPacotesHome.clear();
                        adicionarPacotesHomeLimitados(pacotesMesclados);
                        aplicarBuscaHome();
                    }

                    @Override
                    public void onFailure(Call<List<DestinoResponseDto>> call, Throwable t) {
                        mostrarSkeletonHome(false);
                    }
                });
    }

    private void carregarForumHomeApi() {
        ApiClient.getApiService(this)
                .listarForuns()
                .enqueue(new Callback<List<ForumResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<ForumResponseDto>> call,
                                           Response<List<ForumResponseDto>> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        ForumStorage forumStorage = new ForumStorage(MainActivity.this);
                        List<PostForum> postsApi = ForumApiMapper.mapearForuns(response.body());
                        List<PostForum> postsMesclados = mesclarPostsHome(postsApi, forumStorage.carregarPosts());

                        forumStorage.salvarPosts(postsMesclados);
                        AppNotificationUtils.notificarNovosPosts(MainActivity.this, postsMesclados);
                        AppNotificationUtils.notificarInteracoesPostsSeNecessario(MainActivity.this, postsMesclados);

                        todosPostsHome.clear();
                        int limite = Math.min(postsMesclados.size(), LIMITE_POSTS_HOME);
                        for (int i = 0; i < limite; i++) {
                            todosPostsHome.add(postsMesclados.get(i));
                        }

                        aplicarBuscaHome();
                    }

                    @Override
                    public void onFailure(Call<List<ForumResponseDto>> call, Throwable t) {
                        // Mantem os posts locais quando a API nao responde.
                    }
                });
    }

    private void carregarPacotesHomeBase() {
        List<PacoteIntercambio> pacotes = new PacoteStorage(this).carregarPacotes();

        todosPacotesHome.clear();

        adicionarPacotesHomeLimitados(pacotes);
    }

    private void carregarForumHomeBase() {
        ForumStorage forumStorage = new ForumStorage(this);
        List<PostForum> posts = forumStorage.carregarPosts();

        if (posts.isEmpty()) {
            posts = ForumRepository.criarPostsIniciais();
            forumStorage.salvarPosts(posts);
        }

        todosPostsHome.clear();

        int limite = Math.min(posts.size(), LIMITE_POSTS_HOME);
        for (int i = 0; i < limite; i++) {
            todosPostsHome.add(posts.get(i));
        }
    }

    private void adicionarPacotesHomeLimitados(List<PacoteIntercambio> pacotes) {
        if (pacotes == null) {
            return;
        }

        int adicionados = 0;
        for (PacoteIntercambio pacote : pacotes) {
            if (pacote == null || !pacote.isAtivo()) {
                continue;
            }

            todosPacotesHome.add(pacote);
            adicionados++;

            if (adicionados >= LIMITE_PACOTES_HOME) {
                break;
            }
        }
    }

    private List<PacoteIntercambio> mesclarPacotesHome(List<PacoteIntercambio> pacotesApi) {
        Map<String, PacoteIntercambio> mapa = new LinkedHashMap<>();
        PacoteStorage storage = new PacoteStorage(this);
        List<PacoteIntercambio> locais = storage.carregarPacotes();
        Map<String, PacoteIntercambio> locaisPorId = new LinkedHashMap<>();

        for (PacoteIntercambio local : locais) {
            if (local != null && local.getId() != null) {
                locaisPorId.put(local.getId(), local);
            }
        }

        if (pacotesApi != null) {
            for (PacoteIntercambio pacoteApi : pacotesApi) {
                if (pacoteApi == null || pacoteApi.getId() == null) {
                    continue;
                }

                PacoteIntercambio local = locaisPorId.get(pacoteApi.getId());
                if (local != null) {
                    aplicarDadosLocaisNoPacoteApi(pacoteApi, local);
                }

                mapa.put(pacoteApi.getId(), pacoteApi);
            }
        }

        for (PacoteIntercambio local : locais) {
            if (local == null || local.getId() == null) {
                continue;
            }

            if (local.getId().startsWith("pacote_") && !mapa.containsKey(local.getId())) {
                mapa.put(local.getId(), local);
            }
        }

        return new ArrayList<>(mapa.values());
    }

    private void aplicarDadosLocaisNoPacoteApi(PacoteIntercambio pacoteApi,
                                               PacoteIntercambio pacoteLocal) {
        if (pacoteApi == null || pacoteLocal == null) {
            return;
        }

        if (pacoteApi.getListaAvaliacoes() == null || pacoteApi.getListaAvaliacoes().isEmpty()) {
            pacoteApi.setListaAvaliacoes(pacoteLocal.getListaAvaliacoes());
        }

        pacoteApi.setVisualizacoes(Math.max(pacoteApi.getVisualizacoes(), pacoteLocal.getVisualizacoes()));
    }

    private List<PostForum> mesclarPostsHome(List<PostForum> postsApi, List<PostForum> postsLocais) {
        Map<String, PostForum> mapa = new LinkedHashMap<>();
        Map<String, PostForum> locaisPorId = new LinkedHashMap<>();

        if (postsLocais != null) {
            for (PostForum postLocal : postsLocais) {
                if (postLocal != null && postLocal.getId() != null) {
                    locaisPorId.put(postLocal.getId(), postLocal);
                }
            }
        }

        if (postsApi != null) {
            for (PostForum post : postsApi) {
                if (post != null && post.getId() != null) {
                    PostForum local = locaisPorId.get(post.getId());
                    if (local != null) {
                        mesclarEstadoLocalNoPostApi(post, local);
                    }
                    aplicarAjustesReacaoApi(post);
                    mapa.put(post.getId(), post);
                }
            }
        }

        if (postsLocais != null) {
            for (PostForum post : postsLocais) {
                if (post != null && post.getId() != null && !mapa.containsKey(post.getId())) {
                    mapa.put(post.getId(), post);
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
        if (postApi == null || postApi.getId() == null) {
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
        String email = sessionManager.getEmailUsuario();
        if (email != null && !email.trim().isEmpty()) {
            return email.trim().toLowerCase(java.util.Locale.ROOT);
        }

        String username = sessionManager.getUsernameAutorForum();
        return username != null ? username.trim().toLowerCase(java.util.Locale.ROOT) : "";
    }

    private void carregarFavoritosHomeBase() {
        todosFavoritosHome.clear();

        if (!sessionManager.estaLogado()) {
            secaoFavoritosHome.setVisibility(View.GONE);
            return;
        }

        List<Destino> todosDestinos = new DestinoStorage(this).carregarDestinos();

        if (todosDestinos.isEmpty()) {
            todosDestinos = DestinoRepository.getDestinos();
            new DestinoStorage(this).salvarDestinos(todosDestinos);
        }

        java.util.Set<String> favoritosIds =
                favoritosStorage.carregarFavoritos(sessionManager.getEmailUsuario());

        for (Destino destino : todosDestinos) {
            if (favoritosIds.contains(destino.getId())) {
                todosFavoritosHome.add(destino);
            }
        }
    }

    private void aplicarBuscaHome() {
        String busca = textoBuscaAtual != null
                ? textoBuscaAtual.trim().toLowerCase(java.util.Locale.ROOT)
                : "";

        favoritosHome.clear();
        pacotesHome.clear();
        postsHome.clear();

        if (busca.isEmpty()) {
            favoritosHome.addAll(todosFavoritosHome);
            pacotesHome.addAll(todosPacotesHome);
            postsHome.addAll(todosPostsHome);
        } else {
            for (Destino destino : todosFavoritosHome) {
                if (destinoCorrespondeBusca(destino, busca)) {
                    favoritosHome.add(destino);
                }
            }

            for (PacoteIntercambio pacote : todosPacotesHome) {
                if (pacoteCorrespondeBusca(pacote, busca)) {
                    pacotesHome.add(pacote);
                }
            }

            for (PostForum post : todosPostsHome) {
                if (postCorrespondeBusca(post, busca)) {
                    postsHome.add(post);
                }
            }
        }

        atualizarSecoesHome(busca.isEmpty());

        adapterFavoritos.notifyDataSetChanged();
        adapterPacotes.notifyDataSetChanged();
        adapterForum.notifyDataSetChanged();
        atualizarEstadoVazioHome();
    }

    private boolean pacoteCorrespondeBusca(PacoteIntercambio pacote, String busca) {
        if (pacote == null) return false;

        String titulo = textoSeguro(pacote.getTitulo());
        String pais = textoSeguro(pacote.getPais());
        String cidade = textoSeguro(pacote.getCidade());
        String idioma = textoSeguro(pacote.getIdioma());
        String agencia = textoSeguro(pacote.getAgenciaNome());
        String tipo = textoSeguro(pacote.getTipoPrograma());

        return titulo.contains(busca)
                || pais.contains(busca)
                || cidade.contains(busca)
                || idioma.contains(busca)
                || agencia.contains(busca)
                || tipo.contains(busca);
    }

    private void atualizarEstadoVazioHome() {
        boolean haBusca = textoBuscaAtual != null && !textoBuscaAtual.trim().isEmpty();

        boolean semFavoritosVisiveis = secaoFavoritosHome.getVisibility() != View.VISIBLE;
        boolean semPacotesVisiveis = secaoPacotesHome.getVisibility() != View.VISIBLE;
        boolean semForumVisiveis = secaoForumHome.getVisibility() != View.VISIBLE;

        boolean mostrarVazio = haBusca && semFavoritosVisiveis && semPacotesVisiveis && semForumVisiveis;

        containerVazioHome.setVisibility(mostrarVazio ? View.VISIBLE : View.GONE);

        if (!mostrarVazio) {
            return;
        }

        textoTituloVazioHome.setText(AppSettingsUtils.traduzir(this, "Nenhum resultado encontrado"));
        textoDescricaoVazioHome.setText(AppSettingsUtils.traduzir(
                this,
                "Tente buscar por outro pacote, destino, agencia ou tema do forum"
        ));
    }

    private boolean destinoCorrespondeBusca(Destino destino, String busca) {
        if (destino == null) return false;

        String nome = textoSeguro(destino.getNome());
        String pais = textoSeguro(destino.getPais());
        String idioma = textoSeguro(destino.getIdioma());
        String continente = textoSeguro(destino.getContinente());

        return nome.contains(busca)
                || pais.contains(busca)
                || idioma.contains(busca)
                || continente.contains(busca);
    }

    private boolean postCorrespondeBusca(PostForum post, String busca) {
        if (post == null) return false;

        String autor = textoSeguro(post.getAutorNome());
        String titulo = textoSeguro(post.getTitulo());
        String mensagem = textoSeguro(post.getMensagem());

        return autor.contains(busca)
                || titulo.contains(busca)
                || mensagem.contains(busca);
    }

    private void atualizarSecoesHome(boolean buscaVazia) {
        if (!sessionManager.estaLogado() || todosFavoritosHome.isEmpty()) {
            secaoFavoritosHome.setVisibility(View.GONE);
        } else {
            secaoFavoritosHome.setVisibility(favoritosHome.isEmpty() && !buscaVazia ? View.GONE : View.VISIBLE);

            if (favoritosHome.isEmpty() && !buscaVazia) {
                textoResumoFavoritosHome.setText(AppSettingsUtils.traduzir(this, "Nenhum favorito encontrado"));
            } else {
                textoResumoFavoritosHome.setText(AppSettingsUtils.traduzirFormatado(
                        this,
                        favoritosHome.size() == 1 ? "1 destino salvo por voce" : "%d destinos salvos por voce",
                        favoritosHome.size() == 1 ? "1 destination saved by you" : "%d destinations saved by you",
                        favoritosHome.size() == 1 ? "1 destino guardado por ti" : "%d destinos guardados por ti",
                        favoritosHome.size()
                ));
            }
        }

        secaoPacotesHome.setVisibility(pacotesHome.isEmpty() ? View.GONE : View.VISIBLE);
        secaoForumHome.setVisibility(postsHome.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }

    private String textoSeguro(String valor) {
        return InputSecurityUtils.sanitizeUserText(
                valor != null ? valor.toLowerCase(java.util.Locale.ROOT) : ""
        );
    }

    @Override
    protected void onStart() {
        super.onStart();
        aplicarModoImersivo();

        if (autoSlideRunnable != null && carrossel != null
                && carrossel.getAdapter() != null
                && carrossel.getAdapter().getItemCount() > 1) {
            handler.postDelayed(autoSlideRunnable, AUTO_SLIDE_DELAY_MS);
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        carregarPacotesHomeBase();
        carregarForumHomeBase();
        carregarFavoritosHomeBase();
        aplicarBuscaHome();
        carregarDadosApiHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (autoSlideRunnable != null) {
            handler.removeCallbacks(autoSlideRunnable);
        }
    }
}
