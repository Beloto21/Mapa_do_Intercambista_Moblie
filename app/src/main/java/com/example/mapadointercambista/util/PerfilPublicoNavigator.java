package com.example.mapadointercambista.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.mapadointercambista.activity.perfil.IntercambistaPublicaActivity;

public class PerfilPublicoNavigator {

    private PerfilPublicoNavigator() {
    }

    public static void abrirPerfilIntercambista(Context context,
                                                String identificador,
                                                String nome,
                                                String fotoUri) {
        if (context == null) {
            return;
        }

        String id = identificador != null ? identificador.trim() : "";
        String nomeSeguro = nome != null ? nome.trim() : "";
        String fotoSegura = fotoUri != null ? fotoUri.trim() : "";

        String username = id.contains("@") ? "" : id;
        String email = id.contains("@") ? id : "";

        if (username.isEmpty() && nomeSeguro.isEmpty()) {
            Toast.makeText(context, "Perfil indisponível no momento.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(context, IntercambistaPublicaActivity.class);
        intent.putExtra(IntercambistaPublicaActivity.EXTRA_USERNAME, username);
        intent.putExtra(IntercambistaPublicaActivity.EXTRA_EMAIL, email);
        intent.putExtra(IntercambistaPublicaActivity.EXTRA_NOME, nomeSeguro);
        intent.putExtra(IntercambistaPublicaActivity.EXTRA_FOTO, fotoSegura);

        context.startActivity(intent);

        if (context instanceof Activity) {
            TransitionHelper.slideForward((Activity) context);
        }
    }
}
