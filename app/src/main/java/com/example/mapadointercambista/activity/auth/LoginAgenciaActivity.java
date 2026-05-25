package com.example.mapadointercambista.activity.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.HomeAgenciaActivity;
import com.example.mapadointercambista.dto.request.LoginRequestDto;
import com.example.mapadointercambista.dto.response.AgenciaResponseDto;
import com.example.mapadointercambista.dto.response.LoginResponseDto;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.network.ApiService;
import com.example.mapadointercambista.util.EmailUtils;
import com.example.mapadointercambista.util.FiltroSenha;
import com.example.mapadointercambista.util.KeyboardUtils;
import com.example.mapadointercambista.util.SenhaUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginAgenciaActivity extends AppCompatActivity {

    private static final long DURACAO_TOKEN_API_MILLIS = 4 * 60 * 60 * 1000L;

    private EditText inputEmail;
    private EditText inputSenha;
    private ImageView iconeOlho;
    private MaterialButton botaoEntrar;
    private ScrollView scrollLogin;
    private boolean senhaVisivel = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_agencia);

        aplicarModoImersivo();

        inputEmail = findViewById(R.id.inputEmailLoginAgencia);
        inputSenha = findViewById(R.id.inputSenhaLoginAgencia);
        iconeOlho = findViewById(R.id.iconeOlhoSenhaLoginAgencia);
        botaoEntrar = findViewById(R.id.botaoEntrarLoginAgencia);
        scrollLogin = findViewById(R.id.scrollLoginAgencia);

        KeyboardUtils.aplicarAjusteTeclado(
                this,
                findViewById(R.id.scrollLoginAgencia),
                scrollLogin
        );

        inputSenha.setFilters(new InputFilter[]{
                new InputFilter.LengthFilter(32),
                new FiltroSenha()
        });

        iconeOlho.setOnClickListener(v -> alternarVisibilidadeSenha());

        findViewById(R.id.botaoVoltarLoginAgencia).setOnClickListener(v -> {
            finish();
            TransitionHelper.slideBack(this);
        });

        findViewById(R.id.textoCriarContaAgencia).setOnClickListener(v -> {
            startActivity(new Intent(this, CadastroAgenciaActivity.class));
            TransitionHelper.slideForward(this);
        });

        botaoEntrar.setOnClickListener(v -> validarELogar());
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
    }

    private void validarELogar() {
        String email = inputEmail.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
        String senha = inputSenha.getText().toString();

        if (email.isEmpty()) {
            inputEmail.setError("Digite o e-mail da agência");
            inputEmail.requestFocus();
            return;
        }

        if (!EmailUtils.emailValido(email)) {
            inputEmail.setError("Digite um e-mail válido");
            inputEmail.requestFocus();
            return;
        }

        if (senha.isEmpty()) {
            Toast.makeText(this, "Digite a senha", Toast.LENGTH_SHORT).show();
            inputSenha.requestFocus();
            return;
        }

        if (!SenhaUtils.contemApenasCaracteresPermitidos(senha)) {
            Toast.makeText(this, "A senha contém caracteres inválidos", Toast.LENGTH_SHORT).show();
            inputSenha.requestFocus();
            return;
        }

        tentarLoginApiAgencia(email, senha);
    }

    private void tentarLoginApiAgencia(String email, String senha) {
        setLoading(true);

        SessionManager sessionManager = new SessionManager(this);
        ApiService apiService = ApiClient.getApiService(this);
        LoginRequestDto request = new LoginRequestDto(email, senha);

        apiService.login(request).enqueue(new Callback<LoginResponseDto>() {
            @Override
            public void onResponse(Call<LoginResponseDto> call, Response<LoginResponseDto> response) {
                setLoading(false);

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getToken() != null
                        && !response.body().getToken().trim().isEmpty()) {

                    String token = response.body().getToken().trim();

                    sessionManager.salvarLoginApiAgencia(email, token, DURACAO_TOKEN_API_MILLIS);
                    inputSenha.setText("");

                    solicitarUsernameAgencia(sessionManager);
                    return;
                }

                inputSenha.setText("");
                Toast.makeText(LoginAgenciaActivity.this, "E-mail ou senha inválidos.", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(Call<LoginResponseDto> call, Throwable t) {
                setLoading(false);
                inputSenha.setText("");
                Toast.makeText(
                        LoginAgenciaActivity.this,
                        "Não foi possível conectar à API. Verifique sua internet e tente novamente.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void solicitarUsernameAgencia(SessionManager sessionManager) {
        EditText inputUsername = new EditText(this);
        inputUsername.setHint("Username da agência");
        inputUsername.setSingleLine(true);
        inputUsername.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        inputUsername.setFilters(new InputFilter[]{new InputFilter.LengthFilter(30)});
        inputUsername.setPadding(dpToPx(14), 0, dpToPx(14), 0);
        inputUsername.setBackgroundResource(R.drawable.bg_input);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Confirmar agência")
                .setMessage("Digite o username cadastrado da sua agência para carregar o perfil.")
                .setView(inputUsername)
                .setCancelable(false)
                .setPositiveButton("Continuar", null)
                .setNegativeButton("Sair", (d, which) -> {
                    sessionManager.logout();
                    finish();
                    TransitionHelper.slideBack(this);
                })
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String username = normalizarUsername(inputUsername.getText().toString());

            if (username.length() < 3 || !username.matches("^[a-z0-9._]+$")) {
                inputUsername.setError("Digite um username válido");
                inputUsername.requestFocus();
                return;
            }

            buscarPerfilAgencia(sessionManager, username, dialog);
        }));

        dialog.show();
    }

    private void buscarPerfilAgencia(SessionManager sessionManager, String username, AlertDialog dialog) {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);

        ApiClient.getApiService(this).getAgencia(username).enqueue(new Callback<AgenciaResponseDto>() {
            @Override
            public void onResponse(Call<AgenciaResponseDto> call, Response<AgenciaResponseDto> response) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(LoginAgenciaActivity.this, "Agência não encontrada para esse username.", Toast.LENGTH_LONG).show();
                    return;
                }

                AgenciaResponseDto agencia = response.body();

                sessionManager.salvarPerfilAgenciaApi(
                        agencia.getEmail(),
                        agencia.getUsername(),
                        agencia.getNomeFantasia(),
                        agencia.getRazaoSocial(),
                        agencia.getCnpj()
                );

                dialog.dismiss();

                Toast.makeText(LoginAgenciaActivity.this, "Login da agência realizado com sucesso!", Toast.LENGTH_SHORT).show();
                abrirContaAgencia();
            }

            @Override
            public void onFailure(Call<AgenciaResponseDto> call, Throwable t) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                Toast.makeText(LoginAgenciaActivity.this, "Falha ao carregar dados da agência.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void abrirContaAgencia() {
        Intent intent = new Intent(this, HomeAgenciaActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void alternarVisibilidadeSenha() {
        senhaVisivel = !senhaVisivel;

        if (senhaVisivel) {
            inputSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            iconeOlho.setImageResource(R.drawable.ic_eye_off);
        } else {
            inputSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            iconeOlho.setImageResource(R.drawable.ic_eye);
        }

        inputSenha.setSelection(inputSenha.getText().length());
    }

    private void setLoading(boolean loading) {
        if (isFinishing() || isDestroyed()) return;

        botaoEntrar.setEnabled(!loading);
        botaoEntrar.setText(loading ? "Entrando..." : "Entrar");
        inputEmail.setEnabled(!loading);
        inputSenha.setEnabled(!loading);
        iconeOlho.setEnabled(!loading);
    }

    private String normalizarUsername(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
}