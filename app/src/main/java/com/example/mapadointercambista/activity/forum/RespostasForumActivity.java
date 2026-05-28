package com.example.mapadointercambista.activity.forum;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mapadointercambista.R;
import com.example.mapadointercambista.adapter.forum.RespostaForumAdapter;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.dto.response.RespostaResponseDto;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.forum.RespostaForum;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppNotificationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.AvatarUtils;
import com.example.mapadointercambista.util.ForumApiMapper;
import com.example.mapadointercambista.util.ForumLimits;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.InteractionRateLimiter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RespostasForumActivity extends AppCompatActivity {

    private RecyclerView listaRespostas;
    private ForumStorage forumStorage;
    private SessionManager sessionManager;
    private PostForum postAtual;

    private ShapeableImageView fotoPerfilPostOriginal;
    private ShapeableImageView iconeAvatarResponder;

    private TextView nome;
    private TextView tempo;
    private TextView tituloPostOriginal;
    private TextView mensagem;
    private TextView textoLikes;
    private TextView textoDislikes;
    private TextView textoRespostas;
    private TextView textoResponder;

    private LinearLayout botaoLikePostOriginal;
    private LinearLayout botaoDislikePostOriginal;

    private ImageView botaoOpcoesPostOriginal;
    private ImageView iconeLikePostOriginal;
    private ImageView iconeDislikePostOriginal;

    private TextView textoBadgeVocePostOriginal;
    private TextView textoVazioRespostas;

    private RespostaForumAdapter adapter;
    private final List<RespostaForum> respostasExibidas = new ArrayList<>();

    private int ultimoHashPost = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_respostas_forum);

        aplicarModoImersivo();

        forumStorage = new ForumStorage(this);
        sessionManager = new SessionManager(this);

        inicializarViews();
        inicializarPost();

        if (postAtual == null) {
            Toast.makeText(this, "Publicação não encontrada.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        sincronizarAutorLogadoNoStorage();
        sincronizarPostAtual();
        configurarLista();
        configurarCaixaResponder();
        configurarAcoesPostOriginal();
        aplicarMicrointeracoesRespostas();
        preencherPostOriginal();
        carregarRespostas();

        ultimoHashPost = calcularHashPostAtual();

        findViewById(R.id.botaoResponderAcao).setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirTelaNovaResposta();
        });

        findViewById(R.id.cardResponder).setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirTelaNovaResposta();
        });

        findViewById(R.id.botaoVoltarRespostas).setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_forum);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();

        sincronizarAutorLogadoNoStorage();
        sincronizarPostAtual();
        configurarCaixaResponder();
        configurarAcoesPostOriginal();
        preencherPostOriginal();
        carregarRespostas();

        ultimoHashPost = calcularHashPostAtual();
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
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    private void inicializarViews() {
        fotoPerfilPostOriginal = findViewById(R.id.fotoPerfilPostOriginal);
        iconeAvatarResponder = findViewById(R.id.iconeAvatarResponder);

        nome = findViewById(R.id.nomeUsuarioPostOriginal);
        tempo = findViewById(R.id.tempoPostOriginal);
        tituloPostOriginal = findViewById(R.id.tituloPostOriginal);
        mensagem = findViewById(R.id.mensagemPostOriginal);

        textoLikes = findViewById(R.id.textoLikesPostOriginal);
        textoDislikes = findViewById(R.id.textoDislikesPostOriginal);
        textoRespostas = findViewById(R.id.textoQuantidadeRespostasPostOriginal);
        textoResponder = findViewById(R.id.textoResponderBloqueado);

        botaoLikePostOriginal = findViewById(R.id.botaoLikePostOriginal);
        botaoDislikePostOriginal = findViewById(R.id.botaoDislikePostOriginal);
        botaoOpcoesPostOriginal = findViewById(R.id.botaoOpcoesPostOriginal);

        iconeLikePostOriginal = findViewById(R.id.iconeLikePostOriginal);
        iconeDislikePostOriginal = findViewById(R.id.iconeDislikePostOriginal);

        textoBadgeVocePostOriginal = findViewById(R.id.textoBadgeVocePostOriginal);
        listaRespostas = findViewById(R.id.listaRespostas);
        textoVazioRespostas = findViewById(R.id.textoVazioRespostas);
    }

    private void inicializarPost() {
        PostForum postRecebido = (PostForum) getIntent().getSerializableExtra("postSelecionado");

        if (postRecebido != null && postRecebido.getId() != null) {
            postAtual = forumStorage.buscarPostPorId(postRecebido.getId());

            if (postAtual == null) {
                postAtual = postRecebido;
                garantirPostAtualNoStorage();
            }
        }
    }

    private void configurarLista() {
        listaRespostas.setLayoutManager(new LinearLayoutManager(this));
        listaRespostas.setHasFixedSize(false);
        listaRespostas.setNestedScrollingEnabled(false);
        listaRespostas.setItemViewCacheSize(12);
        listaRespostas.setItemAnimator(null);

        adapter = new RespostaForumAdapter(
                this,
                postAtual.getId(),
                respostasExibidas,
                sessionManager.estaLogado(),
                () -> {
                    sincronizarPostAtual();
                    preencherPostOriginal();
                    atualizarEstadoVazioRespostas();
                }
        );

        listaRespostas.setAdapter(adapter);
    }

    private void sincronizarPostAtual() {
        if (postAtual == null || postAtual.getId() == null) {
            return;
        }

        PostForum recarregado = forumStorage.buscarPostPorId(postAtual.getId());

        if (recarregado != null) {
            postAtual = recarregado;
        }
    }

    private void abrirTelaNovaResposta() {
        if (!sessionManager.estaLogado()) {
            Toast.makeText(this, "Entre em uma conta para responder.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (postAtual == null || postAtual.getId() == null) {
            Toast.makeText(this, "Post não encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, NovaRespostaActivity.class);
        intent.putExtra(NovaRespostaActivity.EXTRA_POST_ID, postAtual.getId());
        intent.putExtra(NovaRespostaActivity.EXTRA_POST_API, postAtualEhDaApi());
        intent.putExtra(NovaRespostaActivity.EXTRA_POST_OBJ, postAtual);

        startActivity(intent);
    }

    private boolean postAtualEhDaApi() {
        if (postAtual == null || postAtual.getId() == null) {
            return false;
        }

        if (!sessionManager.estaLogado() || !sessionManager.isModoApi()) {
            return false;
        }

        String autorIdentificador = postAtual.getAutorEmail();

        return autorIdentificador != null
                && !autorIdentificador.trim().isEmpty()
                && !autorIdentificador.contains("@");
    }

    private void curtirPostOriginalApi() {
        ApiClient.getApiService(this)
                .curtirForum(postAtual.getId())
                .enqueue(new Callback<ForumResponseDto>() {
                    @Override
                    public void onResponse(Call<ForumResponseDto> call,
                                           Response<ForumResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(RespostasForumActivity.this, "Não foi possível curtir agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        PostForum atualizado = ForumApiMapper.mapearForum(response.body());
                        if (atualizado == null) {
                            Toast.makeText(RespostasForumActivity.this, "Resposta inválida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        aplicarEstadoLocalAposReacaoPost(atualizado, true);
                        salvarPostAtualizado(atualizado);
                        recarregarPostAtual();
                    }

                    @Override
                    public void onFailure(Call<ForumResponseDto> call, Throwable t) {
                        Toast.makeText(RespostasForumActivity.this, "Falha ao sincronizar curtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void descurtirPostOriginalApi() {
        ApiClient.getApiService(this)
                .descurtirForum(postAtual.getId())
                .enqueue(new Callback<ForumResponseDto>() {
                    @Override
                    public void onResponse(Call<ForumResponseDto> call,
                                           Response<ForumResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(RespostasForumActivity.this, "Não foi possível descurtir agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        PostForum atualizado = ForumApiMapper.mapearForum(response.body());
                        if (atualizado == null) {
                            Toast.makeText(RespostasForumActivity.this, "Resposta inválida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        aplicarEstadoLocalAposReacaoPost(atualizado, false);
                        salvarPostAtualizado(atualizado);
                        recarregarPostAtual();
                    }

                    @Override
                    public void onFailure(Call<ForumResponseDto> call, Throwable t) {
                        Toast.makeText(RespostasForumActivity.this, "Falha ao sincronizar descurtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void aplicarEstadoLocalAposReacaoPost(PostForum atualizado, boolean like) {
        atualizado.setRespostas(postAtual.getRespostas());
        atualizado.setQuantidadeRespostasServidor(postAtual.getQuantidadeRespostas());
        atualizado.setAutorUsername(postAtual.getAutorUsername());
        atualizado.setAutorAgencia(postAtual.isAutorAgencia());

        ArrayList<String> likes = new ArrayList<>(postAtual.getUsuariosLike() != null ? postAtual.getUsuariosLike() : new ArrayList<>());
        ArrayList<String> dislikes = new ArrayList<>(postAtual.getUsuariosDislike() != null ? postAtual.getUsuariosDislike() : new ArrayList<>());

        alternarReacaoLocal(likes, dislikes, sessionManager.getEmailUsuario(), like);

        atualizado.setUsuariosLike(likes);
        atualizado.setUsuariosDislike(dislikes);
    }

    private void salvarPostAtualizado(PostForum atualizado) {
        List<PostForum> posts = forumStorage.carregarPosts();
        boolean encontrou = false;

        for (int i = 0; i < posts.size(); i++) {
            PostForum post = posts.get(i);
            if (post != null && atualizado.getId().equals(post.getId())) {
                posts.set(i, atualizado);
                encontrou = true;
                break;
            }
        }

        if (!encontrou) {
            posts.add(0, atualizado);
        }

        forumStorage.salvarPosts(posts);
        postAtual = atualizado;
    }


    private void alternarReacaoLocal(List<String> likes,
                                     List<String> dislikes,
                                     String email,
                                     boolean like) {
        if (likes == null || dislikes == null || email == null || email.trim().isEmpty()) {
            return;
        }

        String emailNormalizado = email.trim().toLowerCase(java.util.Locale.ROOT);

        if (like) {
            if (likes.contains(emailNormalizado)) {
                likes.remove(emailNormalizado);
            } else {
                likes.add(emailNormalizado);
                dislikes.remove(emailNormalizado);
            }
            return;
        }

        if (dislikes.contains(emailNormalizado)) {
            dislikes.remove(emailNormalizado);
        } else {
            dislikes.add(emailNormalizado);
            likes.remove(emailNormalizado);
        }
    }

    private void configurarCaixaResponder() {
        if (sessionManager.estaLogado()) {
            textoResponder.setText(AppSettingsUtils.traduzir(
                    this,
                    "Escreva uma resposta para esta conversa"
            ));

            String fotoUsuario = sessionManager.getFotoUsuario();
            iconeAvatarResponder.setImageTintList(null);

            if (fotoUsuario != null && !fotoUsuario.trim().isEmpty()) {
                Glide.with(this)
                        .load(Uri.parse(fotoUsuario))
                        .placeholder(R.drawable.ic_user)
                        .error(R.drawable.ic_user)
                        .circleCrop()
                        .into(iconeAvatarResponder);
            } else {
                Bitmap avatar = AvatarUtils.criarAvatarComInicial(
                        this,
                        sessionManager.getNomeUsuario(),
                        72
                );
                iconeAvatarResponder.setImageBitmap(avatar);
            }
        } else {
            textoResponder.setText(AppSettingsUtils.traduzir(
                    this,
                    "Entre em sua conta para participar da conversa"
            ));
            iconeAvatarResponder.setImageResource(R.drawable.ic_user);
            iconeAvatarResponder.setImageTintList(
                    ContextCompat.getColorStateList(this, android.R.color.white)
            );
        }
    }

    private void configurarAcoesPostOriginal() {
        botaoLikePostOriginal.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para curtir publicações.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (postAtual == null || postAtual.getId() == null || !v.isEnabled()) {
                return;
            }

            if (!reacaoPostOriginalPermitida()) {
                return;
            }

            v.setEnabled(false);
            AnimationUtils.playBounce(botaoLikePostOriginal);

            if (postAtualEhDaApi()) {
                curtirPostOriginalApi();
            } else {
                boolean sucesso = forumStorage.toggleLikePost(postAtual.getId(), sessionManager.getEmailUsuario());
                if (sucesso) {
                    recarregarPostAtual();
                }
            }

            v.postDelayed(() -> v.setEnabled(true), 250);
        });

        botaoDislikePostOriginal.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para interagir com publicações.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (postAtual == null || postAtual.getId() == null || !v.isEnabled()) {
                return;
            }

            if (!reacaoPostOriginalPermitida()) {
                return;
            }

            v.setEnabled(false);
            AnimationUtils.playBounce(botaoDislikePostOriginal);

            if (postAtualEhDaApi()) {
                descurtirPostOriginalApi();
            } else {
                boolean sucesso = forumStorage.toggleDislikePost(postAtual.getId(), sessionManager.getEmailUsuario());
                if (sucesso) {
                    recarregarPostAtual();
                }
            }

            v.postDelayed(() -> v.setEnabled(true), 250);
        });

        boolean ehAutor = postAtual != null && autorEhUsuarioLogado(postAtual.getAutorEmail());

        botaoOpcoesPostOriginal.setVisibility(ehAutor ? View.VISIBLE : View.GONE);

        botaoOpcoesPostOriginal.setOnClickListener(v -> {
            if (postAtual == null) {
                return;
            }

            PopupMenu popupMenu = new PopupMenu(this, v);
            popupMenu.getMenu().add("Editar");
            popupMenu.getMenu().add("Excluir");

            popupMenu.setOnMenuItemClickListener(item -> {
                String titulo = item.getTitle().toString();

                if ("Editar".equals(titulo)) {
                    abrirDialogEditarPostOriginal();
                    return true;
                }

                if ("Excluir".equals(titulo)) {
                    confirmarExclusaoPostOriginal();
                    return true;
                }

                return false;
            });

            popupMenu.show();
        });
    }

    private boolean autorEhUsuarioLogado(String identificadorAutor) {
        if (!sessionManager.estaLogado() || identificadorAutor == null) {
            return false;
        }

        String autor = identificadorAutor.trim();
        String email = sessionManager.getEmailUsuario();
        String username = sessionManager.getUsernameAutorForum();

        boolean mesmoEmail = email != null && autor.equalsIgnoreCase(email.trim());
        boolean mesmoUsername = username != null && autor.equalsIgnoreCase(username.trim());

        return mesmoEmail || mesmoUsername;
    }

    private boolean reacaoPostOriginalPermitida() {
        String chave = "post_original:"
                + normalizarIdentidade(sessionManager.getEmailUsuario())
                + ":"
                + textoSeguro(postAtual != null ? postAtual.getId() : "", "");

        if (InteractionRateLimiter.podeExecutar(chave)) {
            return true;
        }

        Toast.makeText(this, "Aguarde um instante antes de reagir novamente.", Toast.LENGTH_SHORT).show();
        return false;
    }

    private String normalizarIdentidade(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private void atualizarEstadoVisualPostOriginal() {
        if (postAtual == null) {
            return;
        }

        if (!sessionManager.estaLogado() || sessionManager.getEmailUsuario() == null) {
            iconeLikePostOriginal.setAlpha(1f);
            iconeDislikePostOriginal.setAlpha(1f);
            textoLikes.setAlpha(1f);
            textoDislikes.setAlpha(1f);

            iconeLikePostOriginal.setColorFilter(ContextCompat.getColor(this, R.color.green_like));
            iconeDislikePostOriginal.setColorFilter(ContextCompat.getColor(this, R.color.red_dislike));
            return;
        }

        boolean curtiu = postAtual.usuarioCurtiu(sessionManager.getEmailUsuario());
        boolean descurtiu = postAtual.usuarioDescurtiu(sessionManager.getEmailUsuario());

        iconeLikePostOriginal.setAlpha(curtiu ? 1f : 0.60f);
        textoLikes.setAlpha(curtiu ? 1f : 0.80f);

        iconeDislikePostOriginal.setAlpha(descurtiu ? 1f : 0.60f);
        textoDislikes.setAlpha(descurtiu ? 1f : 0.80f);

        iconeLikePostOriginal.setColorFilter(ContextCompat.getColor(
                this,
                curtiu ? R.color.green_like_active : R.color.green_like
        ));

        iconeDislikePostOriginal.setColorFilter(ContextCompat.getColor(
                this,
                descurtiu ? R.color.red_dislike_active : R.color.red_dislike
        ));
    }

    private void preencherPostOriginal() {
        if (postAtual == null) {
            return;
        }

        aplicarAvatar(fotoPerfilPostOriginal, postAtual.getAutorFotoUri(), postAtual.getAutorNome());

        boolean ehAutor = autorEhUsuarioLogado(postAtual.getAutorEmail());

        textoBadgeVocePostOriginal.setVisibility(ehAutor ? View.VISIBLE : View.GONE);

        nome.setText(textoSeguro(postAtual.getAutorNome(), AppSettingsUtils.traduzir(this, "Usuario")));
        tempo.setText("· " + postAtual.getTempoPostagem());
        tituloPostOriginal.setText(textoSeguro(postAtual.getTitulo(), AppSettingsUtils.traduzir(this, "Sem titulo")));
        mensagem.setText(textoSeguro(postAtual.getMensagem(), ""));
        textoLikes.setText(String.valueOf(postAtual.getLikes()));
        textoDislikes.setText(String.valueOf(postAtual.getDislikes()));
        textoRespostas.setText(AppSettingsUtils.traduzirFormatado(
                this,
                "%d respostas",
                "%d replies",
                "%d respuestas",
                postAtual.getQuantidadeRespostas()
        ));

        atualizarEstadoVisualPostOriginal();
    }

    private void aplicarMicrointeracoesRespostas() {
        View botaoVoltar = findViewById(R.id.botaoVoltarRespostas);
        View cardResponder = findViewById(R.id.cardResponder);
        View botaoResponderAcao = findViewById(R.id.botaoResponderAcao);

        AnimationUtils.applyPressAnimation(botaoVoltar);
        AnimationUtils.applyPressAnimation(botaoLikePostOriginal);
        AnimationUtils.applyPressAnimation(botaoDislikePostOriginal);
        AnimationUtils.applyPressAnimation(cardResponder);
        AnimationUtils.applyPressAnimation(botaoResponderAcao);

        if (botaoOpcoesPostOriginal != null) {
            AnimationUtils.applyPressAnimation(botaoOpcoesPostOriginal);
        }
    }

    private void carregarRespostas() {
        if (postAtual == null || postAtual.getId() == null) {
            return;
        }

        if (postAtualEhDaApi()) {
            carregarRespostasApi();
        } else {
            carregarRespostasLocais();
        }
    }

    private void carregarRespostasApi() {
        ApiClient.getApiService(this)
                .listarRespostasPorForum(postAtual.getId())
                .enqueue(new Callback<List<RespostaResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<RespostaResponseDto>> call,
                                           Response<List<RespostaResponseDto>> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            carregarRespostasLocais();
                            return;
                        }

                        List<RespostaForum> respostasApi = ForumApiMapper.mapearRespostas(response.body());
                        List<RespostaForum> respostasLocais = carregarRespostasLocaisDoStorage();
                        List<RespostaForum> respostasMescladas = mesclarRespostas(respostasApi, respostasLocais);

                        respostasExibidas.clear();
                        respostasExibidas.addAll(respostasMescladas);

                        postAtual.setRespostas(respostasMescladas);
                        postAtual.setQuantidadeRespostasServidor(respostasMescladas.size());

                        salvarRespostasNoStorage(respostasMescladas);
                        AppNotificationUtils.notificarNovaRespostaSeNecessario(
                                RespostasForumActivity.this,
                                postAtual,
                                respostasMescladas.size()
                        );
                        AppNotificationUtils.notificarInteracoesRespostasSeNecessario(
                                RespostasForumActivity.this,
                                postAtual,
                                respostasMescladas
                        );

                        adapter.notifyDataSetChanged();
                        atualizarEstadoVazioRespostas();
                        preencherPostOriginal();
                    }

                    @Override
                    public void onFailure(Call<List<RespostaResponseDto>> call, Throwable t) {
                        carregarRespostasLocais();
                    }
                });
    }

    private void carregarRespostasLocais() {
        sincronizarPostAtual();

        respostasExibidas.clear();

        if (postAtual != null && postAtual.getRespostas() != null) {
            respostasExibidas.addAll(postAtual.getRespostas());
        }

        AppNotificationUtils.notificarInteracoesRespostasSeNecessario(this, postAtual, respostasExibidas);
        adapter.notifyDataSetChanged();
        atualizarEstadoVazioRespostas();
        preencherPostOriginal();
    }

    private List<RespostaForum> carregarRespostasLocaisDoStorage() {
        List<RespostaForum> respostasLocais = new ArrayList<>();

        if (postAtual == null || postAtual.getId() == null) {
            return respostasLocais;
        }

        PostForum local = forumStorage.buscarPostPorId(postAtual.getId());

        if (local != null && local.getRespostas() != null) {
            respostasLocais.addAll(local.getRespostas());
        }

        return respostasLocais;
    }

    private List<RespostaForum> mesclarRespostas(List<RespostaForum> respostasApi,
                                                 List<RespostaForum> respostasLocais) {
        Map<String, RespostaForum> respostasApiPorId = new LinkedHashMap<>();
        List<RespostaForum> resultado = new ArrayList<>();
        Set<String> idsAdicionados = new HashSet<>();

        if (respostasApi != null) {
            for (RespostaForum resposta : respostasApi) {
                if (resposta == null || isBlank(resposta.getId())) {
                    continue;
                }

                respostasApiPorId.put(resposta.getId(), resposta);
            }
        }

        if (respostasLocais != null) {
            for (RespostaForum respostaLocal : respostasLocais) {
                if (respostaLocal == null || isBlank(respostaLocal.getId())) {
                    continue;
                }

                RespostaForum respostaApi = respostasApiPorId.get(respostaLocal.getId());

                if (respostaApi != null) {
                    mesclarEstadoLocalNaRespostaApi(respostaApi, respostaLocal);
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

    private void mesclarEstadoLocalNaRespostaApi(RespostaForum respostaApi,
                                                 RespostaForum respostaLocal) {
        if (respostaApi == null || respostaLocal == null) {
            return;
        }

        respostaApi.setNivel(respostaLocal.getNivel());
        respostaApi.setVisivel(respostaLocal.isVisivel());
        respostaApi.setTemRespostas(respostaLocal.isTemRespostas());

        boolean temReacaoLocal = (respostaLocal.getUsuariosLike() != null && !respostaLocal.getUsuariosLike().isEmpty())
                || (respostaLocal.getUsuariosDislike() != null && !respostaLocal.getUsuariosDislike().isEmpty());

        if (temReacaoLocal) {
            respostaApi.setUsuariosLike(respostaLocal.getUsuariosLike());
            respostaApi.setUsuariosDislike(respostaLocal.getUsuariosDislike());
            respostaApi.setLikesServidor(respostaLocal.getLikes());
            respostaApi.setDislikesServidor(respostaLocal.getDislikes());
        }
    }

    private void salvarRespostasNoStorage(List<RespostaForum> respostas) {
        if (postAtual == null || postAtual.getId() == null) {
            return;
        }

        List<PostForum> posts = forumStorage.carregarPosts();
        boolean encontrou = false;

        for (PostForum post : posts) {
            if (post == null || post.getId() == null) {
                continue;
            }

            if (post.getId().equals(postAtual.getId())) {
                post.setRespostas(respostas);
                post.setQuantidadeRespostasServidor(respostas != null ? respostas.size() : 0);
                encontrou = true;
                break;
            }
        }

        if (!encontrou) {
            postAtual.setRespostas(respostas);
            postAtual.setQuantidadeRespostasServidor(respostas != null ? respostas.size() : 0);
            posts.add(0, postAtual);
        }

        forumStorage.salvarPosts(posts);
        sincronizarPostAtual();
    }

    private void garantirPostAtualNoStorage() {
        if (postAtual == null || postAtual.getId() == null) {
            return;
        }

        if (forumStorage.buscarPostPorId(postAtual.getId()) != null) {
            return;
        }

        forumStorage.adicionarPost(postAtual);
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

    private void atualizarEstadoVazioRespostas() {
        boolean vazio = respostasExibidas.isEmpty();

        if (textoVazioRespostas != null) {
            textoVazioRespostas.setVisibility(vazio ? View.VISIBLE : View.GONE);
        }

        if (listaRespostas != null) {
            listaRespostas.setVisibility(vazio ? View.GONE : View.VISIBLE);
        }
    }

    private void abrirDialogEditarPostOriginal() {
        if (postAtual == null) {
            return;
        }

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dpToPxInt(16), dpToPxInt(12), dpToPxInt(16), dpToPxInt(8));

        EditText inputTitulo = new EditText(this);
        inputTitulo.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        inputTitulo.setSingleLine(false);
        inputTitulo.setHint("Título");
        inputTitulo.setText(textoSeguro(postAtual.getTitulo(), ""));
        inputTitulo.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(ForumLimits.MAX_TITULO_POST)
        });

        EditText inputMensagem = new EditText(this);
        inputMensagem.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        inputMensagem.setHint("Mensagem");
        inputMensagem.setText(textoSeguro(postAtual.getMensagem(), ""));
        inputMensagem.setMinLines(4);
        inputMensagem.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(ForumLimits.MAX_TEXTO_POST)
        });

        container.addView(inputTitulo);
        container.addView(inputMensagem);

        new AlertDialog.Builder(this)
                .setTitle("Editar post")
                .setView(container)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String novoTitulo = InputSecurityUtils.sanitizeUserText(inputTitulo.getText().toString());
                    String novaMensagem = InputSecurityUtils.sanitizeUserText(inputMensagem.getText().toString());

                    if (InputSecurityUtils.isNullOrBlank(novoTitulo)) {
                        Toast.makeText(this, "Digite um título.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.isNullOrBlank(novaMensagem)) {
                        Toast.makeText(this, "Digite uma mensagem.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (novoTitulo.length() < 3) {
                        Toast.makeText(this, "Digite um título mais completo.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (novaMensagem.length() < 5) {
                        Toast.makeText(this, "Digite uma mensagem mais completa.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.exceedsMaxLength(novoTitulo, ForumLimits.MAX_TITULO_POST)) {
                        Toast.makeText(this, "Título muito longo.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.exceedsMaxLength(novaMensagem, ForumLimits.MAX_TEXTO_POST)) {
                        Toast.makeText(this, "Mensagem muito longa.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.containsSuspiciousPattern(novoTitulo)
                            || InputSecurityUtils.containsSuspiciousPattern(novaMensagem)) {
                        Toast.makeText(this, "Conteúdo inválido detectado.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean sucesso = forumStorage.editarPost(
                            postAtual.getId(),
                            novoTitulo,
                            novaMensagem,
                            postAtual.getImagemUri()
                    );

                    if (sucesso) {
                        recarregarPostAtual();
                        Toast.makeText(this, "Post editado com sucesso.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Não foi possível editar o post.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void confirmarExclusaoPostOriginal() {
        if (postAtual == null) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Excluir post")
                .setMessage("Tem certeza que deseja excluir esta publicação?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (postAtualEhDaApi()) {
                        excluirPostOriginalApi();
                    } else {
                        excluirPostOriginalLocal();
                    }
                })
                .show();
    }

    private void excluirPostOriginalApi() {
        ApiClient.getApiService(this)
                .deletarForum(postAtual.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (!response.isSuccessful()) {
                            Toast.makeText(RespostasForumActivity.this, "Não foi possível excluir na API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        excluirPostOriginalLocal();
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(RespostasForumActivity.this, "Falha ao sincronizar exclusão.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void excluirPostOriginalLocal() {
        boolean sucesso = forumStorage.excluirPost(postAtual.getId());

        if (sucesso) {
            Toast.makeText(this, "Post excluído com sucesso.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Não foi possível excluir o post.", Toast.LENGTH_SHORT).show();
        }
    }

    private void recarregarPostAtual() {
        sincronizarPostAtual();
        configurarAcoesPostOriginal();
        preencherPostOriginal();
        carregarRespostas();
        ultimoHashPost = calcularHashPostAtual();
    }

    private int calcularHashPostAtual() {
        if (postAtual == null) {
            return -1;
        }

        int hash = postAtual.getId() != null ? postAtual.getId().hashCode() : 0;
        hash = 31 * hash + postAtual.getLikes();
        hash = 31 * hash + postAtual.getDislikes();
        hash = 31 * hash + postAtual.getQuantidadeRespostas();
        hash = 31 * hash + (postAtual.getTitulo() != null ? postAtual.getTitulo().hashCode() : 0);
        hash = 31 * hash + (postAtual.getMensagem() != null ? postAtual.getMensagem().hashCode() : 0);

        return hash;
    }

    private void aplicarAvatar(ShapeableImageView imageView, String fotoUri, String nomeAutor) {
        imageView.setImageTintList(null);

        if (fotoUri != null && !fotoUri.trim().isEmpty()) {
            Glide.with(this)
                    .load(Uri.parse(fotoUri))
                    .placeholder(R.drawable.ic_user)
                    .error(R.drawable.ic_user)
                    .circleCrop()
                    .into(imageView);
        } else {
            Bitmap avatar = AvatarUtils.criarAvatarComInicial(this, nomeAutor, 72);
            imageView.setImageBitmap(avatar);
        }
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor);
        return texto.isEmpty() ? fallback : texto;
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private int dpToPxInt(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        );
    }
}
