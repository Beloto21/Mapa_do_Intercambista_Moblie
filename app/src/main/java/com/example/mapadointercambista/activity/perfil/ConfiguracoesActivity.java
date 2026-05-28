package com.example.mapadointercambista.activity.perfil;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.util.AppNotificationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.TransitionHelper;

public class ConfiguracoesActivity extends AppCompatActivity {

    private static final String PREF_CONFIG = "configuracoes_app";

    private static final String KEY_IDIOMA = "idioma";
    private static final String KEY_NOTIFICACOES = "notificacoes";
    private static final String KEY_CIDADE = "cidade";
    private static final String KEY_ACESSIBILIDADE = "acessibilidade";
    private static final String KEY_PERFIL_VISIVEL = "perfil_visivel";
    private static final String KEY_MOSTRAR_EMAIL = "mostrar_email";
    private static final String KEY_RELOGIN_APP = "relogin_app";
    private static final String KEY_BLOQUEAR_SCREENSHOT = "bloquear_screenshot";

    private SessionManager sessionManager;
    private SharedPreferences prefs;

    private TextView textoTituloConfiguracoes;
    private TextView textoSubtituloConfiguracoes;
    private TextView textoTituloLocalizacaoConfiguracoes;
    private TextView textoTituloPrivacidadeConfiguracoes;

    private TextView textoValorIdioma;
    private TextView textoValorNotificacoes;
    private TextView textoValorLocalizacao;
    private TextView textoValorAcessibilidade;
    private TextView textoValorPrivacidade;
    private TextView textoValorSeguranca;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        sessionManager = new SessionManager(this);
        prefs = getSharedPreferences(PREF_CONFIG, MODE_PRIVATE);

        AppSettingsUtils.aplicarIdioma(this);
        setContentView(R.layout.activity_configuracoes);
        AppSettingsUtils.aplicarPreferencias(this);
        aplicarLayoutPadrao();
        inicializarViews();
        configurarAcoes();
        atualizarTextoPorTipoConta();
        atualizarResumoConfiguracoes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppSettingsUtils.aplicarPreferencias(this);
        aplicarLayoutPadrao();
        atualizarTextoPorTipoConta();
        atualizarResumoConfiguracoes();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            aplicarLayoutPadrao();
        }
    }

    private void inicializarViews() {
        textoTituloConfiguracoes = findViewById(R.id.textoTituloConfiguracoes);
        textoSubtituloConfiguracoes = findViewById(R.id.textoSubtituloConfiguracoes);
        textoTituloLocalizacaoConfiguracoes = findViewById(R.id.textoTituloLocalizacaoConfiguracoes);
        textoTituloPrivacidadeConfiguracoes = findViewById(R.id.textoTituloPrivacidadeConfiguracoes);

        textoValorIdioma = findViewById(R.id.textoValorIdiomaConfiguracoes);
        textoValorNotificacoes = findViewById(R.id.textoValorNotificacoesConfiguracoes);
        textoValorLocalizacao = findViewById(R.id.textoValorLocalizacaoConfiguracoes);
        textoValorAcessibilidade = findViewById(R.id.textoValorAcessibilidadeConfiguracoes);
        textoValorPrivacidade = findViewById(R.id.textoValorPrivacidadeConfiguracoes);
        textoValorSeguranca = findViewById(R.id.textoValorSegurancaConfiguracoes);
    }

    private void configurarAcoes() {
        findViewById(R.id.botaoVoltarConfiguracoes).setOnClickListener(v -> {
            finish();
            TransitionHelper.slideBack(this);
        });

        findViewById(R.id.itemIdiomaConfiguracoes).setOnClickListener(v -> abrirDialogIdioma());
        findViewById(R.id.itemNotificacoesConfiguracoes).setOnClickListener(v -> abrirDialogNotificacoes());
        findViewById(R.id.itemLocalizacaoConfiguracoes).setOnClickListener(v -> abrirDialogCidade());
        findViewById(R.id.itemAcessibilidadeConfiguracoes).setOnClickListener(v -> abrirDialogAcessibilidade());
        findViewById(R.id.itemPrivacidadeConfiguracoes).setOnClickListener(v -> abrirDialogPrivacidade());
        findViewById(R.id.itemSegurancaConfiguracoes).setOnClickListener(v -> abrirDialogSeguranca());

        findViewById(R.id.itemTermosConfiguracoes).setOnClickListener(v -> {
            startActivity(new Intent(this, TermosUsoActivity.class));
            TransitionHelper.slideForward(this);
        });

        findViewById(R.id.itemSuporteConfiguracoes).setOnClickListener(v -> {
            startActivity(new Intent(this, SuporteActivity.class));
            TransitionHelper.slideForward(this);
        });
    }

    private void atualizarTextoPorTipoConta() {
        boolean agencia = sessionManager != null
                && sessionManager.estaLogado()
                && sessionManager.isContaAgencia();

        if (agencia) {
            textoTituloConfiguracoes.setText(R.string.settings_title_agency);
            textoSubtituloConfiguracoes.setText(R.string.settings_subtitle_agency);
            textoTituloLocalizacaoConfiguracoes.setText(R.string.settings_location_agency);
            textoTituloPrivacidadeConfiguracoes.setText(R.string.settings_privacy_agency);
            return;
        }

        textoTituloConfiguracoes.setText(R.string.settings_title);
        textoSubtituloConfiguracoes.setText(R.string.settings_subtitle);
        textoTituloLocalizacaoConfiguracoes.setText(R.string.settings_location);
        textoTituloPrivacidadeConfiguracoes.setText(R.string.settings_privacy);
    }

    private void atualizarResumoConfiguracoes() {
        textoValorIdioma.setText(getIdiomaSelecionadoLabel());
        textoValorNotificacoes.setText(getNotificacoesSelecionadasLabel());
        textoValorLocalizacao.setText(getCidadeSelecionadaLabel());
        textoValorAcessibilidade.setText(getAcessibilidadeSelecionadaLabel());
        textoValorPrivacidade.setText(getPrivacidadeSelecionadaLabel());
        textoValorSeguranca.setText(getSegurancaSelecionadaLabel());
    }

    private void abrirDialogIdioma() {
        abrirDialogOpcoes(
                getString(R.string.language_dialog_title),
                getString(R.string.language_dialog_subtitle),
                new String[]{
                        getString(R.string.language_pt_br),
                        getString(R.string.language_en),
                        getString(R.string.language_es)
                },
                new String[]{"pt-BR", "en", "es"},
                prefs.getString(KEY_IDIOMA, "pt-BR"),
                valor -> {
                    prefs.edit().putString(KEY_IDIOMA, valor).apply();
                    AppSettingsUtils.aplicarIdioma(this);
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, getString(R.string.settings_language_saved), Toast.LENGTH_SHORT).show();
                    recreate();
                }
        );
    }

    private void abrirDialogNotificacoes() {
        boolean agencia = isAgencia();

        String opcao1 = agencia
                ? getString(R.string.notifications_all_agency)
                : getString(R.string.notifications_all);
        String opcao2 = getString(R.string.notifications_important);
        String opcao3 = getString(R.string.notifications_none);

        abrirDialogOpcoes(
                getString(R.string.notifications_dialog_title),
                getString(R.string.notifications_dialog_subtitle),
                new String[]{opcao1, opcao2, opcao3},
                new String[]{"todas", "importantes", "nenhuma"},
                prefs.getString(KEY_NOTIFICACOES, "todas"),
                valor -> {
                    prefs.edit().putString(KEY_NOTIFICACOES, valor).apply();
                    if (!"nenhuma".equals(valor)) {
                        AppNotificationUtils.garantirPermissaoNotificacoes(this);
                    } else {
                        AppNotificationUtils.cancelarNotificacoes(this);
                    }
                    AppSettingsUtils.aplicarPreferencias(this);
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, getString(R.string.settings_notifications_saved), Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogCidade() {
        View view = getLayoutInflater().inflate(R.layout.dialog_input_simples, null);
        EditText input = view.findViewById(R.id.inputDialogSimples);

        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});
        input.setHint(isAgencia() ? R.string.location_hint_agency : R.string.location_hint);
        input.setText(prefs.getString(KEY_CIDADE, ""));

        new AlertDialog.Builder(this)
                .setTitle(isAgencia() ? R.string.location_dialog_title_agency : R.string.location_dialog_title)
                .setView(view)
                .setNegativeButton(R.string.action_cancel, null)
                .setNeutralButton(R.string.action_clear, (dialog, which) -> {
                    prefs.edit().remove(KEY_CIDADE).apply();
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, getString(R.string.location_removed), Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String cidade = InputSecurityUtils.sanitizeUserText(input.getText().toString());

                    if (cidade.length() < 2) {
                        Toast.makeText(this, getString(R.string.location_invalid), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.containsSuspiciousPattern(cidade)) {
                        Toast.makeText(this, getString(R.string.content_invalid), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    prefs.edit().putString(KEY_CIDADE, cidade).apply();

                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, getString(R.string.location_saved), Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void abrirDialogAcessibilidade() {
        abrirDialogOpcoes(
                getString(R.string.accessibility_dialog_title),
                getString(R.string.accessibility_dialog_subtitle),
                new String[]{
                        getString(R.string.accessibility_default),
                        getString(R.string.accessibility_large_text),
                        getString(R.string.accessibility_high_contrast)
                },
                new String[]{"padrao", "texto_ampliado", "alto_contraste"},
                prefs.getString(KEY_ACESSIBILIDADE, "padrao"),
                valor -> {
                    prefs.edit().putString(KEY_ACESSIBILIDADE, valor).apply();
                    AppSettingsUtils.aplicarPreferencias(this);
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, getString(R.string.settings_accessibility_saved), Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogPrivacidade() {
        boolean agencia = isAgencia();

        String opcao1 = agencia
                ? getString(R.string.privacy_profile_visible_email_agency)
                : getString(R.string.privacy_profile_visible_email);

        String opcao2 = agencia
                ? getString(R.string.privacy_profile_visible_no_email_agency)
                : getString(R.string.privacy_profile_visible_no_email);

        String opcao3 = agencia
                ? getString(R.string.privacy_profile_private_agency)
                : getString(R.string.privacy_profile_private);

        String valorAtual = getValorPrivacidadeAtual();

        abrirDialogOpcoes(
                agencia ? getString(R.string.settings_privacy_agency) : getString(R.string.settings_privacy),
                getString(R.string.privacy_dialog_subtitle),
                new String[]{opcao1, opcao2, opcao3},
                new String[]{"visivel_email", "visivel_sem_email", "privado"},
                valorAtual,
                valor -> {
                    boolean novoPerfilVisivel = !"privado".equals(valor);
                    boolean novoMostrarEmail = "visivel_email".equals(valor);

                    prefs.edit()
                            .putBoolean(KEY_PERFIL_VISIVEL, novoPerfilVisivel)
                            .putBoolean(KEY_MOSTRAR_EMAIL, novoMostrarEmail)
                            .apply();

                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, getString(R.string.settings_privacy_saved), Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogSeguranca() {
        String valorAtual = getValorSegurancaAtual();

        abrirDialogOpcoes(
                getString(R.string.security_dialog_title),
                getString(R.string.security_dialog_subtitle),
                new String[]{
                        getString(R.string.security_default),
                        getString(R.string.security_strong),
                        getString(R.string.security_max)
                },
                new String[]{"padrao", "reforcado", "maximo"},
                valorAtual,
                valor -> {
                    boolean novoRelogin = false;
                    boolean novoBloquearScreenshot = false;

                    if ("reforcado".equals(valor)) {
                        novoRelogin = true;
                    } else if ("maximo".equals(valor)) {
                        novoRelogin = true;
                        novoBloquearScreenshot = true;
                    }

                    prefs.edit()
                            .putBoolean(KEY_RELOGIN_APP, novoRelogin)
                            .putBoolean(KEY_BLOQUEAR_SCREENSHOT, novoBloquearScreenshot)
                            .apply();

                    AppSettingsUtils.aplicarProtecaoDeTela(this);
                    atualizarResumoConfiguracoes();

                    Toast.makeText(this, getString(R.string.settings_security_saved), Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogOpcoes(String tituloDialog,
                                   String tituloInterno,
                                   String[] labels,
                                   String[] valores,
                                   String valorAtual,
                                   OpcaoSelecionadaCallback callback) {
        if (labels == null || valores == null || labels.length != 3 || valores.length != 3) {
            Toast.makeText(this, getString(R.string.settings_invalid_options), Toast.LENGTH_SHORT).show();
            return;
        }

        View view = getLayoutInflater().inflate(R.layout.dialog_opcoes_radio, null);

        TextView titulo = view.findViewById(R.id.textoTituloDialogOpcoes);
        RadioButton radioOpcao1 = view.findViewById(R.id.radioOpcao1Dialog);
        RadioButton radioOpcao2 = view.findViewById(R.id.radioOpcao2Dialog);
        RadioButton radioOpcao3 = view.findViewById(R.id.radioOpcao3Dialog);

        titulo.setText(tituloInterno);

        radioOpcao1.setText(labels[0]);
        radioOpcao2.setText(labels[1]);
        radioOpcao3.setText(labels[2]);

        RadioButton[] radios = new RadioButton[]{radioOpcao1, radioOpcao2, radioOpcao3};

        int selecionado = 0;

        for (int i = 0; i < valores.length; i++) {
            if (valores[i].equals(valorAtual)) {
                selecionado = i;
                break;
            }
        }

        aplicarSelecaoUnica(radios, selecionado);

        View.OnClickListener selecionarUnico = v -> {
            if (v == radioOpcao1) {
                aplicarSelecaoUnica(radios, 0);
            } else if (v == radioOpcao2) {
                aplicarSelecaoUnica(radios, 1);
            } else if (v == radioOpcao3) {
                aplicarSelecaoUnica(radios, 2);
            }
        };

        radioOpcao1.setOnClickListener(selecionarUnico);
        radioOpcao2.setOnClickListener(selecionarUnico);
        radioOpcao3.setOnClickListener(selecionarUnico);

        new AlertDialog.Builder(this)
                .setTitle(tituloDialog)
                .setView(view)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    int indexSelecionado = obterIndiceSelecionado(radios);
                    callback.onSelecionado(valores[indexSelecionado]);
                })
                .show();
    }

    private void aplicarSelecaoUnica(RadioButton[] radios, int selecionado) {
        for (int i = 0; i < radios.length; i++) {
            radios[i].setChecked(i == selecionado);
        }
    }

    private int obterIndiceSelecionado(RadioButton[] radios) {
        for (int i = 0; i < radios.length; i++) {
            if (radios[i].isChecked()) {
                return i;
            }
        }

        return 0;
    }

    private String getIdiomaSelecionadoLabel() {
        String idioma = prefs.getString(KEY_IDIOMA, "pt-BR");

        switch (idioma) {
            case "en":
                return getString(R.string.language_en);
            case "es":
                return getString(R.string.language_es);
            case "pt-BR":
            default:
                return getString(R.string.language_pt_br);
        }
    }

    private String getNotificacoesSelecionadasLabel() {
        String notificacoes = prefs.getString(KEY_NOTIFICACOES, "todas");

        switch (notificacoes) {
            case "importantes":
                return getString(R.string.notifications_important);
            case "nenhuma":
                return getString(R.string.notifications_none);
            case "todas":
            default:
                return getString(R.string.notifications_all);
        }
    }

    private String getCidadeSelecionadaLabel() {
        String cidade = prefs.getString(KEY_CIDADE, "");
        return cidade == null || cidade.trim().isEmpty() ? getString(R.string.location_not_defined) : cidade.trim();
    }

    private String getAcessibilidadeSelecionadaLabel() {
        String acessibilidade = prefs.getString(KEY_ACESSIBILIDADE, "padrao");

        switch (acessibilidade) {
            case "texto_ampliado":
                return getString(R.string.accessibility_large_text);
            case "alto_contraste":
                return getString(R.string.accessibility_high_contrast);
            case "padrao":
            default:
                return getString(R.string.accessibility_default);
        }
    }

    private String getPrivacidadeSelecionadaLabel() {
        boolean perfilVisivel = prefs.getBoolean(KEY_PERFIL_VISIVEL, true);
        boolean mostrarEmail = prefs.getBoolean(KEY_MOSTRAR_EMAIL, false);
        boolean agencia = isAgencia();

        if (!perfilVisivel) {
            return agencia
                    ? getString(R.string.privacy_summary_private_agency)
                    : getString(R.string.privacy_summary_private);
        }

        if (mostrarEmail) {
            return agencia
                    ? getString(R.string.privacy_summary_email_agency)
                    : getString(R.string.privacy_summary_email);
        }

        return agencia
                ? getString(R.string.privacy_summary_no_email_agency)
                : getString(R.string.privacy_summary_no_email);
    }

    private String getSegurancaSelecionadaLabel() {
        boolean relogin = prefs.getBoolean(KEY_RELOGIN_APP, false);
        boolean bloquearScreenshot = prefs.getBoolean(KEY_BLOQUEAR_SCREENSHOT, false);

        if (relogin && bloquearScreenshot) {
            return getString(R.string.security_max_summary);
        }

        if (relogin) {
            return getString(R.string.security_strong);
        }

        return getString(R.string.security_default);
    }

    private String getValorPrivacidadeAtual() {
        boolean perfilVisivel = prefs.getBoolean(KEY_PERFIL_VISIVEL, true);
        boolean mostrarEmail = prefs.getBoolean(KEY_MOSTRAR_EMAIL, false);

        if (!perfilVisivel) {
            return "privado";
        }

        if (mostrarEmail) {
            return "visivel_email";
        }

        return "visivel_sem_email";
    }

    private String getValorSegurancaAtual() {
        boolean relogin = prefs.getBoolean(KEY_RELOGIN_APP, false);
        boolean bloquearScreenshot = prefs.getBoolean(KEY_BLOQUEAR_SCREENSHOT, false);

        if (relogin && bloquearScreenshot) {
            return "maximo";
        }

        if (relogin) {
            return "reforcado";
        }

        return "padrao";
    }

    private void aplicarProtecaoDeTela() {
        boolean bloquearScreenshot = getSharedPreferences(PREF_CONFIG, MODE_PRIVATE)
                .getBoolean(KEY_BLOQUEAR_SCREENSHOT, false);

        if (bloquearScreenshot) {
            getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
            );
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    private void aplicarLayoutPadrao() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    private boolean isAgencia() {
        return sessionManager != null
                && sessionManager.estaLogado()
                && sessionManager.isContaAgencia();
    }

    private interface OpcaoSelecionadaCallback {
        void onSelecionado(String valor);
    }
}
