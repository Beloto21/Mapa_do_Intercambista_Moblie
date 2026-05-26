package com.example.mapadointercambista.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

public class ForumReactionStorage {

    public static final String REACAO_NENHUMA = "";
    public static final String REACAO_LIKE = "LIKE";
    public static final String REACAO_DISLIKE = "DISLIKE";

    private static final String PREF_NAME = "forum_reactions_api_v1";
    private static final String PREFIX_POST = "post_";
    private static final String PREFIX_RESPOSTA = "resposta_";
    private static final String PREFIX_POST_AJUSTE_LIKE = "post_ajuste_like_";
    private static final String PREFIX_POST_AJUSTE_DISLIKE = "post_ajuste_dislike_";

    private final SharedPreferences prefs;

    public ForumReactionStorage(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getReacaoPost(String usuarioKey, String postId) {
        return prefs.getString(montarChave(PREFIX_POST, usuarioKey, postId), REACAO_NENHUMA);
    }

    public String getReacaoResposta(String usuarioKey, String respostaId) {
        return prefs.getString(montarChave(PREFIX_RESPOSTA, usuarioKey, respostaId), REACAO_NENHUMA);
    }

    public void salvarReacaoPost(String usuarioKey, String postId, String reacao) {
        salvarReacao(PREFIX_POST, usuarioKey, postId, reacao);
    }

    public void salvarReacaoResposta(String usuarioKey, String respostaId, String reacao) {
        salvarReacao(PREFIX_RESPOSTA, usuarioKey, respostaId, reacao);
    }

    public int getAjusteLikePost(String usuarioKey, String postId) {
        return getAjuste(PREFIX_POST_AJUSTE_LIKE, usuarioKey, postId);
    }

    public int getAjusteDislikePost(String usuarioKey, String postId) {
        return getAjuste(PREFIX_POST_AJUSTE_DISLIKE, usuarioKey, postId);
    }

    public void salvarAjusteLikePost(String usuarioKey, String postId, int ajuste) {
        salvarAjuste(PREFIX_POST_AJUSTE_LIKE, usuarioKey, postId, ajuste);
    }

    public void salvarAjusteDislikePost(String usuarioKey, String postId, int ajuste) {
        salvarAjuste(PREFIX_POST_AJUSTE_DISLIKE, usuarioKey, postId, ajuste);
    }

    public boolean usuarioJaReagiuPost(String usuarioKey, String postId) {
        return !REACAO_NENHUMA.equals(getReacaoPost(usuarioKey, postId));
    }

    public boolean usuarioJaReagiuResposta(String usuarioKey, String respostaId) {
        return !REACAO_NENHUMA.equals(getReacaoResposta(usuarioKey, respostaId));
    }

    private void salvarReacao(String prefixo, String usuarioKey, String itemId, String reacao) {
        String chave = montarChave(prefixo, usuarioKey, itemId);

        if (chave.isEmpty()) {
            return;
        }

        String valorSeguro = reacao != null ? reacao.trim().toUpperCase(Locale.ROOT) : REACAO_NENHUMA;

        if (!REACAO_LIKE.equals(valorSeguro) && !REACAO_DISLIKE.equals(valorSeguro)) {
            valorSeguro = REACAO_NENHUMA;
        }

        prefs.edit().putString(chave, valorSeguro).apply();
    }

    private int getAjuste(String prefixo, String usuarioKey, String itemId) {
        String chave = montarChave(prefixo, usuarioKey, itemId);
        return chave.isEmpty() ? 0 : prefs.getInt(chave, 0);
    }

    private void salvarAjuste(String prefixo, String usuarioKey, String itemId, int ajuste) {
        String chave = montarChave(prefixo, usuarioKey, itemId);

        if (chave.isEmpty()) {
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        if (ajuste == 0) {
            editor.remove(chave);
        } else {
            editor.putInt(chave, ajuste);
        }
        editor.apply();
    }

    private String montarChave(String prefixo, String usuarioKey, String itemId) {
        String usuario = normalizar(usuarioKey);
        String item = normalizar(itemId);

        if (usuario.isEmpty() || item.isEmpty()) {
            return "";
        }

        return prefixo + usuario + "_" + item;
    }

    private String normalizar(String valor) {
        if (valor == null) {
            return "";
        }

        return valor.trim().toLowerCase(Locale.ROOT);
    }
}
