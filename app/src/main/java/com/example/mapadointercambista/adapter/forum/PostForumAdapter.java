package com.example.mapadointercambista.adapter.forum;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.forum.RespostasForumActivity;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.AvatarImageUtils;
import com.example.mapadointercambista.util.ForumApiMapper;
import com.example.mapadointercambista.util.ForumReactionStorage;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.InteractionRateLimiter;
import com.example.mapadointercambista.util.PerfilPublicoNavigator;
import com.example.mapadointercambista.util.TransitionHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.google.android.material.imageview.ShapeableImageView;
import com.example.mapadointercambista.activity.forum.NovaPublicacaoActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PostForumAdapter extends RecyclerView.Adapter<PostForumAdapter.ViewHolder> {

    private final Context context;
    private final List<PostForum> lista;
    private final boolean modoCompleto;
    private final SessionManager sessionManager;
    private final ForumStorage forumStorage;
    private final ForumReactionStorage reactionStorage;
    private final LruCache<String, Bitmap> avatarCache = new LruCache<>(50);

    public PostForumAdapter(Context context, List<PostForum> lista, boolean modoCompleto) {
        this.context = context;
        this.lista = lista;
        this.modoCompleto = modoCompleto;
        this.sessionManager = new SessionManager(context);
        this.forumStorage = new ForumStorage(context);
        this.reactionStorage = new ForumReactionStorage(context);
        setHasStableIds(true);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView fotoPerfil;
        TextView usuario;
        TextView textoUsernamePost;
        TextView textoBadgeVocePost;
        TextView textoBadgeAgenciaPost;
        TextView textoTituloPost;
        TextView mensagem;
        TextView textoTempoPostagem;
        TextView textoLikes;
        TextView textoDislikes;
        TextView textoRespostas;
        LinearLayout botaoRespostas;
        LinearLayout botaoLikeContainer;
        LinearLayout botaoDislikeContainer;
        View botaoOpcoesPost;
        ImageView iconeLike;
        ImageView iconeDislike;

        FrameLayout containerImagemPost;
        ImageView imagemPost;

        public ViewHolder(View itemView) {
            super(itemView);
            fotoPerfil = itemView.findViewById(R.id.fotoPerfil);
            usuario = itemView.findViewById(R.id.nomeUsuario);
            textoUsernamePost = itemView.findViewById(R.id.textoUsernamePost);
            textoBadgeVocePost = itemView.findViewById(R.id.textoBadgeVocePost);
            textoBadgeAgenciaPost = itemView.findViewById(R.id.textoBadgeAgenciaPost);
            textoTituloPost = itemView.findViewById(R.id.textoTituloPost);
            mensagem = itemView.findViewById(R.id.textoMensagem);
            textoTempoPostagem = itemView.findViewById(R.id.textoTempoPostagem);
            textoLikes = itemView.findViewById(R.id.textoLikes);
            textoDislikes = itemView.findViewById(R.id.textoDislikes);
            textoRespostas = itemView.findViewById(R.id.textoRespostas);
            botaoRespostas = itemView.findViewById(R.id.botaoRespostas);
            botaoLikeContainer = itemView.findViewById(R.id.botaoLikeContainer);
            botaoDislikeContainer = itemView.findViewById(R.id.botaoDislikeContainer);
            botaoOpcoesPost = itemView.findViewById(R.id.botaoOpcoesPost);
            iconeLike = itemView.findViewById(R.id.iconeLike);
            iconeDislike = itemView.findViewById(R.id.iconeDislike);

            containerImagemPost = itemView.findViewById(R.id.containerImagemPost);
            imagemPost = itemView.findViewById(R.id.imagemPost);
        }
    }

    @Override
    public long getItemId(int position) {
        String id = lista.get(position).getId();
        return id != null ? id.hashCode() : position;
    }

    @NonNull
    @Override
    public PostForumAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_post_forum, parent, false);

        AnimationUtils.applyPressAnimation(view);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostForumAdapter.ViewHolder holder, int position) {
        PostForum post = lista.get(position);
        aplicarReacaoApiSalvaNoModelo(post);

        holder.usuario.setText(textoSeguro(post.getAutorNome(), AppSettingsUtils.traduzir(context, "Usuario")));
        aplicarUsernameAutor(holder.textoUsernamePost, post);
        holder.textoTituloPost.setText(textoSeguro(post.getTitulo(), AppSettingsUtils.traduzir(context, "Sem titulo")));
        holder.mensagem.setText(textoSeguro(post.getMensagem(), ""));
        holder.textoTempoPostagem.setText("· " + post.getTempoPostagem());
        holder.textoLikes.setText(String.valueOf(post.getLikes()));
        holder.textoDislikes.setText(String.valueOf(post.getDislikes()));
        holder.textoRespostas.setText(AppSettingsUtils.traduzirFormatado(
                context,
                "%d respostas",
                "%d replies",
                "%d respuestas",
                post.getQuantidadeRespostas()
        ));

        aplicarAvatar(holder.fotoPerfil, post.getAutorFotoUri(), post.getAutorNome());
        View.OnClickListener abrirPerfil = v -> PerfilPublicoNavigator.abrirPerfilIntercambista(
                context,
                post.getAutorEmail(),
                post.getAutorNome(),
                post.getAutorFotoUri()
        );

        holder.fotoPerfil.setOnClickListener(abrirPerfil);
        holder.usuario.setOnClickListener(abrirPerfil);
        holder.textoUsernamePost.setOnClickListener(abrirPerfil);
        holder.fotoPerfil.setClickable(true);
        holder.usuario.setClickable(true);
        holder.textoUsernamePost.setClickable(true);
        aplicarImagemPost(holder, post);

        boolean ehAutor = modoCompleto && autorEhUsuarioLogado(post);
        boolean ehAgencia = post.isAutorAgencia() || (ehAutor && sessionManager.isContaAgencia());

        holder.textoBadgeVocePost.setVisibility(ehAutor ? View.VISIBLE : View.GONE);
        holder.textoBadgeAgenciaPost.setVisibility(ehAgencia ? View.VISIBLE : View.GONE);
        holder.botaoOpcoesPost.setVisibility(ehAutor ? View.VISIBLE : View.GONE);
        holder.botaoOpcoesPost.setOnClickListener(v -> abrirMenuPost(v, post));

        if (!modoCompleto) {
            holder.textoTituloPost.setMaxLines(2);
            holder.mensagem.setMaxLines(2);
        } else {
            holder.textoTituloPost.setMaxLines(3);
            holder.mensagem.setMaxLines(Integer.MAX_VALUE);
        }

        atualizarEstadoVisualReacoes(holder, post);

        AnimationUtils.applyPressAnimation(holder.botaoLikeContainer);
        AnimationUtils.applyPressAnimation(holder.botaoDislikeContainer);
        AnimationUtils.applyPressAnimation(holder.botaoRespostas);

        if (holder.botaoOpcoesPost != null) {
            AnimationUtils.applyPressAnimation(holder.botaoOpcoesPost);
        }

        holder.botaoLikeContainer.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(context, "Entre em uma conta para interagir.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!v.isEnabled()) return;
            if (!reacaoPermitida("forum_post", post.getId())) {
                return;
            }

            v.setEnabled(false);

            AnimationUtils.playBounce(holder.botaoLikeContainer);

            if (deveUsarApi(post)) {
                if (bloquearReacaoApiPostSeNecessario(post, true)) {
                    v.setEnabled(true);
                    return;
                }

                curtirPostApi(post, holder);
            } else {
                alternarLikeLocal(post, holder);
            }

            v.postDelayed(() -> v.setEnabled(true), 250);
        });

        holder.botaoDislikeContainer.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(context, "Entre em uma conta para interagir.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!v.isEnabled()) return;
            if (!reacaoPermitida("forum_post", post.getId())) {
                return;
            }

            v.setEnabled(false);

            AnimationUtils.playBounce(holder.botaoDislikeContainer);

            if (deveUsarApi(post)) {
                if (bloquearReacaoApiPostSeNecessario(post, false)) {
                    v.setEnabled(true);
                    return;
                }

                descurtirPostApi(post, holder);
            } else {
                alternarDislikeLocal(post, holder);
            }

            v.postDelayed(() -> v.setEnabled(true), 250);
        });

        holder.botaoRespostas.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            Intent intent = new Intent(context, RespostasForumActivity.class);
            intent.putExtra("postSelecionado", post);
            context.startActivity(intent);
            if (context instanceof Activity) {
                TransitionHelper.slideForward((Activity) context);
            }
        });
    }

    private boolean autorEhUsuarioLogado(PostForum post) {
        if (!sessionManager.estaLogado() || post == null) {
            return false;
        }

        String emailAutor = textoSeguro(post.getAutorEmail(), "");
        String usernameAutor = textoSeguro(post.getAutorUsername(), "");

        if (usernameAutor.isEmpty() && !emailAutor.contains("@")) {
            usernameAutor = emailAutor;
        }

        String emailLogado = textoSeguro(sessionManager.getEmailUsuario(), "");
        String usernameLogado = textoSeguro(sessionManager.getUsernameAutorForum(), "");

        boolean mesmoEmail = !emailAutor.isEmpty()
                && !emailLogado.isEmpty()
                && emailAutor.equalsIgnoreCase(emailLogado);

        boolean mesmoUsername = !usernameAutor.isEmpty()
                && !usernameLogado.isEmpty()
                && normalizarUsername(usernameAutor).equals(normalizarUsername(usernameLogado));

        return mesmoEmail || mesmoUsername;
    }

    private void alternarLikeLocal(PostForum post, ViewHolder holder) {
        boolean sucesso = forumStorage.toggleLikePost(post.getId(), sessionManager.getEmailUsuario());
        if (sucesso) {
            atualizarItemComStorage(post.getId(), holder);
        }
    }

    private void alternarDislikeLocal(PostForum post, ViewHolder holder) {
        boolean sucesso = forumStorage.toggleDislikePost(post.getId(), sessionManager.getEmailUsuario());
        if (sucesso) {
            atualizarItemComStorage(post.getId(), holder);
        }
    }

    private void curtirPostApi(PostForum post, ViewHolder holder) {
        if (ForumReactionStorage.REACAO_LIKE.equals(getReacaoApiAtual(post))) {
            removerCurtidaPostApi(post, holder);
            return;
        }

        if (reactionStorage.getAjusteLikePost(getUsuarioReacaoKey(), post.getId()) < 0) {
            restaurarReacaoApiCompensada(post, holder, true);
            return;
        }

        ApiClient.getApiService(context)
                .curtirForum(post.getId())
                .enqueue(new Callback<ForumResponseDto>() {
                    @Override
                    public void onResponse(Call<ForumResponseDto> call,
                                           Response<ForumResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(context, "Não foi possível curtir agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        PostForum atualizado = ForumApiMapper.mapearForum(response.body());
                        if (atualizado == null) {
                            Toast.makeText(context, "Resposta inválida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        aplicarAjustesApiPendentes(atualizado);
                        reactionStorage.salvarReacaoPost(
                                getUsuarioReacaoKey(),
                                post.getId(),
                                ForumReactionStorage.REACAO_LIKE
                        );
                        aplicarEstadoLocalAposReacao(atualizado, post, true);

                        salvarEAtualizarItem(atualizado, holder);
                    }

                    @Override
                    public void onFailure(Call<ForumResponseDto> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar curtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void descurtirPostApi(PostForum post, ViewHolder holder) {
        if (ForumReactionStorage.REACAO_DISLIKE.equals(getReacaoApiAtual(post))) {
            removerDescurtidaPostApi(post, holder);
            return;
        }

        if (reactionStorage.getAjusteDislikePost(getUsuarioReacaoKey(), post.getId()) < 0) {
            restaurarReacaoApiCompensada(post, holder, false);
            return;
        }

        ApiClient.getApiService(context)
                .descurtirForum(post.getId())
                .enqueue(new Callback<ForumResponseDto>() {
                    @Override
                    public void onResponse(Call<ForumResponseDto> call,
                                           Response<ForumResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(context, "Não foi possível descurtir agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        PostForum atualizado = ForumApiMapper.mapearForum(response.body());
                        if (atualizado == null) {
                            Toast.makeText(context, "Resposta inválida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        aplicarAjustesApiPendentes(atualizado);
                        reactionStorage.salvarReacaoPost(
                                getUsuarioReacaoKey(),
                                post.getId(),
                                ForumReactionStorage.REACAO_DISLIKE
                        );

                        aplicarEstadoLocalAposReacao(atualizado, post, false);
                        salvarEAtualizarItem(atualizado, holder);
                    }

                    @Override
                    public void onFailure(Call<ForumResponseDto> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar descurtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void removerCurtidaPostApi(PostForum post, ViewHolder holder) {
        ApiClient.getApiService(context)
                .removerCurtidaForum(post.getId())
                .enqueue(new Callback<ForumResponseDto>() {
                    @Override
                    public void onResponse(Call<ForumResponseDto> call,
                                           Response<ForumResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            if (response.code() == 409) {
                                aplicarRemocaoApiCompensada(post, holder, true);
                                return;
                            }

                            Toast.makeText(context, "Nao foi possivel remover a curtida agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        PostForum atualizado = ForumApiMapper.mapearForum(response.body());
                        if (atualizado == null) {
                            Toast.makeText(context, "Resposta invalida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        reactionStorage.salvarAjusteLikePost(getUsuarioReacaoKey(), post.getId(), 0);
                        aplicarAjustesApiPendentes(atualizado);
                        reactionStorage.salvarReacaoPost(
                                getUsuarioReacaoKey(),
                                post.getId(),
                                ForumReactionStorage.REACAO_NENHUMA
                        );
                        aplicarEstadoLocalAposRemoverReacao(atualizado, post, true);
                        salvarEAtualizarItem(atualizado, holder);
                    }

                    @Override
                    public void onFailure(Call<ForumResponseDto> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar remocao da curtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void removerDescurtidaPostApi(PostForum post, ViewHolder holder) {
        ApiClient.getApiService(context)
                .removerDescurtidaForum(post.getId())
                .enqueue(new Callback<ForumResponseDto>() {
                    @Override
                    public void onResponse(Call<ForumResponseDto> call,
                                           Response<ForumResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            if (response.code() == 409) {
                                aplicarRemocaoApiCompensada(post, holder, false);
                                return;
                            }

                            Toast.makeText(context, "Nao foi possivel remover a descurtida agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        PostForum atualizado = ForumApiMapper.mapearForum(response.body());
                        if (atualizado == null) {
                            Toast.makeText(context, "Resposta invalida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        reactionStorage.salvarAjusteDislikePost(getUsuarioReacaoKey(), post.getId(), 0);
                        aplicarAjustesApiPendentes(atualizado);
                        reactionStorage.salvarReacaoPost(
                                getUsuarioReacaoKey(),
                                post.getId(),
                                ForumReactionStorage.REACAO_NENHUMA
                        );
                        aplicarEstadoLocalAposRemoverReacao(atualizado, post, false);
                        salvarEAtualizarItem(atualizado, holder);
                    }

                    @Override
                    public void onFailure(Call<ForumResponseDto> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar remocao da descurtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void aplicarRemocaoApiCompensada(PostForum post, ViewHolder holder, boolean likeRemovido) {
        if (post == null || post.getId() == null) {
            return;
        }

        String usuarioKey = getUsuarioReacaoKey();
        reactionStorage.salvarReacaoPost(usuarioKey, post.getId(), ForumReactionStorage.REACAO_NENHUMA);

        if (likeRemovido) {
            reactionStorage.salvarAjusteLikePost(usuarioKey, post.getId(), -1);
            removerUsuarioDaLista(post.getUsuariosLike());
            post.setLikesServidor(Math.max(post.getLikes() - 1, 0));
        } else {
            reactionStorage.salvarAjusteDislikePost(usuarioKey, post.getId(), -1);
            removerUsuarioDaLista(post.getUsuariosDislike());
            post.setDislikesServidor(Math.max(post.getDislikes() - 1, 0));
        }

        salvarEAtualizarItem(post, holder);
    }

    private void restaurarReacaoApiCompensada(PostForum post, ViewHolder holder, boolean like) {
        if (post == null || post.getId() == null) {
            return;
        }

        String usuarioKey = getUsuarioReacaoKey();
        reactionStorage.salvarReacaoPost(
                usuarioKey,
                post.getId(),
                like ? ForumReactionStorage.REACAO_LIKE : ForumReactionStorage.REACAO_DISLIKE
        );

        if (like) {
            reactionStorage.salvarAjusteLikePost(usuarioKey, post.getId(), 0);
            adicionarUsuarioNaLista(post.getUsuariosLike());
            removerUsuarioDaLista(post.getUsuariosDislike());
            post.setLikesServidor(post.getLikes() + 1);
        } else {
            reactionStorage.salvarAjusteDislikePost(usuarioKey, post.getId(), 0);
            adicionarUsuarioNaLista(post.getUsuariosDislike());
            removerUsuarioDaLista(post.getUsuariosLike());
            post.setDislikesServidor(post.getDislikes() + 1);
        }

        salvarEAtualizarItem(post, holder);
    }

    private void aplicarAjustesApiPendentes(PostForum post) {
        if (post == null || post.getId() == null) {
            return;
        }

        String usuarioKey = getUsuarioReacaoKey();
        int ajusteLikes = reactionStorage.getAjusteLikePost(usuarioKey, post.getId());
        int ajusteDislikes = reactionStorage.getAjusteDislikePost(usuarioKey, post.getId());

        if (ajusteLikes != 0) {
            post.setLikesServidor(Math.max(post.getLikes() + ajusteLikes, 0));
        }

        if (ajusteDislikes != 0) {
            post.setDislikesServidor(Math.max(post.getDislikes() + ajusteDislikes, 0));
        }
    }

    private void adicionarUsuarioNaLista(List<String> usuarios) {
        if (usuarios == null) {
            return;
        }

        String email = normalizarEmail(sessionManager.getEmailUsuario());
        if (!email.isEmpty() && !usuarios.contains(email)) {
            usuarios.add(email);
        }
    }

    private void removerUsuarioDaLista(List<String> usuarios) {
        if (usuarios == null) {
            return;
        }

        usuarios.remove(normalizarEmail(sessionManager.getEmailUsuario()));
    }

    private void aplicarEstadoLocalAposReacao(PostForum atualizado, PostForum anterior, boolean like) {
        atualizado.setRespostas(anterior.getRespostas());
        atualizado.setQuantidadeRespostasServidor(anterior.getQuantidadeRespostas());
        atualizado.setAutorUsername(anterior.getAutorUsername());
        atualizado.setAutorAgencia(anterior.isAutorAgencia());

        ArrayList<String> likes = new ArrayList<>(anterior.getUsuariosLike() != null ? anterior.getUsuariosLike() : new ArrayList<>());
        ArrayList<String> dislikes = new ArrayList<>(anterior.getUsuariosDislike() != null ? anterior.getUsuariosDislike() : new ArrayList<>());

        alternarReacaoLocal(likes, dislikes, sessionManager.getEmailUsuario(), like);

        atualizado.setUsuariosLike(likes);
        atualizado.setUsuariosDislike(dislikes);
    }

    private void aplicarEstadoLocalAposRemoverReacao(PostForum atualizado,
                                                     PostForum anterior,
                                                     boolean likeRemovido) {
        atualizado.setRespostas(anterior.getRespostas());
        atualizado.setQuantidadeRespostasServidor(anterior.getQuantidadeRespostas());
        atualizado.setAutorUsername(anterior.getAutorUsername());
        atualizado.setAutorAgencia(anterior.isAutorAgencia());

        ArrayList<String> likes = new ArrayList<>(
                anterior.getUsuariosLike() != null ? anterior.getUsuariosLike() : new ArrayList<>()
        );
        ArrayList<String> dislikes = new ArrayList<>(
                anterior.getUsuariosDislike() != null ? anterior.getUsuariosDislike() : new ArrayList<>()
        );

        String email = normalizarEmail(sessionManager.getEmailUsuario());
        if (likeRemovido) {
            likes.remove(email);
        } else {
            dislikes.remove(email);
        }

        atualizado.setUsuariosLike(likes);
        atualizado.setUsuariosDislike(dislikes);
    }

    private void salvarEAtualizarItem(PostForum atualizado, ViewHolder holder) {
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
        atualizarItemNaLista(atualizado, holder);
    }

    private void atualizarItemComStorage(String postId, ViewHolder holder) {
        PostForum atualizado = buscarPostAtualizado(postId);
        if (atualizado != null) {
            atualizarItemNaLista(atualizado, holder);
        }
    }

    private void atualizarItemNaLista(PostForum atualizado, ViewHolder holder) {
        int posicao = holder.getAdapterPosition();

        if (posicao != RecyclerView.NO_POSITION
                && posicao < lista.size()
                && atualizado.getId().equals(lista.get(posicao).getId())) {
            lista.set(posicao, atualizado);
            notifyItemChanged(posicao);
            return;
        }

        for (int i = 0; i < lista.size(); i++) {
            PostForum post = lista.get(i);
            if (post != null && atualizado.getId().equals(post.getId())) {
                lista.set(i, atualizado);
                notifyItemChanged(i);
                return;
            }
        }
    }


    private boolean deveUsarApi(PostForum post) {
        if (!sessionManager.isModoApi() || post == null || post.getAutorEmail() == null) {
            return false;
        }

        return !post.getAutorEmail().contains("@");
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

    private String normalizarUsername(String username) {
        if (username == null) {
            return "";
        }

        String valor = username.trim().toLowerCase(java.util.Locale.ROOT);
        if (valor.startsWith("@")) {
            valor = valor.substring(1);
        }
        return valor;
    }

    private void aplicarUsernameAutor(TextView textView, PostForum post) {
        if (textView == null || post == null) {
            return;
        }

        String handle = post.getAutorHandle();

        if (handle.isEmpty()) {
            String identificador = textoSeguro(post.getAutorEmail(), "");
            if (!identificador.contains("@") && !identificador.isEmpty()) {
                handle = identificador.startsWith("@") ? identificador : "@" + identificador;
            }
        }

        if (handle.isEmpty()) {
            textView.setVisibility(View.GONE);
        } else {
            textView.setText(handle);
            textView.setVisibility(View.VISIBLE);
        }
    }

    private void aplicarImagemPost(ViewHolder holder, PostForum post) {
        String imagemUri = post.getImagemUri();

        if (imagemUri == null || imagemUri.trim().isEmpty()) {
            holder.containerImagemPost.setVisibility(View.GONE);
            Glide.with(context).clear(holder.imagemPost);
            holder.imagemPost.setOnClickListener(null);
            return;
        }

        holder.containerImagemPost.setVisibility(View.VISIBLE);

        Glide.with(context)
                .load(Uri.parse(imagemUri))
                .centerCrop()
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(holder.imagemPost);

        holder.imagemPost.setOnClickListener(v -> abrirImagemExterna(imagemUri));
    }

    private void abrirImagemExterna(String imagemUri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.parse(imagemUri), "image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "Não foi possível abrir a imagem.", Toast.LENGTH_SHORT).show();
        }
    }

    private int dpToPxInt(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        );
    }

    private void aplicarAvatar(ShapeableImageView imageView, String fotoUri, String nomeAutor) {
        AvatarImageUtils.carregarAvatarOuInicial(
                context,
                imageView,
                fotoUri,
                nomeAutor,
                72
        );
    }

    private void atualizarEstadoVisualReacoes(ViewHolder holder, PostForum post) {
        if (!sessionManager.estaLogado() || sessionManager.getEmailUsuario() == null) {
            holder.iconeLike.setAlpha(1f);
            holder.iconeDislike.setAlpha(1f);
            holder.textoLikes.setAlpha(1f);
            holder.textoDislikes.setAlpha(1f);

            holder.iconeLike.setColorFilter(ContextCompat.getColor(context, R.color.green_like));
            holder.iconeDislike.setColorFilter(ContextCompat.getColor(context, R.color.red_dislike));
            return;
        }

        boolean curtiu = post.usuarioCurtiu(sessionManager.getEmailUsuario());
        boolean descurtiu = post.usuarioDescurtiu(sessionManager.getEmailUsuario());

        holder.iconeLike.setAlpha(curtiu ? 1f : 0.60f);
        holder.textoLikes.setAlpha(curtiu ? 1f : 0.80f);
        holder.iconeDislike.setAlpha(descurtiu ? 1f : 0.60f);
        holder.textoDislikes.setAlpha(descurtiu ? 1f : 0.80f);

        holder.iconeLike.setColorFilter(ContextCompat.getColor(
                context,
                curtiu ? R.color.green_like_active : R.color.green_like
        ));

        holder.iconeDislike.setColorFilter(ContextCompat.getColor(
                context,
                descurtiu ? R.color.red_dislike_active : R.color.red_dislike
        ));
    }

    private void abrirMenuPost(View anchor, PostForum post) {
        PopupMenu popupMenu = new PopupMenu(context, anchor);
        popupMenu.getMenu().add("Editar");
        popupMenu.getMenu().add("Excluir");

        popupMenu.setOnMenuItemClickListener(item -> {
            String titulo = item.getTitle().toString();

            if ("Editar".equals(titulo)) {
                abrirTelaEditarPost(post);
                return true;
            }

            if ("Excluir".equals(titulo)) {
                confirmarExclusaoPost(post);
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    private void abrirTelaEditarPost(PostForum post) {
        Intent intent = new Intent(context, NovaPublicacaoActivity.class);
        intent.putExtra(NovaPublicacaoActivity.EXTRA_MODO_EDICAO, true);
        intent.putExtra(NovaPublicacaoActivity.EXTRA_POST_ID, post.getId());
        context.startActivity(intent);

        if (context instanceof Activity) {
            TransitionHelper.slideForward((Activity) context);
        }
    }

    private void confirmarExclusaoPost(PostForum post) {
        new AlertDialog.Builder(context)
                .setTitle("Excluir post")
                .setMessage("Tem certeza que deseja excluir esta publicação?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (deveUsarApi(post)) {
                        excluirPostApi(post);
                    } else {
                        excluirPostLocal(post);
                    }
                })
                .show();
    }

    private void excluirPostApi(PostForum post) {
        ApiClient.getApiService(context)
                .deletarForum(post.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (!response.isSuccessful()) {
                            Toast.makeText(context, "Não foi possível excluir na API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        excluirPostLocal(post);
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar exclusão.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void excluirPostLocal(PostForum post) {
        boolean sucesso = forumStorage.excluirPost(post.getId());

        if (sucesso) {
            Toast.makeText(context, "Post excluído com sucesso.", Toast.LENGTH_SHORT).show();
            atualizarListaCompleta();
        } else {
            Toast.makeText(context, "Erro ao excluir post.", Toast.LENGTH_SHORT).show();
        }
    }

    private PostForum buscarPostAtualizado(String postId) {
        List<PostForum> posts = forumStorage.carregarPosts();
        if (posts == null) return null;

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                return post;
            }
        }
        return null;
    }

    private void atualizarListaCompleta() {
        List<PostForum> novosPosts = forumStorage.carregarPosts();
        atualizarDados(novosPosts);
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor);
        return texto.isEmpty() ? fallback : texto;
    }

    private boolean bloquearReacaoApiPostSeNecessario(PostForum post, boolean tentandoCurtir) {
        String reacaoAtual = reactionStorage.getReacaoPost(
                getUsuarioReacaoKey(),
                post != null ? post.getId() : ""
        );

        if (ForumReactionStorage.REACAO_LIKE.equals(reacaoAtual)) {
            if (tentandoCurtir) {
                return false;
            }

            Toast.makeText(
                    context,
                    tentandoCurtir
                            ? "Você já curtiu este post."
                            : "Você já curtiu este post. No momento não é possível trocar a reação.",
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        }

        if (ForumReactionStorage.REACAO_DISLIKE.equals(reacaoAtual)) {
            if (!tentandoCurtir) {
                return false;
            }

            Toast.makeText(
                    context,
                    tentandoCurtir
                            ? "Você já descurtiu este post. No momento não é possível trocar a reação."
                            : "Você já descurtiu este post.",
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        }

        return false;
    }

    private boolean reacaoPermitida(String tipo, String idObjeto) {
        String chave = tipo + ":" + getUsuarioReacaoKey() + ":" + textoSeguro(idObjeto, "");
        if (InteractionRateLimiter.podeExecutar(chave)) {
            return true;
        }

        Toast.makeText(context, "Aguarde um instante antes de reagir novamente.", Toast.LENGTH_SHORT).show();
        return false;
    }

    private String getReacaoApiAtual(PostForum post) {
        return reactionStorage.getReacaoPost(
                getUsuarioReacaoKey(),
                post != null ? post.getId() : ""
        );
    }

    private void aplicarReacaoApiSalvaNoModelo(PostForum post) {
        if (!deveUsarApi(post) || post == null || post.getId() == null) {
            return;
        }

        String reacaoAtual = reactionStorage.getReacaoPost(getUsuarioReacaoKey(), post.getId());

        if (ForumReactionStorage.REACAO_NENHUMA.equals(reacaoAtual)) {
            return;
        }

        String email = normalizarEmail(sessionManager.getEmailUsuario());

        if (email.isEmpty()) {
            return;
        }

        ArrayList<String> likes = new ArrayList<>(
                post.getUsuariosLike() != null ? post.getUsuariosLike() : new ArrayList<>()
        );

        ArrayList<String> dislikes = new ArrayList<>(
                post.getUsuariosDislike() != null ? post.getUsuariosDislike() : new ArrayList<>()
        );

        if (ForumReactionStorage.REACAO_LIKE.equals(reacaoAtual)) {
            if (!likes.contains(email)) {
                likes.add(email);
            }
            dislikes.remove(email);
        } else if (ForumReactionStorage.REACAO_DISLIKE.equals(reacaoAtual)) {
            if (!dislikes.contains(email)) {
                dislikes.add(email);
            }
            likes.remove(email);
        }

        post.setUsuariosLike(likes);
        post.setUsuariosDislike(dislikes);
    }

    private String getUsuarioReacaoKey() {
        String email = normalizarEmail(sessionManager.getEmailUsuario());

        if (!email.isEmpty()) {
            return email;
        }

        String username = sessionManager.getUsernameAutorForum();
        return username != null ? username.trim().toLowerCase(java.util.Locale.ROOT) : "";
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public void atualizarDados(List<PostForum> novosPosts) {
        lista.clear();
        if (novosPosts != null) {
            lista.addAll(novosPosts);
        }
        notifyDataSetChanged();
    }
}
