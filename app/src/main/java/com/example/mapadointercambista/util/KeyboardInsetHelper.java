package com.example.mapadointercambista.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class KeyboardInsetHelper {

    private KeyboardInsetHelper() {
        // Classe utilitária
    }

    public static void aplicarAjusteTeclado(View rootView, View contentView) {
        if (rootView == null || contentView == null) {
            return;
        }

        final int paddingLeftOriginal = contentView.getPaddingLeft();
        final int paddingTopOriginal = contentView.getPaddingTop();
        final int paddingRightOriginal = contentView.getPaddingRight();
        final int paddingBottomOriginal = contentView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            boolean tecladoVisivel = insets.isVisible(WindowInsetsCompat.Type.ime());

            int paddingBottom = tecladoVisivel
                    ? paddingBottomOriginal + imeInsets.bottom
                    : paddingBottomOriginal + systemBars.bottom;

            contentView.setPadding(
                    paddingLeftOriginal,
                    paddingTopOriginal,
                    paddingRightOriginal,
                    paddingBottom
            );

            return insets;
        });

        ViewCompat.requestApplyInsets(rootView);
    }
}