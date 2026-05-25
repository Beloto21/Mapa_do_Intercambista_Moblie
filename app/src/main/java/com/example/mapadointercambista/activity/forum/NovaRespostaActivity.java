package com.example.mapadointercambista.activity.forum;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.dto.request.RespostaRequestDto;
import com.example.mapadointercambista.dto.response.RespostaResponseDto;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.forum.RespostaForum;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.KeyboardUtils;
import com.example.mapadointercambista.util.TimeUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NovaRespostaActivity extends AppCompatActivity {

    public static final String EXTRA_POST_ID = "post_id";
    public static final String EXTRA_POST_API = "post_api";
    public static final String EXTRA_POST_OBJ = "post_obj";

    private static final int MAX_RESPOSTA = 300;
    private static final int MIN_RESPOSTA = 2;

    private SessionManager sessionManager;
    private ForumStorage forumStorage;

    private String postId;
    private boolean postApi = false;
    private PostForum postRecebido;

    private EditText inputMensagem;
    private TextView textoContadorMensagem;
    private MaterialButton botaoResponder;

    private boolean respondendo = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nova_resposta);

        aplicarModoImersivo();

        sessionManager = new SessionManager(this);
        forumStorage = new ForumStorage(this);

        lerExtras();

        if (InputSecurityUtils.isNullOrBlank(postId)) {
            Toast.makeText(this, "Publicação inválida.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        garantirPostRecebidoNoStorage();

        initViews();

        KeyboardUtils.aplicarAjusteTeclado(
                this,
                findViewById(R.id.rootNovaResposta),
                findViewById(R.id.scrollNovaResposta)
        );

        configurarLimites();
        configurarContadores();
        configurarEventos();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_forum);
    }

    private void lerExtras() {
        if (getIntent() == null) {
            return;
        }

        postId = getIntent().getStringExtra(EXTRA_POST_ID);
        postApi = getIntent().getBooleanExtra(EXTRA_POST_API, false);

        Object serializable = getIntent().getSerializableExtra(EXTRA_POST_OBJ);

        if (serializable instanceof PostForum) {
            postRecebido = (PostForum) serializable;
        }
    }

    private void garantirPostRecebidoNoStorage() {
        if (postRecebido == null || InputSecurityUtils.isNullOrBlank(postRecebido.getId())) {
            return;
        }

        if (forumStorage.buscarPostPorId(postRecebido.getId()) != null) {
            return;
        }

        forumStorage.adicionarPost(postRecebido);
    }

    private void initViews() {
        ImageView botaoVoltar = findViewById(R.id.botaoVoltarNovaResposta);
        inputMensagem = findViewById(R.id.inputMensagemNovaResposta);
        textoContadorMensagem = findViewById(R.id.textoContadorMensagemNovaResposta);
        botaoResponder = findViewById(R.id.botaoPublicarNovaResposta);

        botaoVoltar.setOnClickListener(v -> {
            finish();
            TransitionHelper.slideBack(this);
        });
    }

    private void configurarLimites() {
        inputMensagem.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(MAX_RESPOSTA)
        });
    }

    private void configurarContadores() {
        textoContadorMensagem.setText("0/" + MAX_RESPOSTA);

        inputMensagem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Sem ação antes da digitação.
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int tamanho = s != null ? s.length() : 0;
                textoContadorMensagem.setText(tamanho + "/" + MAX_RESPOSTA);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Sem ação depois da digitação.
            }
        });
    }

    private void configurarEventos() {
        botaoResponder.setOnClickListener(v -> publicarResposta());
    }

    private void publicarResposta() {
        if (respondendo) {
            return;
        }

        if (!sessionManager.estaLogado()) {
            Toast.makeText(this, "Entre em sua conta para responder.", Toast.LENGTH_SHORT).show();
            return;
        }

        String mensagem = InputSecurityUtils.sanitizeUserText(inputMensagem.getText().toString());

        if (InputSecurityUtils.isNullOrBlank(mensagem)) {
            inputMensagem.setError("Digite uma resposta.");
            inputMensagem.requestFocus();
            return;
        }

        if (mensagem.length() < MIN_RESPOSTA) {
            inputMensagem.setError("Digite uma resposta mais completa.");
            inputMensagem.requestFocus();
            return;
        }

        if (InputSecurityUtils.exceedsMaxLength(mensagem, MAX_RESPOSTA)) {
            inputMensagem.setError("Resposta muito longa.");
            inputMensagem.requestFocus();
            return;
        }

        if (InputSecurityUtils.containsSuspiciousPattern(mensagem)) {
            Toast.makeText(this, "Conteúdo inválido detectado.", Toast.LENGTH_SHORT).show();
            return;
        }

        setRespondendo(true);

        if (postApi && sessionManager.isModoApi()) {
            publicarRespostaApi(mensagem);
        } else {
            publicarRespostaLocal(mensagem);
        }
    }

    private void publicarRespostaApi(String mensagem) {
        String username = sessionManager.getUsernameAutorForum();

        if (InputSecurityUtils.isNullOrBlank(username)) {
            publicarRespostaLocal(mensagem);
            return;
        }

        RespostaRequestDto request = new RespostaRequestDto(username, mensagem);

        ApiClient.getApiService(this)
                .criarRespostaForum(postId, request)
                .enqueue(new Callback<RespostaResponseDto>() {
                    @Override
                    public void onResponse(Call<RespostaResponseDto> call,
                                           Response<RespostaResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            publicarRespostaLocal(mensagem);
                            return;
                        }

                        fecharTeclado();

                        Toast.makeText(
                                NovaRespostaActivity.this,
                                "Resposta publicada com sucesso.",
                                Toast.LENGTH_SHORT
                        ).show();

                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void onFailure(Call<RespostaResponseDto> call, Throwable t) {
                        publicarRespostaLocal(mensagem);
                    }
                });
    }

    private void publicarRespostaLocal(String mensagem) {
        try {
            RespostaForum novaResposta = new RespostaForum(
                    sessionManager.getNomeAutorForum(),
                    sessionManager.getEmailUsuario(),
                    sessionManager.getUsernameAutorForum(),
                    sessionManager.getFotoAutorForum(),
                    sessionManager.isAutorAgenciaForum(),
                    mensagem,
                    TimeUtils.agora(),
                    0,
                    true,
                    false
            );

            boolean sucesso = forumStorage.adicionarResposta(postId, novaResposta);

            if (!sucesso && postRecebido != null && forumStorage.buscarPostPorId(postId) == null) {
                forumStorage.adicionarPost(postRecebido);
                sucesso = forumStorage.adicionarResposta(postId, novaResposta);
            }

            if (sucesso) {
                fecharTeclado();

                Toast.makeText(
                        this,
                        "Resposta publicada com sucesso.",
                        Toast.LENGTH_SHORT
                ).show();

                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(
                        this,
                        "Não foi possível publicar a resposta.",
                        Toast.LENGTH_SHORT
                ).show();

                setRespondendo(false);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Erro ao responder no momento.", Toast.LENGTH_SHORT).show();
            setRespondendo(false);
        }
    }

    private void fecharTeclado() {
        View viewAtual = getCurrentFocus();

        if (viewAtual == null) {
            viewAtual = getWindow().getDecorView();
        }

        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

        if (imm != null) {
            imm.hideSoftInputFromWindow(viewAtual.getWindowToken(), 0);
        }

        inputMensagem.clearFocus();
    }

    private void setRespondendo(boolean respondendo) {
        this.respondendo = respondendo;

        if (botaoResponder != null) {
            botaoResponder.setEnabled(!respondendo);
            botaoResponder.setText(respondendo ? "Respondendo..." : "Responder");
        }

        if (inputMensagem != null) {
            inputMensagem.setEnabled(!respondendo);
        }
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            aplicarModoImersivo();
        }
    }
}