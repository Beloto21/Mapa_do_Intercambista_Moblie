package com.example.mapadointercambista.model.pacote;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

public class PacoteFavoritosStorage {

    private static final String PREF_NAME = "pacotes_favoritos_storage";
    private static final String KEY_PREFIX = "pacotes_favoritos_";

    private final SharedPreferences prefs;
    private final Gson gson;

    public PacoteFavoritosStorage(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    private String getKey(String emailUsuario) {
        String usuario = emailUsuario != null
                ? emailUsuario.trim().toLowerCase(java.util.Locale.ROOT)
                : "anonimo";
        return KEY_PREFIX + usuario;
    }

    public Set<String> carregarFavoritos(String emailUsuario) {
        String json = prefs.getString(getKey(emailUsuario), null);

        if (json == null) {
            return new HashSet<>();
        }

        Type type = new TypeToken<Set<String>>() {}.getType();
        Set<String> favoritos = gson.fromJson(json, type);

        return favoritos != null ? favoritos : new HashSet<>();
    }

    public void salvarFavoritos(String emailUsuario, Set<String> favoritos) {
        prefs.edit()
                .putString(getKey(emailUsuario), gson.toJson(favoritos))
                .apply();
    }

    public boolean isFavorito(String emailUsuario, String pacoteId) {
        return pacoteId != null && carregarFavoritos(emailUsuario).contains(pacoteId);
    }

    public boolean toggleFavorito(String emailUsuario, String pacoteId) {
        Set<String> favoritos = carregarFavoritos(emailUsuario);

        boolean agoraFavorito;
        if (favoritos.contains(pacoteId)) {
            favoritos.remove(pacoteId);
            agoraFavorito = false;
        } else {
            favoritos.add(pacoteId);
            agoraFavorito = true;
        }

        salvarFavoritos(emailUsuario, favoritos);
        return agoraFavorito;
    }
}
