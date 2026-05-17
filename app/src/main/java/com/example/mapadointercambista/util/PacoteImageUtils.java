package com.example.mapadointercambista.util;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;

public final class PacoteImageUtils {

    private PacoteImageUtils() {
    }

    public static void carregarImagemPacote(Context context,
                                            ImageView imageView,
                                            PacoteIntercambio pacote) {
        if (context == null || imageView == null) {
            return;
        }

        String imagem = pacote != null ? pacote.getImagemUri() : "";

        if (imagem != null && !imagem.trim().isEmpty()) {
            String imagemNormalizada = PacoteApiMapper.normalizarUrlArquivoApi(imagem);

            Glide.with(context)
                    .load(Uri.parse(imagemNormalizada))
                    .centerCrop()
                    .placeholder(R.drawable.ic_world)
                    .error(R.drawable.ic_world)
                    .into(imageView);
            return;
        }

        int drawableId = 0;

        if (pacote != null) {
            drawableId = ImageUtils.getDrawableId(context, pacote.getImagemNome());
        }

        if (drawableId != 0) {
            imageView.setImageResource(drawableId);
        } else {
            imageView.setImageResource(R.drawable.ic_world);
        }
    }
}