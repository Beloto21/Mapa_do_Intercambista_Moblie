package com.example.mapadointercambista.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

public final class LoginAttemptLimiter {

    private static final String PREF_NAME = "login_attempt_limiter";
    private static final String KEY_ATTEMPTS_PREFIX = "attempts_";
    private static final String KEY_BLOCK_UNTIL_PREFIX = "block_until_";
    private static final int MAX_TENTATIVAS = 3;
    private static final long BLOQUEIO_MILLIS = 15 * 60 * 1000L;

    private LoginAttemptLimiter() {
    }

    public static Estado verificar(Context context, String email) {
        if (context == null) {
            return Estado.liberado(MAX_TENTATIVAS);
        }

        String emailNormalizado = normalizarEmail(email);
        if (emailNormalizado.isEmpty()) {
            return Estado.liberado(MAX_TENTATIVAS);
        }

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        long agora = System.currentTimeMillis();
        long bloqueadoAte = prefs.getLong(KEY_BLOCK_UNTIL_PREFIX + emailNormalizado, 0L);

        if (bloqueadoAte > agora) {
            return Estado.bloqueado(bloqueadoAte - agora);
        }

        if (bloqueadoAte > 0L) {
            limpar(context, emailNormalizado);
        }

        int tentativas = prefs.getInt(KEY_ATTEMPTS_PREFIX + emailNormalizado, 0);
        return Estado.liberado(Math.max(MAX_TENTATIVAS - tentativas, 0));
    }

    public static Estado registrarFalha(Context context, String email) {
        if (context == null) {
            return Estado.liberado(MAX_TENTATIVAS - 1);
        }

        String emailNormalizado = normalizarEmail(email);
        if (emailNormalizado.isEmpty()) {
            return Estado.liberado(MAX_TENTATIVAS - 1);
        }

        Estado estadoAtual = verificar(context, emailNormalizado);
        if (estadoAtual.isBloqueado()) {
            return estadoAtual;
        }

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String chaveTentativas = KEY_ATTEMPTS_PREFIX + emailNormalizado;
        int tentativas = prefs.getInt(chaveTentativas, 0) + 1;

        if (tentativas >= MAX_TENTATIVAS) {
            long bloqueadoAte = System.currentTimeMillis() + BLOQUEIO_MILLIS;
            prefs.edit()
                    .putInt(chaveTentativas, tentativas)
                    .putLong(KEY_BLOCK_UNTIL_PREFIX + emailNormalizado, bloqueadoAte)
                    .apply();
            return Estado.bloqueado(BLOQUEIO_MILLIS);
        }

        prefs.edit().putInt(chaveTentativas, tentativas).apply();
        return Estado.liberado(MAX_TENTATIVAS - tentativas);
    }

    public static void limpar(Context context, String email) {
        if (context == null) {
            return;
        }

        String emailNormalizado = normalizarEmail(email);
        if (emailNormalizado.isEmpty()) {
            return;
        }

        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_ATTEMPTS_PREFIX + emailNormalizado)
                .remove(KEY_BLOCK_UNTIL_PREFIX + emailNormalizado)
                .apply();
    }

    public static String formatarTempo(long millis) {
        long segundos = Math.max(1L, (long) Math.ceil(millis / 1000.0));
        long minutos = segundos / 60L;
        long segundosRestantes = segundos % 60L;

        if (minutos <= 0L) {
            return segundos + "s";
        }

        if (segundosRestantes == 0L) {
            return minutos + "min";
        }

        return minutos + "min " + segundosRestantes + "s";
    }

    private static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static final class Estado {
        private final boolean bloqueado;
        private final long tempoRestanteMillis;
        private final int tentativasRestantes;

        private Estado(boolean bloqueado, long tempoRestanteMillis, int tentativasRestantes) {
            this.bloqueado = bloqueado;
            this.tempoRestanteMillis = Math.max(tempoRestanteMillis, 0L);
            this.tentativasRestantes = Math.max(tentativasRestantes, 0);
        }

        private static Estado bloqueado(long tempoRestanteMillis) {
            return new Estado(true, tempoRestanteMillis, 0);
        }

        private static Estado liberado(int tentativasRestantes) {
            return new Estado(false, 0L, tentativasRestantes);
        }

        public boolean isBloqueado() {
            return bloqueado;
        }

        public long getTempoRestanteMillis() {
            return tempoRestanteMillis;
        }

        public int getTentativasRestantes() {
            return tentativasRestantes;
        }
    }
}
