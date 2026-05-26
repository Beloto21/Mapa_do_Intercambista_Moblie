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
import com.example.mapadointercambista.activity.forum.ForumActivity;
import com.example.mapadointercambista.model.forum.PostForum;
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

    private static final int NOTIFICATION_NEW_POSTS = 4101;
    private static final int NOTIFICATION_REPLY_BASE = 4200;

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

    public static void notificarNovaRespostaSeNecessario(Context context,
                                                         PostForum post,
                                                         int quantidadeRespostasAtual) {
        if (context == null || post == null || isBlank(post.getId())) {
            return;
        }

        int quantidadeAtual = Math.max(quantidadeRespostasAtual, 0);
        SharedPreferences prefs = context.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
        String chave = KEY_REPLY_COUNT_PREFIX + post.getId();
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

    private static void adicionarIdentidade(Set<String> identidades, String valor) {
        String normalizado = normalizarIdentidade(valor);
        if (!normalizado.isEmpty()) {
            identidades.add(normalizado);
        }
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
                "Forum e respostas",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("Avisos sobre novas publicacoes e respostas.");
        manager.createNotificationChannel(channel);
    }

    @SuppressLint("MissingPermission")
    private static void enviarNotificacao(Context context, int id, String titulo, String texto) {
        criarCanal(context);

        Intent intent = new Intent(context, ForumActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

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
