package com.example.mapadointercambista.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.HomeAgenciaActivity;
import com.example.mapadointercambista.activity.forum.ForumActivity;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.forum.RespostaForum;
import com.example.mapadointercambista.model.pacote.PacoteInteresseStorage;
import com.example.mapadointercambista.model.user.SessionManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class AppNotificationUtils {

    public static final int REQUEST_NOTIFICATIONS = 7301;

    private static final String CHANNEL_ID = "forum_updates";
    private static final String PREF_STATE = "forum_notification_state";
    private static final String KEY_POSTS_INITIALIZED = "posts_initialized";
    private static final String KEY_KNOWN_POSTS = "known_post_ids";
    private static final String KEY_REPLY_COUNT_PREFIX = "reply_count_";
    private static final String KEY_POST_LIKE_COUNT_PREFIX = "post_like_count_";
    private static final String KEY_REPLY_LIKE_COUNT_PREFIX = "reply_like_count_";
    private static final String KEY_REPLY_CHILD_COUNT_PREFIX = "reply_child_count_";

    private static final int NOTIFICATION_NEW_POSTS = 4101;
    private static final int NOTIFICATION_REPLY_BASE = 4200;
    private static final int NOTIFICATION_POST_LIKE_BASE = 4300;
    private static final int NOTIFICATION_REPLY_LIKE_BASE = 4400;
    private static final int NOTIFICATION_REPLY_CHILD_BASE = 4500;
    private static final int NOTIFICATION_PACKAGE_INTEREST = 4601;

    private AppNotificationUtils() {
    }

    public static void garantirPermissaoNotificacoes(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }

        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        ActivityCompat.requestPermissions(
                activity,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATIONS
        );
    }

    public static void notificarNovosPosts(Context context, List<PostForum> posts) {
        if (context == null || posts == null) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
        Set<String> conhecidos = new HashSet<>(prefs.getStringSet(KEY_KNOWN_POSTS, new HashSet<>()));
        Set<String> atuais = new HashSet<>();
        List<PostForum> novos = new ArrayList<>();

        for (PostForum post : posts) {
            if (post == null || isBlank(post.getId())) {
                continue;
            }

            atuais.add(post.getId());
            if (!conhecidos.contains(post.getId())) {
                novos.add(post);
            }
        }

        boolean inicializado = prefs.getBoolean(KEY_POSTS_INITIALIZED, false);
        conhecidos.addAll(atuais);
        prefs.edit()
                .putBoolean(KEY_POSTS_INITIALIZED, true)
                .putStringSet(KEY_KNOWN_POSTS, conhecidos)
                .apply();

        if (!inicializado || novos.isEmpty()) {
            return;
        }

        if (AppSettingsUtils.notificacoesImportantes(context) || !podeNotificar(context)) {
            return;
        }

        PostForum primeiroPost = novos.get(0);
        String titulo = novos.size() == 1 ? "Novo post no forum" : "Novos posts no forum";
        String texto = novos.size() == 1
                ? textoSeguro(primeiroPost.getTitulo(), "Alguem publicou uma nova conversa.")
                : novos.size() + " novas publicacoes foram adicionadas.";

        enviarNotificacao(context, NOTIFICATION_NEW_POSTS, titulo, texto);
    }

    public static void cancelarNotificacoes(Context context) {
        if (context == null) {
            return;
        }

        NotificationManagerCompat.from(context).cancelAll();
    }

    public static void notificarNovaRespostaSeNecessario(Context context,
                                                         PostForum post,
                                                         int quantidadeRespostasAtual) {
        if (context == null || post == null || isBlank(post.getId())) {
            return;
        }

        int quantidadeAtual = Math.max(quantidadeRespostasAtual, 0);
        SharedPreferences prefs = context.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
        String chave = criarChaveDaConta(context, KEY_REPLY_COUNT_PREFIX, post.getId());
        int quantidadeAnterior = prefs.getInt(chave, -1);

        prefs.edit().putInt(chave, quantidadeAtual).apply();

        if (quantidadeAnterior < 0 || quantidadeAtual <= quantidadeAnterior) {
            return;
        }

        if (!postPertenceAoUsuarioLogado(context, post) || !podeNotificar(context)) {
            return;
        }

        int novasRespostas = quantidadeAtual - quantidadeAnterior;
        String titulo = novasRespostas == 1 ? "Nova resposta no seu post" : "Novas respostas no seu post";
        String texto = novasRespostas == 1
                ? textoSeguro(post.getTitulo(), "Alguem respondeu sua publicacao.")
                : novasRespostas + " novas respostas em " + textoSeguro(post.getTitulo(), "sua publicacao") + ".";

        enviarNotificacao(context, NOTIFICATION_REPLY_BASE + Math.abs(post.getId().hashCode() % 1000), titulo, texto);
    }

    public static void notificarInteracoesPostsSeNecessario(Context context, List<PostForum> posts) {
        if (context == null || posts == null) {
            return;
        }

        for (PostForum post : posts) {
            notificarCurtidasPostSeNecessario(context, post);

            if (post != null && post.getRespostas() != null && !post.getRespostas().isEmpty()) {
                notificarInteracoesRespostasSeNecessario(context, post, post.getRespostas());
            }
        }
    }

    public static void notificarCurtidasPostSeNecessario(Context context, PostForum post) {
        if (context == null || post == null || isBlank(post.getId())) {
            return;
        }

        int likesAtual = Math.max(post.getLikes(), 0);
        SharedPreferences prefs = context.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
        String chave = criarChaveDaConta(context, KEY_POST_LIKE_COUNT_PREFIX, post.getId());
        int likesAnterior = prefs.getInt(chave, -1);

        prefs.edit().putInt(chave, likesAtual).apply();

        if (likesAnterior < 0 || likesAtual <= likesAnterior) {
            return;
        }

        if (!postPertenceAoUsuarioLogado(context, post) || !podeNotificar(context)) {
            return;
        }

        int novasCurtidas = likesAtual - likesAnterior;
        String titulo = novasCurtidas == 1 ? "Nova curtida no seu post" : "Novas curtidas no seu post";
        String texto = novasCurtidas == 1
                ? textoSeguro(post.getTitulo(), "Alguem curtiu sua publicacao.")
                : novasCurtidas + " novas curtidas em " + textoSeguro(post.getTitulo(), "sua publicacao") + ".";

        enviarNotificacao(
                context,
                NOTIFICATION_POST_LIKE_BASE + Math.abs(post.getId().hashCode() % 1000),
                titulo,
                texto
        );
    }

    public static void notificarInteracoesRespostasSeNecessario(Context context,
                                                                PostForum post,
                                                                List<RespostaForum> respostas) {
        if (context == null || post == null || respostas == null || respostas.isEmpty()) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        int novasCurtidasComentarios = 0;
        int novasRespostasComentarios = 0;

        for (int i = 0; i < respostas.size(); i++) {
            RespostaForum resposta = respostas.get(i);
            if (resposta == null || isBlank(resposta.getId())) {
                continue;
            }

            boolean pertenceAoUsuario = respostaPertenceAoUsuarioLogado(context, resposta);

            int likesAtual = Math.max(resposta.getLikes(), 0);
            String chaveLikes = criarChaveDaConta(context, KEY_REPLY_LIKE_COUNT_PREFIX, resposta.getId());
            int likesAnterior = prefs.getInt(chaveLikes, -1);
            editor.putInt(chaveLikes, likesAtual);

            if (pertenceAoUsuario && likesAnterior >= 0 && likesAtual > likesAnterior) {
                novasCurtidasComentarios += likesAtual - likesAnterior;
            }

            int respostasDiretasAtual = contarRespostasDiretas(respostas, i);
            String chaveFilhas = criarChaveDaConta(context, KEY_REPLY_CHILD_COUNT_PREFIX, resposta.getId());
            int respostasDiretasAnterior = prefs.getInt(chaveFilhas, -1);
            editor.putInt(chaveFilhas, respostasDiretasAtual);

            if (pertenceAoUsuario
                    && respostasDiretasAnterior >= 0
                    && respostasDiretasAtual > respostasDiretasAnterior) {
                novasRespostasComentarios += respostasDiretasAtual - respostasDiretasAnterior;
            }
        }

        editor.apply();

        if (!podeNotificar(context)) {
            return;
        }

        if (novasCurtidasComentarios > 0) {
            String titulo = novasCurtidasComentarios == 1
                    ? "Nova curtida no seu comentario"
                    : "Novas curtidas nos seus comentarios";
            String texto = novasCurtidasComentarios == 1
                    ? "Alguem curtiu seu comentario em " + textoSeguro(post.getTitulo(), "uma publicacao") + "."
                    : novasCurtidasComentarios + " novas curtidas nos seus comentarios.";

            enviarNotificacao(
                    context,
                    NOTIFICATION_REPLY_LIKE_BASE + Math.abs(textoSeguro(post.getId(), "post").hashCode() % 1000),
                    titulo,
                    texto
            );
        }

        if (novasRespostasComentarios > 0) {
            String titulo = novasRespostasComentarios == 1
                    ? "Nova resposta ao seu comentario"
                    : "Novas respostas aos seus comentarios";
            String texto = novasRespostasComentarios == 1
                    ? "Alguem respondeu seu comentario em " + textoSeguro(post.getTitulo(), "uma publicacao") + "."
                    : novasRespostasComentarios + " novas respostas nos seus comentarios.";

            enviarNotificacao(
                    context,
                    NOTIFICATION_REPLY_CHILD_BASE + Math.abs(textoSeguro(post.getId(), "post").hashCode() % 1000),
                    titulo,
                    texto
            );
        }
    }

    public static void notificarInteressesPacotesDaAgencia(Context context) {
        if (context == null) {
            return;
        }

        SessionManager sessionManager = new SessionManager(context);
        if (!sessionManager.estaLogado() || !sessionManager.isContaAgencia()) {
            return;
        }

        PacoteInteresseStorage storage = new PacoteInteresseStorage(context);
        List<PacoteInteresseStorage.InteressePacote> interessesPendentes =
                storage.carregarInteressesPendentesDaAgencia(
                        sessionManager.getAgenciaUsername(),
                        sessionManager.getEmailUsuario()
                );

        if (interessesPendentes.isEmpty()) {
            return;
        }

        if (!AppSettingsUtils.notificacoesAtivas(context)) {
            storage.marcarComoNotificados(interessesPendentes);
            return;
        }

        if (!podeNotificar(context)) {
            return;
        }

        String titulo = interessesPendentes.size() == 1
                ? "Novo interesse em pacote"
                : "Novos interesses em pacotes";

        PacoteInteresseStorage.InteressePacote primeiro = interessesPendentes.get(0);
        String texto = interessesPendentes.size() == 1
                ? textoSeguro(primeiro.getUsuarioNome(), "Um intercambista")
                + " demonstrou interesse em "
                + textoSeguro(primeiro.getPacoteTitulo(), "um pacote")
                + "."
                : interessesPendentes.size() + " intercambistas demonstraram interesse em seus pacotes.";

        Intent intent = new Intent(context, HomeAgenciaActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        enviarNotificacao(context, NOTIFICATION_PACKAGE_INTEREST, titulo, texto, intent);
        storage.marcarComoNotificados(interessesPendentes);
    }

    private static boolean podeNotificar(Context context) {
        if (!AppSettingsUtils.notificacoesAtivas(context)) {
            return false;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    private static boolean postPertenceAoUsuarioLogado(Context context, PostForum post) {
        SessionManager sessionManager = new SessionManager(context);
        Set<String> identidadesUsuario = new HashSet<>();
        adicionarIdentidade(identidadesUsuario, sessionManager.getEmailUsuario());
        adicionarIdentidade(identidadesUsuario, extrairUsuarioDoEmail(sessionManager.getEmailUsuario()));
        adicionarIdentidade(identidadesUsuario, sessionManager.getUsernameAutorForum());

        Set<String> identidadesAutor = new HashSet<>();
        adicionarIdentidade(identidadesAutor, post.getAutorEmail());
        adicionarIdentidade(identidadesAutor, extrairUsuarioDoEmail(post.getAutorEmail()));
        adicionarIdentidade(identidadesAutor, post.getAutorUsername());

        for (String identidade : identidadesAutor) {
            if (identidadesUsuario.contains(identidade)) {
                return true;
            }
        }

        return false;
    }

    private static boolean respostaPertenceAoUsuarioLogado(Context context, RespostaForum resposta) {
        SessionManager sessionManager = new SessionManager(context);
        Set<String> identidadesUsuario = new HashSet<>();
        adicionarIdentidade(identidadesUsuario, sessionManager.getEmailUsuario());
        adicionarIdentidade(identidadesUsuario, extrairUsuarioDoEmail(sessionManager.getEmailUsuario()));
        adicionarIdentidade(identidadesUsuario, sessionManager.getUsernameAutorForum());

        Set<String> identidadesAutor = new HashSet<>();
        adicionarIdentidade(identidadesAutor, resposta.getAutorEmail());
        adicionarIdentidade(identidadesAutor, extrairUsuarioDoEmail(resposta.getAutorEmail()));
        adicionarIdentidade(identidadesAutor, resposta.getAutorUsername());

        for (String identidade : identidadesAutor) {
            if (identidadesUsuario.contains(identidade)) {
                return true;
            }
        }

        return false;
    }

    private static int contarRespostasDiretas(List<RespostaForum> respostas, int indicePai) {
        if (respostas == null || indicePai < 0 || indicePai >= respostas.size()) {
            return 0;
        }

        RespostaForum pai = respostas.get(indicePai);
        if (pai == null) {
            return 0;
        }

        int nivelPai = Math.max(pai.getNivel(), 0);
        int quantidade = 0;

        for (int i = indicePai + 1; i < respostas.size(); i++) {
            RespostaForum candidata = respostas.get(i);
            if (candidata == null) {
                continue;
            }

            int nivelCandidata = Math.max(candidata.getNivel(), 0);
            if (nivelCandidata <= nivelPai) {
                break;
            }

            if (nivelCandidata == nivelPai + 1) {
                quantidade++;
            }
        }

        return quantidade;
    }

    private static void adicionarIdentidade(Set<String> identidades, String valor) {
        String normalizado = normalizarIdentidade(valor);
        if (!normalizado.isEmpty()) {
            identidades.add(normalizado);
        }
    }

    private static String criarChaveDaConta(Context context, String prefixo, String idObjeto) {
        return prefixo + identidadeContaAtual(context) + "_" + normalizarIdentidade(idObjeto);
    }

    private static String identidadeContaAtual(Context context) {
        SessionManager sessionManager = new SessionManager(context);
        String email = normalizarIdentidade(sessionManager.getEmailUsuario());
        if (!email.isEmpty()) {
            return email;
        }

        String username = normalizarIdentidade(sessionManager.getUsernameAutorForum());
        if (!username.isEmpty()) {
            return username;
        }

        return "anon";
    }

    private static String extrairUsuarioDoEmail(String email) {
        if (email == null) {
            return "";
        }

        int indiceArroba = email.indexOf('@');
        if (indiceArroba <= 0) {
            return "";
        }

        return email.substring(0, indiceArroba);
    }

    private static String normalizarIdentidade(String valor) {
        if (valor == null) {
            return "";
        }

        return valor.trim()
                .replace("@", "")
                .toLowerCase(Locale.ROOT);
    }

    private static void criarCanal(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) {
            return;
        }

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Forum e pacotes",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("Avisos sobre novas publicacoes, respostas, curtidas e interesses.");
        manager.createNotificationChannel(channel);
    }

    @SuppressLint("MissingPermission")
    private static void enviarNotificacao(Context context, int id, String titulo, String texto) {
        Intent intent = new Intent(context, ForumActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        enviarNotificacao(context, id, titulo, texto, intent);
    }

    @SuppressLint("MissingPermission")
    private static void enviarNotificacao(Context context, int id, String titulo, String texto, Intent intent) {
        criarCanal(context);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(context, id, intent, flags);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_chat)
                .setColor(ContextCompat.getColor(context, R.color.brand_blue))
                .setContentTitle(titulo)
                .setContentText(texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(context).notify(id, builder.build());
    }

    private static String textoSeguro(String valor, String fallback) {
        if (valor == null || valor.trim().isEmpty()) {
            return fallback;
        }

        return valor.trim();
    }

    private static boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
