package com.example.mapadointercambista.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.mapadointercambista.R;
import com.google.android.material.imageview.ShapeableImageView;

public class AvatarImageUtils {

    private AvatarImageUtils() {
    }

    public static void carregarAvatarOuInicial(Context context,
                                               ShapeableImageView imageView,
                                               String fotoUri,
                                               String nome,
                                               int tamanhoPx) {
        if (context == null || imageView == null) {
            return;
        }

        imageView.setImageTintList(null);
        Glide.with(context).clear(imageView);

        String fotoSegura = fotoUri != null ? fotoUri.trim() : "";

        if (deveUsarAvatarInicial(fotoSegura)) {
            aplicarInicial(context, imageView, nome, tamanhoPx);
            return;
        }

        Uri uri = Uri.parse(fotoSegura);
        if (!isFonteImagemPermitida(uri)) {
            aplicarInicial(context, imageView, nome, tamanhoPx);
            return;
        }

        Glide.with(context)
                .load(uri)
                .circleCrop()
                .dontAnimate()
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e,
                                                Object model,
                                                Target<Drawable> target,
                                                boolean isFirstResource) {
                        aplicarInicial(context, imageView, nome, tamanhoPx);
                        return true;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource,
                                                   Object model,
                                                   Target<Drawable> target,
                                                   DataSource dataSource,
                                                   boolean isFirstResource) {
                        return false;
                    }
                })
                .into(imageView);
    }

    private static boolean deveUsarAvatarInicial(String fotoUri) {
        if (fotoUri == null || fotoUri.trim().isEmpty()) {
            return true;
        }

        String valor = fotoUri.trim().toLowerCase(java.util.Locale.ROOT);

        return valor.contains("default-profile")
                || valor.endsWith("/uploads/intercambista/default-profile/png")
                || valor.endsWith("/uploads/intercambista/default-profile")
                || valor.equals("null")
                || valor.equals("undefined");
    }

    private static boolean isFonteImagemPermitida(Uri uri) {
        if (uri == null || uri.getScheme() == null) {
            return false;
        }

        String scheme = uri.getScheme().toLowerCase(java.util.Locale.ROOT);
        return "https".equals(scheme)
                || "content".equals(scheme)
                || "file".equals(scheme);
    }

    private static void aplicarInicial(Context context,
                                       ShapeableImageView imageView,
                                       String nome,
                                       int tamanhoPx) {
        Bitmap avatar = AvatarUtils.criarAvatarComInicial(context, nome, tamanhoPx);

        if (avatar != null) {
            imageView.setImageBitmap(avatar);
        } else {
            imageView.setImageResource(R.drawable.ic_user);
        }
    }
}
