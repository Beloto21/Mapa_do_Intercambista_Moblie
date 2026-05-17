package com.example.mapadointercambista.util;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.example.mapadointercambista.R;

public final class AgenciaImageUtils {

    private AgenciaImageUtils() {
    }

    public static void carregarImagemAgencia(Context context,
                                             ImageView imageView,
                                             String fotoUri) {
        if (context == null || imageView == null) {
            return;
        }

        if (fotoUri != null && !fotoUri.trim().isEmpty()) {
            String fotoNormalizada = PacoteApiMapper.normalizarUrlArquivoApi(fotoUri);

            Glide.with(context)
                    .load(Uri.parse(fotoNormalizada))
                    .centerCrop()
                    .placeholder(R.drawable.ic_user)
                    .error(R.drawable.ic_user)
                    .into(imageView);
            return;
        }

        imageView.setImageResource(R.drawable.ic_user);
    }
}