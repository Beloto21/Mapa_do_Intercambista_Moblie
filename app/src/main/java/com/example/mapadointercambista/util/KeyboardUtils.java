package com.example.mapadointercambista.util;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ScrollView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

public final class KeyboardUtils {

    private KeyboardUtils() {
    }

    public static void aplicarAjusteTeclado(Activity activity, View rootView, View scrollView) {
        if (activity == null || rootView == null || scrollView == null) {
            return;
        }

        final int paddingBottomOriginal = scrollView.getPaddingBottom();

        if (scrollView instanceof ScrollView) {
            ((ScrollView) scrollView).setClipToPadding(false);
        }

        if (scrollView instanceof NestedScrollView) {
            ((NestedScrollView) scrollView).setClipToPadding(false);
        }

        configurarAutoScrollCampos(activity, scrollView, scrollView);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            boolean tecladoAberto = insets.isVisible(WindowInsetsCompat.Type.ime());

            int bottomInset = tecladoAberto ? imeInsets.bottom : systemBarsInsets.bottom;

            int paddingExtra = tecladoAberto
                    ? dpToPx(scrollView, 180)
                    : dpToPx(scrollView, 24);

            scrollView.setPadding(
                    scrollView.getPaddingLeft(),
                    scrollView.getPaddingTop(),
                    scrollView.getPaddingRight(),
                    paddingBottomOriginal + bottomInset + paddingExtra
            );

            if (tecladoAberto) {
                View focoAtual = activity.getCurrentFocus();

                if (focoAtual != null) {
                    scrollView.postDelayed(() -> rolarCampoParaAreaVisivel(scrollView, focoAtual), 180);
                }
            }

            return insets;
        });

        ViewCompat.requestApplyInsets(rootView);
    }

    public static void aplicarAjusteTecladoEmViewFixa(Activity activity, View rootView, View viewFixa) {
        if (activity == null || rootView == null || viewFixa == null) {
            return;
        }

        final ViewGroup.LayoutParams paramsOriginais = viewFixa.getLayoutParams();

        if (!(paramsOriginais instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }

        final int margemBottomOriginal = ((ViewGroup.MarginLayoutParams) paramsOriginais).bottomMargin;

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            boolean tecladoAberto = insets.isVisible(WindowInsetsCompat.Type.ime());

            int bottomInset = tecladoAberto ? imeInsets.bottom : systemBarsInsets.bottom;

            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) viewFixa.getLayoutParams();
            params.bottomMargin = margemBottomOriginal + bottomInset;
            viewFixa.setLayoutParams(params);

            viewFixa.setTranslationY(0);

            return insets;
        });

        ViewCompat.requestApplyInsets(rootView);
    }

    private static void configurarAutoScrollCampos(Activity activity, View scrollView, View root) {
        if (root instanceof EditText) {
            root.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    scrollView.postDelayed(() -> rolarCampoParaAreaVisivel(scrollView, v), 220);
                }
            });

            root.setOnClickListener(v ->
                    scrollView.postDelayed(() -> rolarCampoParaAreaVisivel(scrollView, v), 220)
            );

            return;
        }

        if (!(root instanceof ViewGroup)) {
            return;
        }

        ViewGroup grupo = (ViewGroup) root;

        for (int i = 0; i < grupo.getChildCount(); i++) {
            configurarAutoScrollCampos(activity, scrollView, grupo.getChildAt(i));
        }
    }

    private static void rolarCampoParaAreaVisivel(View scrollView, View campoFocado) {
        int campoTop = calcularPosicaoRelativa(scrollView, campoFocado);
        int campoBottom = campoTop + campoFocado.getHeight();

        int alturaVisivel = scrollView.getHeight()
                - scrollView.getPaddingTop()
                - scrollView.getPaddingBottom();

        int margemSegura = dpToPx(scrollView, 120);

        int destino = campoBottom - alturaVisivel + margemSegura;

        if (destino < 0) {
            destino = Math.max(campoTop - dpToPx(scrollView, 80), 0);
        }

        if (scrollView instanceof ScrollView) {
            ((ScrollView) scrollView).smoothScrollTo(0, destino);
            return;
        }

        if (scrollView instanceof NestedScrollView) {
            ((NestedScrollView) scrollView).smoothScrollTo(0, destino);
        }
    }

    private static int calcularPosicaoRelativa(View ancestor, View descendant) {
        int y = 0;
        View atual = descendant;

        while (atual != null && atual != ancestor) {
            y += atual.getTop();

            if (atual.getParent() instanceof View) {
                atual = (View) atual.getParent();
            } else {
                break;
            }
        }

        return y;
    }

    private static int dpToPx(View view, int dp) {
        return Math.round(dp * view.getResources().getDisplayMetrics().density);
    }
}