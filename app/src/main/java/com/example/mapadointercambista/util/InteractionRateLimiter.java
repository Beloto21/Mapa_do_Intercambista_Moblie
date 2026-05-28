package com.example.mapadointercambista.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class InteractionRateLimiter {

    public static final long COOLDOWN_REACAO_MILLIS = 1500L;

    private static final Map<String, Long> ULTIMA_INTERACAO = new ConcurrentHashMap<>();

    private InteractionRateLimiter() {
    }

    public static boolean podeExecutar(String chave) {
        return podeExecutar(chave, COOLDOWN_REACAO_MILLIS);
    }

    public static boolean podeExecutar(String chave, long cooldownMillis) {
        String chaveSegura = chave != null ? chave.trim() : "";
        if (chaveSegura.isEmpty()) {
            return true;
        }

        long agora = System.currentTimeMillis();
        Long ultimaInteracao = ULTIMA_INTERACAO.get(chaveSegura);

        if (ultimaInteracao != null && agora - ultimaInteracao < cooldownMillis) {
            return false;
        }

        ULTIMA_INTERACAO.put(chaveSegura, agora);
        return true;
    }
}
