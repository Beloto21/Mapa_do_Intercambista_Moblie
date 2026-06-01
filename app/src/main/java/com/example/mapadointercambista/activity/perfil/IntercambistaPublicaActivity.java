package com.example.mapadointercambista.activity.perfil;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.dto.response.IntercambistaResponseDto;
import com.example.mapadointercambista.model.forum.ForumStorage;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.AvatarImageUtils;
import com.example.mapadointercambista.util.ForumApiMapper;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class IntercambistaPublicaActivity extends AppCompatActivity {

    public static final String EXTRA_USERNAME = "extra_username_intercambista";
    public static final String EXTRA_EMAIL = "extra_email_intercambista";
    public static final String EXTRA_NOME = "extra_nome_intercambista";
    public static final String EXTRA_FOTO = "extra_foto_intercambista";

    private ShapeableImageView imagemPerfilPublico;
    private TextView textoNomePerfilPublico;
    private TextView textoUsernamePerfilPublico;
    private TextView textoDescricaoPerfilPublico;
    private TextView textoPostsPerfilPublico;
    private TextView textoAvaliacoesPerfilPublico;
    private TextView textoStatusPerfilPublico;

    private String username = "";
    private String email = "";
    private String nome = "";
    private String foto = "";
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_intercambista_publica);

        aplicarModoPadrao();
        AppSettingsUtils.aplicarPreferencias(this);
        sessionManager = new SessionManager(this);
        lerExtras();
        inicializarViews();
        preencherDadosLocais();
        carregarDadosApiSePossivel();

        findViewById(R.id.botaoVoltarPerfilPublico).setOnClickListener(v -> {
            finish();
            TransitionHelper.slideBack(this);
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_forum);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoPadrao();
        AppSettingsUtils.aplicarPreferencias(this);
    }

    private void lerExtras() {
        if (getIntent() == null) {
            return;
        }

        username = textoSeguro(getIntent().getStringExtra(EXTRA_USERNAME));
        email = textoSeguro(getIntent().getStringExtra(EXTRA_EMAIL));
        nome = textoSeguro(getIntent().getStringExtra(EXTRA_NOME));
        foto = textoSeguro(getIntent().getStringExtra(EXTRA_FOTO));
    }

    private void inicializarViews() {
        imagemPerfilPublico = findViewById(R.id.imagemPerfilPublico);
        textoNomePerfilPublico = findViewById(R.id.textoNomePerfilPublico);
        textoUsernamePerfilPublico = findViewById(R.id.textoUsernamePerfilPublico);
        textoDescricaoPerfilPublico = findViewById(R.id.textoDescricaoPerfilPublico);
        textoPostsPerfilPublico = findViewById(R.id.textoPostsPerfilPublico);
        textoAvaliacoesPerfilPublico = findViewById(R.id.textoAvaliacoesPerfilPublico);
        textoStatusPerfilPublico = findViewById(R.id.textoStatusPerfilPublico);
    }

    private void preencherDadosLocais() {
        if (isPerfilDoUsuarioLogado() && !AppSettingsUtils.perfilPublicoVisivel(this)) {
            preencherPerfilPrivado();
            return;
        }

        String nomeExibicao = !nome.isEmpty() ? nome : "Intercambista";

        textoNomePerfilPublico.setText(nomeExibicao);
        textoUsernamePerfilPublico.setText(!username.isEmpty() ? "@" + username : "Perfil público");
        textoDescricaoPerfilPublico.setText("Participante da comunidade Mapa do Intercambista.");
        textoStatusPerfilPublico.setText(username.isEmpty()
                ? "Dados públicos limitados"
                : "Perfil de intercambista");

        AvatarImageUtils.carregarAvatarOuInicial(
                this,
                imagemPerfilPublico,
                foto,
                nomeExibicao,
                128
        );

        calcularResumoLocal();
    }

    private void carregarDadosApiSePossivel() {
        if (username.isEmpty()
                || (isPerfilDoUsuarioLogado() && !AppSettingsUtils.perfilPublicoVisivel(this))) {
            return;
        }

        ApiClient.getApiService(this)
                .getIntercambista(username)
                .enqueue(new Callback<IntercambistaResponseDto>() {
                    @Override
                    public void onResponse(Call<IntercambistaResponseDto> call,
                                           Response<IntercambistaResponseDto> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        IntercambistaResponseDto dto = response.body();

                        if (dto.getNome() != null && !dto.getNome().trim().isEmpty()) {
                            nome = dto.getNome().trim();
                        }

                        if (dto.getUsername() != null && !dto.getUsername().trim().isEmpty()) {
                            username = dto.getUsername().trim();
                        }

                        if (dto.getUrlFotoPerfil() != null && !dto.getUrlFotoPerfil().trim().isEmpty()) {
                            foto = ForumApiMapper.normalizarUrlArquivoApi(dto.getUrlFotoPerfil());
                        }

                        preencherDadosLocais();
                    }

                    @Override
                    public void onFailure(Call<IntercambistaResponseDto> call, Throwable t) {
                        Toast.makeText(
                                IntercambistaPublicaActivity.this,
                                "Exibindo dados disponíveis localmente.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    private void calcularResumoLocal() {
        int posts = 0;

        List<PostForum> todosPosts = new ForumStorage(this).carregarPosts();

        for (PostForum post : todosPosts) {
            if (post == null) {
                continue;
            }

            boolean mesmoUsername = !username.isEmpty()
                    && post.getAutorEmail() != null
                    && post.getAutorEmail().equalsIgnoreCase(username);

            boolean mesmoNome = !nome.isEmpty()
                    && post.getAutorNome() != null
                    && post.getAutorNome().equalsIgnoreCase(nome);

            if (mesmoUsername || mesmoNome) {
                posts++;
            }
        }

        textoPostsPerfilPublico.setText(String.valueOf(posts));
        textoAvaliacoesPerfilPublico.setText("—");
    }

    private void preencherPerfilPrivado() {
        textoNomePerfilPublico.setText("Perfil privado");
        textoUsernamePerfilPublico.setText("");
        textoDescricaoPerfilPublico.setText("Este intercambista optou por manter o perfil mais reservado.");
        textoStatusPerfilPublico.setText("Privado");
        textoPostsPerfilPublico.setText("—");
        textoAvaliacoesPerfilPublico.setText("—");
        imagemPerfilPublico.setImageResource(R.drawable.ic_user);
    }

    private boolean isPerfilDoUsuarioLogado() {
        if (sessionManager == null || !sessionManager.estaLogado() || sessionManager.isContaAgencia()) {
            return false;
        }

        String emailLogado = textoSeguro(sessionManager.getEmailUsuario());
        String usernameLogado = textoSeguro(sessionManager.getUsernameUsuario());

        return (!email.isEmpty() && email.equalsIgnoreCase(emailLogado))
                || (!username.isEmpty() && username.equalsIgnoreCase(usernameLogado));
    }

    private String textoSeguro(String valor) {
        return valor != null ? valor.trim() : "";
    }

    private void aplicarModoPadrao() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}
