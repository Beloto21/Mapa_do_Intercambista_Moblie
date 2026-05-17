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
        setContentView(R.layout.activity_configuracoes);

        sessionManager = new SessionManager(this);
        prefs = getSharedPreferences(PREF_CONFIG, MODE_PRIVATE);

        aplicarProtecaoDeTela();
        aplicarLayoutPadrao();
        inicializarViews();
        configurarAcoes();
        atualizarTextoPorTipoConta();
        atualizarResumoConfiguracoes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarProtecaoDeTela();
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
            textoTituloConfiguracoes.setText("Configurações da agência");
            textoSubtituloConfiguracoes.setText("Controle preferências comerciais, privacidade e segurança da conta");
            textoTituloLocalizacaoConfiguracoes.setText("Cidade sede");
            textoTituloPrivacidadeConfiguracoes.setText("Privacidade comercial");
            return;
        }

        textoTituloConfiguracoes.setText("Configurações");
        textoSubtituloConfiguracoes.setText("Personalize o aplicativo do seu jeito");
        textoTituloLocalizacaoConfiguracoes.setText("Localização");
        textoTituloPrivacidadeConfiguracoes.setText("Privacidade");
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
                "Idioma",
                "Escolha o idioma",
                new String[]{"Português - Brasil", "English", "Español"},
                new String[]{"pt-BR", "en", "es"},
                prefs.getString(KEY_IDIOMA, "pt-BR"),
                valor -> {
                    prefs.edit().putString(KEY_IDIOMA, valor).apply();
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, "Idioma salvo com sucesso.", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogNotificacoes() {
        boolean agencia = isAgencia();

        String opcao1 = agencia ? "Todas as notificações comerciais" : "Todas";
        String opcao2 = "Somente importantes";
        String opcao3 = "Nenhuma";

        abrirDialogOpcoes(
                "Notificações",
                "Escolha o tipo de notificações",
                new String[]{opcao1, opcao2, opcao3},
                new String[]{"todas", "importantes", "nenhuma"},
                prefs.getString(KEY_NOTIFICACOES, "todas"),
                valor -> {
                    prefs.edit().putString(KEY_NOTIFICACOES, valor).apply();
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, "Preferência de notificações salva.", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogCidade() {
        View view = getLayoutInflater().inflate(R.layout.dialog_input_simples, null);
        EditText input = view.findViewById(R.id.inputDialogSimples);

        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});
        input.setHint(isAgencia() ? "Digite a cidade sede da agência" : "Digite sua cidade");
        input.setText(prefs.getString(KEY_CIDADE, ""));

        new AlertDialog.Builder(this)
                .setTitle(isAgencia() ? "Cidade sede" : "Selecionar cidade")
                .setView(view)
                .setNegativeButton("Cancelar", null)
                .setNeutralButton("Limpar", (dialog, which) -> {
                    prefs.edit().remove(KEY_CIDADE).apply();
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, "Localização removida.", Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String cidade = InputSecurityUtils.sanitizeUserText(input.getText().toString());

                    if (cidade.length() < 2) {
                        Toast.makeText(this, "Digite uma cidade válida.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (InputSecurityUtils.containsSuspiciousPattern(cidade)) {
                        Toast.makeText(this, "Conteúdo inválido detectado.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    prefs.edit().putString(KEY_CIDADE, cidade).apply();

                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, "Localização salva com sucesso.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void abrirDialogAcessibilidade() {
        abrirDialogOpcoes(
                "Acessibilidade",
                "Escolha o modo de acessibilidade",
                new String[]{"Padrão", "Texto ampliado", "Alto contraste"},
                new String[]{"padrao", "texto_ampliado", "alto_contraste"},
                prefs.getString(KEY_ACESSIBILIDADE, "padrao"),
                valor -> {
                    prefs.edit().putString(KEY_ACESSIBILIDADE, valor).apply();
                    atualizarResumoConfiguracoes();
                    Toast.makeText(this, "Preferência de acessibilidade salva.", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogPrivacidade() {
        boolean agencia = isAgencia();

        String opcao1 = agencia
                ? "Perfil comercial visível e mostrar e-mail"
                : "Perfil visível e mostrar e-mail";

        String opcao2 = agencia
                ? "Perfil comercial visível sem mostrar e-mail"
                : "Perfil visível sem mostrar e-mail";

        String opcao3 = agencia
                ? "Perfil comercial mais privado"
                : "Perfil mais privado";

        String valorAtual = getValorPrivacidadeAtual();

        abrirDialogOpcoes(
                agencia ? "Privacidade comercial" : "Privacidade",
                "Escolha a visibilidade do perfil",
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
                    Toast.makeText(this, "Preferências de privacidade salvas.", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void abrirDialogSeguranca() {
        String valorAtual = getValorSegurancaAtual();

        abrirDialogOpcoes(
                "Segurança",
                "Escolha o modo de segurança",
                new String[]{
                        "Padrão",
                        "Reforçado",
                        "Máximo - bloqueia capturas de tela"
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

                    aplicarProtecaoDeTela();
                    atualizarResumoConfiguracoes();

                    Toast.makeText(this, "Preferências de segurança salvas.", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "Opções inválidas.", Toast.LENGTH_SHORT).show();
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
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (dialog, which) -> {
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
                return "English";
            case "es":
                return "Español";
            case "pt-BR":
            default:
                return "Português - Brasil";
        }
    }

    private String getNotificacoesSelecionadasLabel() {
        String notificacoes = prefs.getString(KEY_NOTIFICACOES, "todas");

        switch (notificacoes) {
            case "importantes":
                return "Somente importantes";
            case "nenhuma":
                return "Nenhuma";
            case "todas":
            default:
                return "Todas";
        }
    }

    private String getCidadeSelecionadaLabel() {
        String cidade = prefs.getString(KEY_CIDADE, "");
        return cidade == null || cidade.trim().isEmpty() ? "Não definida" : cidade.trim();
    }

    private String getAcessibilidadeSelecionadaLabel() {
        String acessibilidade = prefs.getString(KEY_ACESSIBILIDADE, "padrao");

        switch (acessibilidade) {
            case "texto_ampliado":
                return "Texto ampliado";
            case "alto_contraste":
                return "Alto contraste";
            case "padrao":
            default:
                return "Padrão";
        }
    }

    private String getPrivacidadeSelecionadaLabel() {
        boolean perfilVisivel = prefs.getBoolean(KEY_PERFIL_VISIVEL, true);
        boolean mostrarEmail = prefs.getBoolean(KEY_MOSTRAR_EMAIL, false);
        boolean agencia = isAgencia();

        if (!perfilVisivel) {
            return agencia ? "Comercial mais privado" : "Perfil mais privado";
        }

        if (mostrarEmail) {
            return agencia ? "Comercial com e-mail" : "Perfil visível com e-mail";
        }

        return agencia ? "Comercial sem e-mail" : "Perfil visível sem e-mail";
    }

    private String getSegurancaSelecionadaLabel() {
        boolean relogin = prefs.getBoolean(KEY_RELOGIN_APP, false);
        boolean bloquearScreenshot = prefs.getBoolean(KEY_BLOQUEAR_SCREENSHOT, false);

        if (relogin && bloquearScreenshot) {
            return "Máximo";
        }

        if (relogin) {
            return "Reforçado";
        }

        return "Padrão";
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