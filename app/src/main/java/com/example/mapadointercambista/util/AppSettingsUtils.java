package com.example.mapadointercambista.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.mapadointercambista.R;

public final class AppSettingsUtils {

    public static final String PREF_CONFIG = "configuracoes_app";
    public static final String KEY_IDIOMA = "idioma";
    public static final String KEY_NOTIFICACOES = "notificacoes";
    public static final String KEY_ACESSIBILIDADE = "acessibilidade";
    public static final String KEY_MOSTRAR_EMAIL = "mostrar_email";
    public static final String KEY_BLOQUEAR_SCREENSHOT = "bloquear_screenshot";

    private static final String ACESSIBILIDADE_TEXTO_AMPLIADO = "texto_ampliado";
    private static final String ACESSIBILIDADE_ALTO_CONTRASTE = "alto_contraste";

    private AppSettingsUtils() {
    }

    public static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_CONFIG, Context.MODE_PRIVATE);
    }

    public static void aplicarPreferencias(Activity activity) {
        if (activity == null) {
            return;
        }

        aplicarIdioma(activity);
        aplicarProtecaoDeTela(activity);
        aplicarAcessibilidade(activity);
    }

    public static void aplicarIdioma(Context context) {
        if (context == null) {
            return;
        }

        String idioma = getPrefs(context).getString(KEY_IDIOMA, "pt-BR");
        if (idioma == null || idioma.trim().isEmpty()) {
            idioma = "pt-BR";
        }

        LocaleListCompat locales = LocaleListCompat.forLanguageTags(idioma);
        String atual = AppCompatDelegate.getApplicationLocales().toLanguageTags();

        if (!idioma.equalsIgnoreCase(atual)) {
            AppCompatDelegate.setApplicationLocales(locales);
        }
    }

    public static void aplicarProtecaoDeTela(Activity activity) {
        if (activity == null) {
            return;
        }

        boolean bloquearScreenshot = getPrefs(activity)
                .getBoolean(KEY_BLOQUEAR_SCREENSHOT, false);

        Window window = activity.getWindow();
        if (bloquearScreenshot) {
            window.setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
            );
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    public static void aplicarAcessibilidade(Activity activity) {
        if (activity == null) {
            return;
        }

        String acessibilidade = getPrefs(activity).getString(KEY_ACESSIBILIDADE, "padrao");
        float escalaTexto = ACESSIBILIDADE_TEXTO_AMPLIADO.equals(acessibilidade) ? 1.10f : 1f;

        View content = activity.findViewById(android.R.id.content);
        aplicarEscalaTexto(content, escalaTexto);

        if (ACESSIBILIDADE_ALTO_CONTRASTE.equals(acessibilidade)) {
            activity.getWindow().setStatusBarColor(Color.BLACK);
            activity.getWindow().setNavigationBarColor(Color.BLACK);
        } else {
            activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
            activity.getWindow().setNavigationBarColor(Color.TRANSPARENT);
        }
    }

    public static boolean deveMostrarEmail(Context context) {
        return context != null && getPrefs(context).getBoolean(KEY_MOSTRAR_EMAIL, false);
    }

    public static boolean notificacoesAtivas(Context context) {
        if (context == null) {
            return false;
        }

        String notificacoes = getPrefs(context).getString(KEY_NOTIFICACOES, "todas");
        return !"nenhuma".equals(notificacoes);
    }

    public static boolean notificacoesImportantes(Context context) {
        if (context == null) {
            return false;
        }

        String notificacoes = getPrefs(context).getString(KEY_NOTIFICACOES, "todas");
        return "importantes".equals(notificacoes);
    }

    private static void aplicarEscalaTexto(View view, float escala) {
        if (view == null) {
            return;
        }

        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            Object tag = textView.getTag(R.id.tag_original_text_size_px);
            float tamanhoOriginalPx;

            if (tag instanceof Float) {
                tamanhoOriginalPx = (Float) tag;
            } else {
                tamanhoOriginalPx = textView.getTextSize();
                textView.setTag(R.id.tag_original_text_size_px, tamanhoOriginalPx);
            }

            textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, tamanhoOriginalPx * escala);
        }

        if (!(view instanceof ViewGroup)) {
            return;
        }

        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            aplicarEscalaTexto(group.getChildAt(i), escala);
        }
    }
}
