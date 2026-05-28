package com.example.mapadointercambista.adapter.forum;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.InputFilter;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.MarginLayoutParams;
import android.widget.EditText;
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
import com.example.mapadointercambista.dto.response.RespostaResponseDto;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.forum.RespostaForum;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.AvatarUtils;
import com.example.mapadointercambista.util.ForumApiMapper;
import com.example.mapadointercambista.util.ForumLimits;
import com.example.mapadointercambista.util.ForumReactionStorage;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.InteractionRateLimiter;
import com.example.mapadointercambista.util.PerfilPublicoNavigator;
import com.example.mapadointercambista.util.TimeUtils;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RespostaForumAdapter extends RecyclerView.Adapter<RespostaForumAdapter.ViewHolder> {

    public interface OnRespostasAlteradasListener {
        void onRespostasAlteradas();
    }

    private static final int MAX_NIVEL_VISUAL = 2;
    private static final int INDENT_DP = 10;
    private final Context context;
    private final String postId;
    private final List<RespostaForum> lista;
    private final SessionManager sessionManager;
    private final ForumStorage forumStorage;
    private final ForumReactionStorage reactionStorage;
    private final OnRespostasAlteradasListener listener;
    private final LruCache<String, Bitmap> avatarCache = new LruCache<>(60);
    private int dpToPxInt(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        );
    }

    public RespostaForumAdapter(Context context, String postId, List<RespostaForum> lista, boolean usuarioLogado) {
        this(context, postId, lista, usuarioLogado, null);
    }

    public RespostaForumAdapter(Context context,
                                String postId,
                                List<RespostaForum> lista,
                                boolean usuarioLogado,
                                OnRespostasAlteradasListener listener) {
        this.context = context;
        this.postId = postId;
        this.lista = lista;
        this.sessionManager = new SessionManager(context);
        this.forumStorage = new ForumStorage(context);
        this.reactionStorage = new ForumReactionStorage(context);
        this.listener = listener;
        setHasStableIds(true);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout containerResposta;
        LinearLayout blocoResposta;
        View linhaThread;

        ShapeableImageView fotoPerfil;
        TextView nomeUsuario;
        TextView textoUsernameResposta;
        TextView textoBadgeVoceResposta;
        TextView textoBadgeAgenciaResposta;
        TextView tempo;
        TextView mensagem;

        LinearLayout botaoLike;
        LinearLayout botaoDislike;
        LinearLayout botaoResponder;

        TextView textoLikes;
        TextView textoDislikes;
        TextView textoToggleRespostas;
        ImageView botaoOpcoesResposta;
        ImageView iconeLikeResposta;
        ImageView iconeDislikeResposta;

        public ViewHolder(View itemView) {
            super(itemView);

            containerResposta = itemView.findViewById(R.id.containerResposta);
            blocoResposta = itemView.findViewById(R.id.blocoResposta);
            linhaThread = itemView.findViewById(R.id.linhaThread);

            fotoPerfil = itemView.findViewById(R.id.fotoPerfilResposta);
            nomeUsuario = itemView.findViewById(R.id.nomeUsuarioResposta);
            textoUsernameResposta = itemView.findViewById(R.id.textoUsernameResposta);
            textoBadgeVoceResposta = itemView.findViewById(R.id.textoBadgeVoceResposta);
            textoBadgeAgenciaResposta = itemView.findViewById(R.id.textoBadgeAgenciaResposta);
            tempo = itemView.findViewById(R.id.textoTempoResposta);
            mensagem = itemView.findViewById(R.id.textoMensagemResposta);

            botaoLike = itemView.findViewById(R.id.botaoLikeResposta);
            botaoDislike = itemView.findViewById(R.id.botaoDislikeResposta);
            botaoResponder = itemView.findViewById(R.id.botaoResponderResposta);

            textoLikes = itemView.findViewById(R.id.textoLikesResposta);
            textoDislikes = itemView.findViewById(R.id.textoDislikesResposta);
            textoToggleRespostas = itemView.findViewById(R.id.textoToggleRespostas);
            botaoOpcoesResposta = itemView.findViewById(R.id.botaoOpcoesResposta);
            iconeLikeResposta = itemView.findViewById(R.id.iconeLikeResposta);
            iconeDislikeResposta = itemView.findViewById(R.id.iconeDislikeResposta);
        }
    }

    @Override
    public long getItemId(int position) {
        String id = lista.get(position).getId();
        return id != null ? id.hashCode() : position;
    }

    @NonNull
    @Override
    public RespostaForumAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resposta_forum, parent, false);

        AnimationUtils.applyPressAnimation(view);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RespostaForumAdapter.ViewHolder holder, int position) {
        RespostaForum resposta = lista.get(position);
        aplicarReacaoApiSalvaNoModelo(resposta);

        if (!resposta.isVisivel()) {
            holder.itemView.setVisibility(View.GONE);
            RecyclerView.LayoutParams hiddenParams = new RecyclerView.LayoutParams(0, 0);
            holder.itemView.setLayoutParams(hiddenParams);
            return;
        } else {
            holder.itemView.setVisibility(View.VISIBLE);
            RecyclerView.LayoutParams visibleParams = new RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
            );
            holder.itemView.setLayoutParams(visibleParams);
        }

        aplicarAvatar(holder.fotoPerfil, resposta.getAutorFotoUri(), resposta.getAutorNome());

        View.OnClickListener abrirPerfil = v -> PerfilPublicoNavigator.abrirPerfilIntercambista(
                context,
                resposta.getAutorEmail(),
                resposta.getAutorNome(),
                resposta.getAutorFotoUri()
        );

        holder.fotoPerfil.setOnClickListener(abrirPerfil);
        holder.nomeUsuario.setOnClickListener(abrirPerfil);
        holder.textoUsernameResposta.setOnClickListener(abrirPerfil);
        holder.fotoPerfil.setClickable(true);
        holder.nomeUsuario.setClickable(true);
        holder.textoUsernameResposta.setClickable(true);

        holder.nomeUsuario.setText(textoSeguro(resposta.getAutorNome(), AppSettingsUtils.traduzir(context, "Usuario")));
        aplicarUsernameAutor(holder.textoUsernameResposta, resposta);
        holder.tempo.setText(resposta.getTempoPostagem());
        holder.mensagem.setText(textoSeguro(resposta.getMensagem(), ""));
        holder.mensagem.setAlpha(resposta.getNivel() >= 3 ? 0.96f : 1f);

        holder.textoLikes.setText(String.valueOf(resposta.getLikes()));
        holder.textoDislikes.setText(String.valueOf(resposta.getDislikes()));

        boolean usuarioLogadoAgora = usuarioEstaLogado();
        boolean ehAutor = usuarioLogadoAgora && autorEhUsuarioLogado(resposta);
        boolean ehAgencia = resposta.isAutorAgencia() || (ehAutor && sessionManager.isContaAgencia());

        holder.textoBadgeVoceResposta.setVisibility(ehAutor ? View.VISIBLE : View.GONE);
        holder.textoBadgeAgenciaResposta.setVisibility(ehAgencia ? View.VISIBLE : View.GONE);
        holder.botaoOpcoesResposta.setVisibility(ehAutor ? View.VISIBLE : View.GONE);
        holder.botaoOpcoesResposta.setOnClickListener(v -> abrirMenuResposta(v, resposta));

        AnimationUtils.applyPressAnimation(holder.botaoLike);
        AnimationUtils.applyPressAnimation(holder.botaoDislike);
        AnimationUtils.applyPressAnimation(holder.botaoResponder);

        if (holder.botaoOpcoesResposta != null) {
            AnimationUtils.applyPressAnimation(holder.botaoOpcoesResposta);
        }

        if (holder.textoToggleRespostas != null) {
            AnimationUtils.applyPressAnimation(holder.textoToggleRespostas);
        }

        aplicarIndentacao(holder, resposta.getNivel());
        atualizarEstadoVisualReacoes(holder, resposta);

        holder.botaoLike.setOnClickListener(v -> {
            if (!usuarioEstaLogado()) {
                Toast.makeText(context, "Entre em uma conta para interagir.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!v.isEnabled()) return;
            if (!reacaoPermitida("forum_resposta", resposta.getId())) {
                return;
            }

            v.setEnabled(false);

            AnimationUtils.playBounce(holder.botaoLike);

            if (deveUsarApi(resposta)) {
                if (bloquearReacaoApiRespostaSeNecessario(resposta, true)) {
                    v.setEnabled(true);
                    return;
                }

                curtirRespostaApi(resposta, holder);
            } else {
                alternarLikeLocal(resposta, holder);
            }

            v.postDelayed(() -> v.setEnabled(true), 250);
        });

        holder.botaoDislike.setOnClickListener(v -> {
            if (!usuarioEstaLogado()) {
                Toast.makeText(context, "Entre em uma conta para interagir.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!v.isEnabled()) return;
            if (!reacaoPermitida("forum_resposta", resposta.getId())) {
                return;
            }

            v.setEnabled(false);

            AnimationUtils.playBounce(holder.botaoDislike);

            if (deveUsarApi(resposta)) {
                if (bloquearReacaoApiRespostaSeNecessario(resposta, false)) {
                    v.setEnabled(true);
                    return;
                }

                descurtirRespostaApi(resposta, holder);
            } else {
                alternarDislikeLocal(resposta, holder);
            }

            v.postDelayed(() -> v.setEnabled(true), 250);
        });

        holder.botaoResponder.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirDialogNovaRespostaFilha(resposta);
        });

        if (resposta.isTemRespostas()) {
            holder.textoToggleRespostas.setVisibility(View.VISIBLE);
            int totalFilhasDiretas = contarFilhasDiretas(position, resposta.getNivel());
            boolean filhasVisiveis = temFilhasVisiveis(position, resposta.getNivel());

            if (filhasVisiveis) {
                holder.textoToggleRespostas.setText(AppSettingsUtils.traduzirFormatado(
                        context,
                        totalFilhasDiretas == 1 ? "Ocultar 1 resposta" : "Ocultar %d respostas",
                        totalFilhasDiretas == 1 ? "Hide 1 reply" : "Hide %d replies",
                        totalFilhasDiretas == 1 ? "Ocultar 1 respuesta" : "Ocultar %d respuestas",
                        totalFilhasDiretas
                ));
            } else {
                holder.textoToggleRespostas.setText(AppSettingsUtils.traduzirFormatado(
                        context,
                        totalFilhasDiretas == 1 ? "Ver 1 resposta" : "Ver %d respostas",
                        totalFilhasDiretas == 1 ? "See 1 reply" : "See %d replies",
                        totalFilhasDiretas == 1 ? "Ver 1 respuesta" : "Ver %d respuestas",
                        totalFilhasDiretas
                ));
            }

            holder.textoToggleRespostas.setOnClickListener(v -> {
                AnimationUtils.playBounce(v);
                alternarRespostasFilhas(position, resposta.getNivel());
                notifyDataSetChanged();
            });
        } else {
            holder.textoToggleRespostas.setVisibility(View.GONE);
            holder.textoToggleRespostas.setOnClickListener(null);
        }
    }

    private boolean autorEhUsuarioLogado(RespostaForum resposta) {
        if (!usuarioEstaLogado() || resposta == null) {
            return false;
        }

        String emailAutor = textoSeguro(resposta.getAutorEmail(), "");
        String usernameAutor = textoSeguro(resposta.getAutorUsername(), "");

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

    private boolean usuarioEstaLogado() {
        return sessionManager.estaLogado()
                && sessionManager.getEmailUsuario() != null
                && !sessionManager.getEmailUsuario().trim().isEmpty();
    }

    private void aplicarIndentacao(ViewHolder holder, int nivelReal) {
        int nivelVisual = Math.min(Math.max(nivelReal, 0), MAX_NIVEL_VISUAL);
        int margemEsquerda = dpToPx(nivelVisual * INDENT_DP);

        MarginLayoutParams params = (MarginLayoutParams) holder.containerResposta.getLayoutParams();
        params.setMarginStart(margemEsquerda);
        params.bottomMargin = dpToPx(10);
        holder.containerResposta.setLayoutParams(params);

        if (nivelReal == 0) {
            holder.linhaThread.setVisibility(View.INVISIBLE);
        } else {
            holder.linhaThread.setVisibility(View.VISIBLE);

            if (nivelReal == 1) {
                holder.linhaThread.setAlpha(0.18f);
            } else if (nivelReal == 2) {
                holder.linhaThread.setAlpha(0.12f);
            } else {
                holder.linhaThread.setAlpha(0.08f);
            }
        }
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        );
    }

    private RespostaForum buscarRespostaAtualizada(String respostaId) {
        PostForum postAtualizado = forumStorage.buscarPostPorId(postId);
        if (postAtualizado == null || postAtualizado.getRespostas() == null) {
            return null;
        }

        for (RespostaForum resposta : postAtualizado.getRespostas()) {
            if (respostaId.equals(resposta.getId())) {
                return resposta;
            }
        }

        return null;
    }

    private void alternarLikeLocal(RespostaForum resposta, ViewHolder holder) {
        boolean sucesso = forumStorage.toggleLikeResposta(
                postId,
                resposta.getId(),
                sessionManager.getEmailUsuario()
        );

        if (sucesso) {
            atualizarRespostaComStorage(resposta.getId(), holder);
        }
    }

    private void alternarDislikeLocal(RespostaForum resposta, ViewHolder holder) {
        boolean sucesso = forumStorage.toggleDislikeResposta(
                postId,
                resposta.getId(),
                sessionManager.getEmailUsuario()
        );

        if (sucesso) {
            atualizarRespostaComStorage(resposta.getId(), holder);
        }
    }

    private void curtirRespostaApi(RespostaForum resposta, ViewHolder holder) {
        ApiClient.getApiService(context)
                .curtirResposta(resposta.getId())
                .enqueue(new Callback<RespostaResponseDto>() {
                    @Override
                    public void onResponse(Call<RespostaResponseDto> call,
                                           Response<RespostaResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(context, "Não foi possível curtir agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        RespostaForum atualizada = ForumApiMapper.mapearResposta(response.body());
                        if (atualizada == null) {
                            Toast.makeText(context, "Resposta inválida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        reactionStorage.salvarReacaoResposta(
                                getUsuarioReacaoKey(),
                                resposta.getId(),
                                ForumReactionStorage.REACAO_LIKE
                        );
                        aplicarEstadoLocalAposReacao(atualizada, resposta, true);
                        salvarEAtualizarResposta(atualizada, holder);
                    }

                    @Override
                    public void onFailure(Call<RespostaResponseDto> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar curtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void descurtirRespostaApi(RespostaForum resposta, ViewHolder holder) {
        ApiClient.getApiService(context)
                .descurtirResposta(resposta.getId())
                .enqueue(new Callback<RespostaResponseDto>() {
                    @Override
                    public void onResponse(Call<RespostaResponseDto> call,
                                           Response<RespostaResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(context, "Não foi possível descurtir agora.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        RespostaForum atualizada = ForumApiMapper.mapearResposta(response.body());
                        if (atualizada == null) {
                            Toast.makeText(context, "Resposta inválida da API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        reactionStorage.salvarReacaoResposta(
                                getUsuarioReacaoKey(),
                                resposta.getId(),
                                ForumReactionStorage.REACAO_DISLIKE
                        );
                        aplicarEstadoLocalAposReacao(atualizada, resposta, false);
                        salvarEAtualizarResposta(atualizada, holder);
                    }

                    @Override
                    public void onFailure(Call<RespostaResponseDto> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar descurtida.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void aplicarEstadoLocalAposReacao(RespostaForum atualizada,
                                              RespostaForum anterior,
                                              boolean like) {
        atualizada.setNivel(anterior.getNivel());
        atualizada.setVisivel(anterior.isVisivel());
        atualizada.setTemRespostas(anterior.isTemRespostas());
        atualizada.setAutorUsername(anterior.getAutorUsername());
        atualizada.setAutorAgencia(anterior.isAutorAgencia());

        ArrayList<String> likes = new ArrayList<>(anterior.getUsuariosLike() != null ? anterior.getUsuariosLike() : new ArrayList<>());
        ArrayList<String> dislikes = new ArrayList<>(anterior.getUsuariosDislike() != null ? anterior.getUsuariosDislike() : new ArrayList<>());

        alternarReacaoLocal(likes, dislikes, sessionManager.getEmailUsuario(), like);

        atualizada.setUsuariosLike(likes);
        atualizada.setUsuariosDislike(dislikes);
    }

    private void salvarEAtualizarResposta(RespostaForum atualizada, ViewHolder holder) {
        List<PostForum> posts = forumStorage.carregarPosts();

        for (PostForum post : posts) {
            if (post == null || !postId.equals(post.getId()) || post.getRespostas() == null) {
                continue;
            }

            for (int i = 0; i < post.getRespostas().size(); i++) {
                RespostaForum resposta = post.getRespostas().get(i);
                if (resposta != null && atualizada.getId().equals(resposta.getId())) {
                    post.getRespostas().set(i, atualizada);
                    forumStorage.salvarPosts(posts);
                    atualizarRespostaNaLista(atualizada, holder);
                    notificarRespostasAlteradas();
                    return;
                }
            }
        }
    }

    private void atualizarRespostaComStorage(String respostaId, ViewHolder holder) {
        RespostaForum atualizada = buscarRespostaAtualizada(respostaId);
        if (atualizada != null) {
            atualizarRespostaNaLista(atualizada, holder);
        }
    }

    private void atualizarRespostaNaLista(RespostaForum atualizada, ViewHolder holder) {
        int posicao = holder.getAdapterPosition();

        if (posicao != RecyclerView.NO_POSITION
                && posicao < lista.size()
                && atualizada.getId().equals(lista.get(posicao).getId())) {
            lista.set(posicao, atualizada);
            notifyItemChanged(posicao);
            return;
        }

        for (int i = 0; i < lista.size(); i++) {
            RespostaForum resposta = lista.get(i);
            if (resposta != null && atualizada.getId().equals(resposta.getId())) {
                lista.set(i, atualizada);
                notifyItemChanged(i);
                return;
            }
        }
    }


    private boolean deveUsarApi(RespostaForum resposta) {
        if (!sessionManager.isModoApi()
                || resposta == null
                || resposta.getNivel() != 0
                || resposta.getAutorEmail() == null) {
            return false;
        }

        return !resposta.getAutorEmail().contains("@");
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

    private void aplicarUsernameAutor(TextView textView, RespostaForum resposta) {
        if (textView == null || resposta == null) {
            return;
        }

        String handle = resposta.getAutorHandle();

        if (handle.isEmpty()) {
            String identificador = textoSeguro(resposta.getAutorEmail(), "");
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

    private void aplicarAvatar(ShapeableImageView imageView, String fotoUri, String nomeAutor) {
        imageView.setImageTintList(null);

        if (fotoUri != null && !fotoUri.isEmpty()) {
            Glide.with(context)
                    .load(Uri.parse(fotoUri))
                    .placeholder(R.drawable.ic_user)
                    .error(R.drawable.ic_user)
                    .circleCrop()
                    .into(imageView);
            return;
        }

        String chaveCache = nomeAutor != null && !nomeAutor.trim().isEmpty()
                ? nomeAutor.trim().toLowerCase(java.util.Locale.ROOT)
                : "avatar_padrao_resposta";

        Bitmap avatar = avatarCache.get(chaveCache);

        if (avatar == null) {
            avatar = AvatarUtils.criarAvatarComInicial(context, nomeAutor, 72);
            if (avatar != null) {
                avatarCache.put(chaveCache, avatar);
            }
        }

        if (avatar != null) {
            imageView.setImageBitmap(avatar);
        } else {
            imageView.setImageResource(R.drawable.ic_user);
        }
    }

    private void atualizarEstadoVisualReacoes(ViewHolder holder, RespostaForum resposta) {
        if (!usuarioEstaLogado()) {
            holder.iconeLikeResposta.setAlpha(1f);
            holder.iconeDislikeResposta.setAlpha(1f);
            holder.textoLikes.setAlpha(1f);
            holder.textoDislikes.setAlpha(1f);
            holder.iconeLikeResposta.setColorFilter(ContextCompat.getColor(context, R.color.green_like));
            holder.iconeDislikeResposta.setColorFilter(ContextCompat.getColor(context, R.color.red_dislike));
            return;
        }

        boolean curtiu = resposta.usuarioCurtiu(sessionManager.getEmailUsuario());
        boolean descurtiu = resposta.usuarioDescurtiu(sessionManager.getEmailUsuario());

        holder.iconeLikeResposta.setAlpha(curtiu ? 1f : 0.60f);
        holder.textoLikes.setAlpha(curtiu ? 1f : 0.80f);
        holder.iconeDislikeResposta.setAlpha(descurtiu ? 1f : 0.60f);
        holder.textoDislikes.setAlpha(descurtiu ? 1f : 0.80f);

        holder.iconeLikeResposta.setColorFilter(ContextCompat.getColor(
                context,
                curtiu ? R.color.green_like_active : R.color.green_like
        ));

        holder.iconeDislikeResposta.setColorFilter(ContextCompat.getColor(
                context,
                descurtiu ? R.color.red_dislike_active : R.color.red_dislike
        ));
    }

    private void abrirDialogNovaRespostaFilha(RespostaForum respostaPai) {
        if (!usuarioEstaLogado()) {
            Toast.makeText(context, "Entre em uma conta para interagir.", Toast.LENGTH_SHORT).show();
            return;
        }

        EditText input = new EditText(context);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint(AppSettingsUtils.traduzir(context, "Digite sua resposta"));
        input.setMinLines(3);
        input.setPadding(dpToPxInt(16), dpToPxInt(14), dpToPxInt(16), dpToPxInt(14));
        input.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(ForumLimits.MAX_RESPOSTA)
        });

        new AlertDialog.Builder(context)
                .setTitle(AppSettingsUtils.traduzir(context, "Responder comentario"))
                .setView(input)
                .setNegativeButton(AppSettingsUtils.traduzir(context, "Cancelar"), null)
                .setPositiveButton(AppSettingsUtils.traduzir(context, "Responder"), (dialog, which) -> {
                    String texto = InputSecurityUtils.sanitizeUserText(
                            input.getText().toString()
                    );

                    if (InputSecurityUtils.isNullOrBlank(texto)) {
                        Toast.makeText(context, "Digite uma resposta.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (texto.length() < 2) {
                        Toast.makeText(context, "Digite uma resposta mais completa.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.exceedsMaxLength(texto, ForumLimits.MAX_RESPOSTA)) {
                        Toast.makeText(context, "Resposta muito longa.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.containsSuspiciousPattern(texto)) {
                        Toast.makeText(context, "Conteúdo inválido detectado.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    RespostaForum novaResposta = new RespostaForum(
                            sessionManager.getNomeAutorForum(),
                            sessionManager.getEmailUsuario(),
                            sessionManager.getUsernameAutorForum(),
                            sessionManager.getFotoAutorForum(),
                            sessionManager.isAutorAgenciaForum(),
                            texto,
                            TimeUtils.agora(),
                            respostaPai.getNivel() + 1,
                            true,
                            false
                    );

                    boolean sucesso = forumStorage.adicionarRespostaFilha(
                            postId,
                            respostaPai.getId(),
                            novaResposta
                    );

                    if (sucesso) {
                        Toast.makeText(context, "Resposta enviada com sucesso.", Toast.LENGTH_SHORT).show();
                        atualizarLista();
                    } else {
                        Toast.makeText(context, "Não foi possível responder agora.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void abrirMenuResposta(View anchor, RespostaForum resposta) {
        PopupMenu popupMenu = new PopupMenu(context, anchor);
        popupMenu.getMenu().add("Editar");
        popupMenu.getMenu().add("Excluir");

        popupMenu.setOnMenuItemClickListener(item -> {
            String titulo = item.getTitle().toString();

            if ("Editar".equals(titulo)) {
                abrirDialogEditarResposta(resposta);
                return true;
            }

            if ("Excluir".equals(titulo)) {
                confirmarExclusaoResposta(resposta);
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    private void abrirDialogEditarResposta(RespostaForum resposta) {
        EditText input = new EditText(context);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setText(textoSeguro(resposta.getMensagem(), ""));
        input.setMinLines(3);
        input.setPadding(dpToPxInt(16), dpToPxInt(14), dpToPxInt(16), dpToPxInt(14));
        input.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(ForumLimits.MAX_RESPOSTA)
        });

        new AlertDialog.Builder(context)
                .setTitle("Editar resposta")
                .setView(input)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String novaMensagem = InputSecurityUtils.sanitizeUserText(
                            input.getText().toString()
                    );

                    if (InputSecurityUtils.isNullOrBlank(novaMensagem)) {
                        Toast.makeText(context, "Digite uma mensagem.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (novaMensagem.length() < 2) {
                        Toast.makeText(context, "Digite uma resposta mais completa.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.exceedsMaxLength(novaMensagem, ForumLimits.MAX_RESPOSTA)) {
                        Toast.makeText(context, "Resposta muito longa.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.containsSuspiciousPattern(novaMensagem)) {
                        Toast.makeText(context, "Conteúdo inválido detectado.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean sucesso = forumStorage.editarResposta(postId, resposta.getId(), novaMensagem);

                    if (sucesso) {
                        Toast.makeText(context, "Resposta editada com sucesso.", Toast.LENGTH_SHORT).show();
                        atualizarLista();
                    } else {
                        Toast.makeText(context, "Não foi possível editar a resposta.", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void confirmarExclusaoResposta(RespostaForum resposta) {
        new AlertDialog.Builder(context)
                .setTitle("Excluir resposta")
                .setMessage("Tem certeza que deseja excluir esta resposta?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (deveUsarApi(resposta)) {
                        excluirRespostaApi(resposta);
                    } else {
                        excluirRespostaLocal(resposta);
                    }
                })
                .show();
    }

    private void excluirRespostaApi(RespostaForum resposta) {
        ApiClient.getApiService(context)
                .deletarResposta(resposta.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (!response.isSuccessful()) {
                            Toast.makeText(context, "Não foi possível excluir na API.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        excluirRespostaLocal(resposta);
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(context, "Falha ao sincronizar exclusão.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void excluirRespostaLocal(RespostaForum resposta) {
        boolean sucesso = forumStorage.excluirResposta(postId, resposta.getId());

        if (sucesso) {
            Toast.makeText(context, "Resposta excluída com sucesso.", Toast.LENGTH_SHORT).show();
            atualizarLista();
        } else {
            Toast.makeText(context, "Não foi possível excluir a resposta.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean temFilhasVisiveis(int posicaoPai, int nivelPai) {
        for (int i = posicaoPai + 1; i < lista.size(); i++) {
            RespostaForum atual = lista.get(i);

            if (atual.getNivel() <= nivelPai) {
                break;
            }

            if (atual.getNivel() == nivelPai + 1) {
                return atual.isVisivel();
            }
        }

        return false;
    }

    private void atualizarLista() {
        PostForum postAtualizado = forumStorage.buscarPostPorId(postId);
        if (postAtualizado != null) {
            atualizarDadosPreservandoVisibilidade(postAtualizado.getRespostas());
            notificarRespostasAlteradas();
        }
    }

    private void alternarRespostasFilhas(int posicaoPai, int nivelPai) {
        boolean mostrar = false;

        for (int i = posicaoPai + 1; i < lista.size(); i++) {
            RespostaForum atual = lista.get(i);

            if (atual.getNivel() <= nivelPai) {
                break;
            }

            if (atual.getNivel() == nivelPai + 1) {
                mostrar = !atual.isVisivel();
                break;
            }
        }

        for (int i = posicaoPai + 1; i < lista.size(); i++) {
            RespostaForum atual = lista.get(i);

            if (atual.getNivel() <= nivelPai) {
                break;
            }

            if (atual.getNivel() == nivelPai + 1) {
                atual.setVisivel(mostrar);
            } else if (!mostrar) {
                atual.setVisivel(false);
            }
        }
    }

    public void atualizarDadosPreservandoVisibilidade(List<RespostaForum> novasRespostas) {
        Map<String, Boolean> mapaVisibilidade = new HashMap<>();
        for (RespostaForum resposta : lista) {
            mapaVisibilidade.put(resposta.getId(), resposta.isVisivel());
        }

        lista.clear();

        if (novasRespostas != null) {
            for (RespostaForum resposta : novasRespostas) {
                Boolean visivelAnterior = mapaVisibilidade.get(resposta.getId());
                if (visivelAnterior != null) {
                    resposta.setVisivel(visivelAnterior);
                }
                lista.add(resposta);
            }
        }

        notifyDataSetChanged();
    }

    private int contarFilhasDiretas(int posicaoPai, int nivelPai) {
        int total = 0;

        for (int i = posicaoPai + 1; i < lista.size(); i++) {
            RespostaForum atual = lista.get(i);

            if (atual.getNivel() <= nivelPai) {
                break;
            }

            if (atual.getNivel() == nivelPai + 1) {
                total++;
            }
        }

        return total;
    }

    public void atualizarDados(List<RespostaForum> novasRespostas) {
        lista.clear();
        if (novasRespostas != null) {
            lista.addAll(novasRespostas);
        }
        notifyDataSetChanged();
    }

    private void notificarRespostasAlteradas() {
        if (listener != null) {
            listener.onRespostasAlteradas();
        }
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor);
        return texto.isEmpty() ? fallback : texto;
    }

    private boolean bloquearReacaoApiRespostaSeNecessario(RespostaForum resposta, boolean tentandoCurtir) {
        String reacaoAtual = reactionStorage.getReacaoResposta(
                getUsuarioReacaoKey(),
                resposta != null ? resposta.getId() : ""
        );

        if (ForumReactionStorage.REACAO_LIKE.equals(reacaoAtual)) {
            Toast.makeText(
                    context,
                    tentandoCurtir
                            ? "Você já curtiu esta resposta."
                            : "Você já curtiu esta resposta. No momento não é possível trocar a reação.",
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        }

        if (ForumReactionStorage.REACAO_DISLIKE.equals(reacaoAtual)) {
            Toast.makeText(
                    context,
                    tentandoCurtir
                            ? "Você já descurtiu esta resposta. No momento não é possível trocar a reação."
                            : "Você já descurtiu esta resposta.",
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

    private void aplicarReacaoApiSalvaNoModelo(RespostaForum resposta) {
        if (!deveUsarApi(resposta) || resposta == null || resposta.getId() == null) {
            return;
        }

        String reacaoAtual = reactionStorage.getReacaoResposta(getUsuarioReacaoKey(), resposta.getId());

        if (ForumReactionStorage.REACAO_NENHUMA.equals(reacaoAtual)) {
            return;
        }

        String email = normalizarEmail(sessionManager.getEmailUsuario());

        if (email.isEmpty()) {
            return;
        }

        ArrayList<String> likes = new ArrayList<>(
                resposta.getUsuariosLike() != null ? resposta.getUsuariosLike() : new ArrayList<>()
        );

        ArrayList<String> dislikes = new ArrayList<>(
                resposta.getUsuariosDislike() != null ? resposta.getUsuariosDislike() : new ArrayList<>()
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

        resposta.setUsuariosLike(likes);
        resposta.setUsuariosDislike(dislikes);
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
}
