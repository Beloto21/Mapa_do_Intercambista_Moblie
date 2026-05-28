package com.example.mapadointercambista.activity.pacotes;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.AgenciaPublicaActivity;
import com.example.mapadointercambista.activity.agencia.CriarPacoteAgenciaActivity;
import com.example.mapadointercambista.activity.agencia.HomeAgenciaActivity;
import com.example.mapadointercambista.adapter.pacote.AvaliacaoPacoteAdapter;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.model.pacote.AvaliacaoPacote;
import com.example.mapadointercambista.model.pacote.PacoteFavoritosStorage;
import com.example.mapadointercambista.model.pacote.PacoteInteresseStorage;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AgenciaImageUtils;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.PacoteImageUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TimeUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalhePacoteActivity extends AppCompatActivity {

    private PacoteIntercambio pacoteAtual;
    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;
    private PacoteFavoritosStorage pacoteFavoritosStorage;
    private PacoteInteresseStorage pacoteInteresseStorage;

    private ImageView imagemPacoteDetalhe;
    private ImageView botaoVoltarDetalhePacote;

    private TextView textoTituloPacoteDetalhe;
    private TextView textoLocalPacoteDetalhe;
    private TextView textoAgenciaPacoteDetalhe;
    private TextView textoPrecoPacoteDetalhe;
    private TextView textoDuracaoPacoteDetalhe;
    private TextView textoIdiomaPacoteDetalhe;
    private TextView textoTipoPacoteDetalhe;
    private TextView textoDescricaoPacoteDetalhe;
    private TextView textoResumoAvaliacoesPacote;
    private TextView textoStatusPacoteDetalhe;

    private RatingBar ratingPacoteDetalhe;

    private View cardAgenciaPacoteDetalhe;
    private ImageView imagemAgenciaPacoteDetalhe;
    private TextView textoNomeAgenciaPacoteDetalhe;
    private TextView textoUsernameAgenciaPacoteDetalhe;

    private MaterialButton botaoTenhoInteressePacote;
    private MaterialButton botaoFavoritarPacote;
    private MaterialButton botaoVerDestinoRelacionado;
    private MaterialButton botaoAvaliarPacote;
    private MaterialButton botaoEditarPacoteDetalhe;
    private MaterialButton botaoAlterarStatusPacoteDetalhe;

    private View containerAcoesAgenciaPacote;

    private RecyclerView listaAvaliacoesPacote;
    private TextView textoResumoListaAvaliacoesPacote;
    private TextView textoVazioAvaliacoesPacote;

    private AvaliacaoPacoteAdapter avaliacaoPacoteAdapter;
    private final List<AvaliacaoPacote> avaliacoesPacote = new ArrayList<>();

    private boolean publicandoAvaliacao = false;
    private boolean carregandoApi = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalhe_pacote);

        sessionManager = new SessionManager(this);
        pacoteStorage = new PacoteStorage(this);
        pacoteFavoritosStorage = new PacoteFavoritosStorage(this);
        pacoteInteresseStorage = new PacoteInteresseStorage(this);

        pacoteAtual = (PacoteIntercambio) getIntent().getSerializableExtra("pacote");

        if (pacoteAtual == null) {
            Toast.makeText(this, "Pacote não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
        inicializarViews();
        configurarListaAvaliacoes();
        registrarVisualizacaoPacote();
        preencherDadosPacote();
        configurarAcoes();
        aplicarMicrointeracoes();
        carregarPacoteAtualizadoDaApiSePossivel();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_mundo);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);

        atualizarComCopiaLocalSeExistir();
        preencherDadosPacote();
        carregarAvaliacoesPacote();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            aplicarModoImersivo();
        }
    }

    private void inicializarViews() {
        imagemPacoteDetalhe = findViewById(R.id.imagemPacoteDetalhe);
        botaoVoltarDetalhePacote = findViewById(R.id.botaoVoltarDetalhePacote);

        cardAgenciaPacoteDetalhe = findViewById(R.id.cardAgenciaPacoteDetalhe);
        imagemAgenciaPacoteDetalhe = findViewById(R.id.imagemAgenciaPacoteDetalhe);
        textoNomeAgenciaPacoteDetalhe = findViewById(R.id.textoNomeAgenciaPacoteDetalhe);
        textoUsernameAgenciaPacoteDetalhe = findViewById(R.id.textoUsernameAgenciaPacoteDetalhe);

        textoTituloPacoteDetalhe = findViewById(R.id.textoTituloPacoteDetalhe);
        textoLocalPacoteDetalhe = findViewById(R.id.textoLocalPacoteDetalhe);
        textoAgenciaPacoteDetalhe = findViewById(R.id.textoAgenciaPacoteDetalhe);
        textoPrecoPacoteDetalhe = findViewById(R.id.textoPrecoPacoteDetalhe);
        textoDuracaoPacoteDetalhe = findViewById(R.id.textoDuracaoPacoteDetalhe);
        textoIdiomaPacoteDetalhe = findViewById(R.id.textoIdiomaPacoteDetalhe);
        textoTipoPacoteDetalhe = findViewById(R.id.textoTipoPacoteDetalhe);
        textoDescricaoPacoteDetalhe = findViewById(R.id.textoDescricaoPacoteDetalhe);
        textoResumoAvaliacoesPacote = findViewById(R.id.textoResumoAvaliacoesPacote);
        textoStatusPacoteDetalhe = findViewById(R.id.textoStatusPacoteDetalhe);

        ratingPacoteDetalhe = findViewById(R.id.ratingPacoteDetalhe);

        botaoTenhoInteressePacote = findViewById(R.id.botaoTenhoInteressePacote);
        botaoFavoritarPacote = findViewById(R.id.botaoFavoritarPacote);
        botaoVerDestinoRelacionado = findViewById(R.id.botaoVerDestinoRelacionado);
        botaoAvaliarPacote = findViewById(R.id.botaoAvaliarPacote);
        botaoEditarPacoteDetalhe = findViewById(R.id.botaoEditarPacoteDetalhe);
        botaoAlterarStatusPacoteDetalhe = findViewById(R.id.botaoAlterarStatusPacoteDetalhe);

        containerAcoesAgenciaPacote = findViewById(R.id.containerAcoesAgenciaPacote);

        listaAvaliacoesPacote = findViewById(R.id.listaAvaliacoesPacote);
        textoResumoListaAvaliacoesPacote = findViewById(R.id.textoResumoListaAvaliacoesPacote);
        textoVazioAvaliacoesPacote = findViewById(R.id.textoVazioAvaliacoesPacote);
    }

    private void configurarListaAvaliacoes() {
        listaAvaliacoesPacote.setLayoutManager(new LinearLayoutManager(this));
        listaAvaliacoesPacote.setHasFixedSize(false);
        listaAvaliacoesPacote.setItemViewCacheSize(8);
        listaAvaliacoesPacote.setItemAnimator(null);

        avaliacaoPacoteAdapter = new AvaliacaoPacoteAdapter(this, avaliacoesPacote);
        listaAvaliacoesPacote.setAdapter(avaliacaoPacoteAdapter);

        carregarAvaliacoesPacote();
    }

    private void carregarPacoteAtualizadoDaApiSePossivel() {
        if (pacoteAtual == null || isBlank(pacoteAtual.getId())) {
            return;
        }

        if (isPacoteLocal(pacoteAtual)) {
            return;
        }

        if (carregandoApi) {
            return;
        }

        carregandoApi = true;

        ApiClient.getApiService(this).getPacotePorId(pacoteAtual.getId())
                .enqueue(new Callback<DestinoResponseDto>() {
                    @Override
                    public void onResponse(Call<DestinoResponseDto> call,
                                           Response<DestinoResponseDto> response) {
                        carregandoApi = false;

                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        PacoteIntercambio pacoteApi = PacoteApiMapper.mapear(response.body());

                        if (pacoteApi == null) {
                            return;
                        }

                        aplicarDadosEnriquecidos(pacoteApi, pacoteAtual);

                        PacoteIntercambio pacoteLocal = pacoteStorage.buscarPacotePorId(pacoteApi.getId());

                        if (pacoteLocal != null) {
                            aplicarDadosEnriquecidos(pacoteApi, pacoteLocal);
                        }

                        pacoteAtual = pacoteApi;

                        if (!isFinishing() && !isDestroyed()) {
                            preencherDadosPacote();
                            carregarAvaliacoesPacote();
                        }
                    }

                    @Override
                    public void onFailure(Call<DestinoResponseDto> call, Throwable t) {
                        carregandoApi = false;
                    }
                });
    }

    private void atualizarComCopiaLocalSeExistir() {
        if (pacoteAtual == null || isBlank(pacoteAtual.getId())) {
            return;
        }

        PacoteIntercambio pacoteLocal = pacoteStorage.buscarPacotePorId(pacoteAtual.getId());

        if (pacoteLocal != null) {
            aplicarDadosEnriquecidos(pacoteAtual, pacoteLocal);
        }
    }

    private void aplicarDadosEnriquecidos(PacoteIntercambio destino,
                                          PacoteIntercambio origem) {
        if (destino == null || origem == null) {
            return;
        }

        if (isBlank(destino.getTitulo()) && !isBlank(origem.getTitulo())) {
            destino.setTitulo(origem.getTitulo());
        }

        if (isBlank(destino.getPais()) && !isBlank(origem.getPais())) {
            destino.setPais(origem.getPais());
        }

        if (isBlank(destino.getCidade()) && !isBlank(origem.getCidade())) {
            destino.setCidade(origem.getCidade());
        }

        if (isBlank(destino.getDestinoId()) && !isBlank(origem.getDestinoId())) {
            destino.setDestinoId(origem.getDestinoId());
        }

        if (isBlank(destino.getIdioma()) && !isBlank(origem.getIdioma())) {
            destino.setIdioma(origem.getIdioma());
        }

        if (isBlank(destino.getTipoPrograma()) && !isBlank(origem.getTipoPrograma())) {
            destino.setTipoPrograma(origem.getTipoPrograma());
        }

        if (isBlank(destino.getDuracao()) && !isBlank(origem.getDuracao())) {
            destino.setDuracao(origem.getDuracao());
        }

        if (isBlank(destino.getAgenciaNome()) && !isBlank(origem.getAgenciaNome())) {
            destino.setAgenciaNome(origem.getAgenciaNome());
        }

        if (isBlank(destino.getAgenciaUsername()) && !isBlank(origem.getAgenciaUsername())) {
            destino.setAgenciaUsername(origem.getAgenciaUsername());
        }

        if (isBlank(destino.getAgenciaEmail()) && !isBlank(origem.getAgenciaEmail())) {
            destino.setAgenciaEmail(origem.getAgenciaEmail());
        }

        if (isBlank(destino.getAgenciaFotoUri()) && !isBlank(origem.getAgenciaFotoUri())) {
            destino.setAgenciaFotoUri(origem.getAgenciaFotoUri());
        }

        if (isBlank(destino.getImagemUri()) && !isBlank(origem.getImagemUri())) {
            destino.setImagemUri(origem.getImagemUri());
        }

        if (isBlank(destino.getPrecoFormatado()) && !isBlank(origem.getPrecoFormatado())) {
            destino.setPrecoFormatado(origem.getPrecoFormatado());
        }

        if (isBlank(destino.getDescricao()) && !isBlank(origem.getDescricao())) {
            destino.setDescricao(origem.getDescricao());
        }

        destino.setAtivo(origem.isAtivo());
        destino.setVisualizacoes(Math.max(destino.getVisualizacoes(), origem.getVisualizacoes()));

        if (origem.getListaAvaliacoes() != null && !origem.getListaAvaliacoes().isEmpty()) {
            destino.setListaAvaliacoes(origem.getListaAvaliacoes());
        }
    }

    private void registrarVisualizacaoPacote() {
        if (pacoteAtual == null || isBlank(pacoteAtual.getId())) {
            return;
        }

        if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager)) {
            return;
        }

        garantirPacoteExisteLocalmente(pacoteAtual);

        boolean registrado = pacoteStorage.registrarVisualizacao(pacoteAtual.getId());

        if (registrado) {
            PacoteIntercambio atualizado = pacoteStorage.buscarPacotePorId(pacoteAtual.getId());

            if (atualizado != null) {
                aplicarDadosEnriquecidos(pacoteAtual, atualizado);
            }
        }
    }

    private void carregarAvaliacoesPacote() {
        avaliacoesPacote.clear();

        if (pacoteAtual != null && pacoteAtual.getListaAvaliacoes() != null) {
            avaliacoesPacote.addAll(pacoteAtual.getListaAvaliacoes());
        }

        avaliacaoPacoteAdapter.notifyDataSetChanged();
        atualizarEstadoAvaliacoesPacote();
    }

    private void atualizarEstadoAvaliacoesPacote() {
        int quantidade = avaliacoesPacote.size();

        if (quantidade == 0) {
            listaAvaliacoesPacote.setVisibility(View.GONE);
            textoVazioAvaliacoesPacote.setVisibility(View.VISIBLE);
            textoResumoListaAvaliacoesPacote.setText("Nenhuma avaliação publicada ainda");
            return;
        }

        listaAvaliacoesPacote.setVisibility(View.VISIBLE);
        textoVazioAvaliacoesPacote.setVisibility(View.GONE);

        textoResumoListaAvaliacoesPacote.setText(
                quantidade == 1
                        ? "1 avaliação publicada"
                        : quantidade + " avaliações publicadas"
        );
    }

    private void preencherDadosPacote() {
        if (pacoteAtual == null) {
            return;
        }

        PacoteImageUtils.carregarImagemPacote(this, imagemPacoteDetalhe, pacoteAtual);

        textoTituloPacoteDetalhe.setText(textoSeguro(
                pacoteAtual.getTitulo(),
                AppSettingsUtils.traduzir(this, "Pacote de intercambio")
        ));
        textoLocalPacoteDetalhe.setText(montarLocalPacote());
        textoAgenciaPacoteDetalhe.setText(AppSettingsUtils.traduzirFormatado(
                this,
                "Agencia: %s",
                "Agency: %s",
                "Agencia: %s",
                textoSeguro(pacoteAtual.getAgenciaNome(), AppSettingsUtils.traduzir(this, "Agencia parceira"))
        ));
        textoPrecoPacoteDetalhe.setText(textoSeguro(
                pacoteAtual.getPrecoFormatado(),
                AppSettingsUtils.traduzir(this, "Preco sob consulta")
        ));

        textoDuracaoPacoteDetalhe.setText(textoSeguro(pacoteAtual.getDuracao(), "Consulte"));
        textoIdiomaPacoteDetalhe.setText(textoSeguro(pacoteAtual.getIdioma(), "Consulte"));
        textoTipoPacoteDetalhe.setText(textoSeguro(pacoteAtual.getTipoPrograma(), "Intercâmbio"));

        textoDescricaoPacoteDetalhe.setText(textoSeguro(
                pacoteAtual.getDescricao(),
                "Descrição do pacote indisponível no momento."
        ));

        preencherDadosAgenciaDoPacote();

        if (botaoVerDestinoRelacionado != null) {
            botaoVerDestinoRelacionado.setVisibility(View.GONE);
        }

        ratingPacoteDetalhe.setRating(pacoteAtual.getNota());

        textoResumoAvaliacoesPacote.setText(String.format(
                Locale.getDefault(),
                "%.1f • %d avaliações",
                pacoteAtual.getNota(),
                pacoteAtual.getAvaliacoes()
        ));

        textoStatusPacoteDetalhe.setText(AppSettingsUtils.traduzir(
                this,
                pacoteAtual.isAtivo() ? "Ativo" : "Indisponivel"
        ));

        configurarVisibilidadeAcoesPorPerfil();
        atualizarBotaoFavoritoPacote();
    }

    private void preencherDadosAgenciaDoPacote() {
        if (pacoteAtual == null) {
            return;
        }

        String nomeAgencia = textoSeguro(
                pacoteAtual.getAgenciaNome(),
                "Agência parceira"
        );

        String usernameAgencia = textoSeguro(
                pacoteAtual.getAgenciaUsername(),
                ""
        );

        boolean agenciaLogada = sessionManager.estaLogado() && sessionManager.isContaAgencia();
        boolean propriaAgencia = agenciaLogada
                && PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager);

        textoNomeAgenciaPacoteDetalhe.setText(nomeAgencia);

        if (propriaAgencia) {
            textoUsernameAgenciaPacoteDetalhe.setText("Seu painel da agência");
        } else if (usernameAgencia.isEmpty()) {
            textoUsernameAgenciaPacoteDetalhe.setText("Perfil da agência");
        } else {
            textoUsernameAgenciaPacoteDetalhe.setText("@" + usernameAgencia);
        }

        AgenciaImageUtils.carregarImagemAgencia(
                this,
                imagemAgenciaPacoteDetalhe,
                pacoteAtual.getAgenciaFotoUri()
        );

        cardAgenciaPacoteDetalhe.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            if (usernameAgencia.isEmpty()) {
                Toast.makeText(this, "Perfil da agência indisponível no momento.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (propriaAgencia) {
                Intent intent = new Intent(this, HomeAgenciaActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                TransitionHelper.slideForward(this);
                return;
            }

            Intent intent = new Intent(this, AgenciaPublicaActivity.class);
            intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_USERNAME, usernameAgencia);
            intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_NOME, pacoteAtual.getAgenciaNome());
            intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_EMAIL, pacoteAtual.getAgenciaEmail());
            intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_FOTO, pacoteAtual.getAgenciaFotoUri());

            startActivity(intent);
            TransitionHelper.slideForward(this);
        });

        AnimationUtils.applyPressAnimation(cardAgenciaPacoteDetalhe);
    }

    private void configurarVisibilidadeAcoesPorPerfil() {
        boolean agenciaLogada = sessionManager.estaLogado() && sessionManager.isContaAgencia();
        boolean agenciaDona = PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager);
        boolean pacoteAtivo = pacoteAtual != null && pacoteAtual.isAtivo();

        containerAcoesAgenciaPacote.setVisibility(agenciaDona ? View.VISIBLE : View.GONE);

        if (agenciaDona) {
            botaoTenhoInteressePacote.setEnabled(false);
            botaoTenhoInteressePacote.setText(AppSettingsUtils.traduzir(this, "Seu pacote"));
            botaoFavoritarPacote.setVisibility(View.GONE);

            botaoAvaliarPacote.setVisibility(View.GONE);
            botaoAlterarStatusPacoteDetalhe.setText(pacoteAtivo ? "Desativar" : "Ativar");
            return;
        }

        if (agenciaLogada) {
            botaoTenhoInteressePacote.setEnabled(false);
            botaoTenhoInteressePacote.setText(AppSettingsUtils.traduzir(this, "Disponivel para intercambistas"));
            botaoFavoritarPacote.setVisibility(View.GONE);
            botaoAvaliarPacote.setVisibility(View.GONE);
            return;
        }

        botaoAvaliarPacote.setVisibility(View.VISIBLE);
        botaoFavoritarPacote.setVisibility(View.VISIBLE);

        if (!pacoteAtivo) {
            botaoTenhoInteressePacote.setEnabled(false);
            botaoTenhoInteressePacote.setText(AppSettingsUtils.traduzir(this, "Pacote indisponivel"));
            return;
        }

        botaoTenhoInteressePacote.setEnabled(true);
        botaoTenhoInteressePacote.setText(AppSettingsUtils.traduzir(this, "Tenho interesse"));
    }

    private void configurarAcoes() {
        botaoVoltarDetalhePacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        botaoTenhoInteressePacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            if (pacoteAtual == null || !pacoteAtual.isAtivo()) {
                Toast.makeText(this, "Este pacote está indisponível no momento.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta de intercambista para demonstrar interesse.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (sessionManager.isContaAgencia()) {
                Toast.makeText(this, "Agências não podem demonstrar interesse em pacotes.", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean interesseRegistrado = pacoteInteresseStorage.registrarInteresse(pacoteAtual, sessionManager);
            String mensagem = interesseRegistrado
                    ? "Interesse registrado! A agencia sera notificada."
                    : "Voce ja demonstrou interesse neste pacote.";
            Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
        });

        botaoFavoritarPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            alternarFavoritoPacote();
        });

        botaoAvaliarPacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirDialogNovaAvaliacaoPacote();
        });

        botaoEditarPacoteDetalhe.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager)) {
                Toast.makeText(this, "Você não tem permissão para editar este pacote.", Toast.LENGTH_SHORT).show();
                return;
            }

            garantirPacoteExisteLocalmente(pacoteAtual);

            Intent intent = new Intent(this, CriarPacoteAgenciaActivity.class);
            intent.putExtra(CriarPacoteAgenciaActivity.EXTRA_MODO_EDICAO, true);
            intent.putExtra(CriarPacoteAgenciaActivity.EXTRA_PACOTE_ID, pacoteAtual.getId());
            startActivity(intent);
            TransitionHelper.slideForward(this);
        });

        botaoAlterarStatusPacoteDetalhe.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            confirmarAlteracaoStatusPacote();
        });
    }

    private void abrirDialogNovaAvaliacaoPacote() {
        if (!sessionManager.estaLogado()) {
            Toast.makeText(this, "Entre em sua conta para avaliar o pacote.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sessionManager.isContaAgencia()) {
            Toast.makeText(this, "Agências não podem avaliar pacotes como intercambistas.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pacoteAtual == null || publicandoAvaliacao) {
            Toast.makeText(this, "Pacote não encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_avaliacao_pacote, null);

        EditText inputMensagem = view.findViewById(R.id.inputMensagemAvaliacaoPacote);
        RatingBar ratingBar = view.findViewById(R.id.ratingNovaAvaliacaoPacote);

        new AlertDialog.Builder(this)
                .setTitle("Avaliar pacote")
                .setView(view)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Publicar", (dialog, which) -> publicarAvaliacao(inputMensagem, ratingBar))
                .show();
    }

    private void publicarAvaliacao(EditText inputMensagem, RatingBar ratingBar) {
        if (publicandoAvaliacao) {
            return;
        }

        String mensagem = InputSecurityUtils.sanitizeUserText(
                inputMensagem.getText().toString()
        );

        float nota = ratingBar.getRating();

        if (InputSecurityUtils.isNullOrBlank(mensagem)) {
            Toast.makeText(this, "Digite sua avaliação.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mensagem.length() < 5) {
            Toast.makeText(this, "Digite uma avaliação um pouco mais detalhada.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mensagem.length() > 300) {
            Toast.makeText(this, "A avaliação deve ter no máximo 300 caracteres.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (InputSecurityUtils.containsSuspiciousPattern(mensagem)) {
            Toast.makeText(this, "Conteúdo inválido detectado.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nota <= 0) {
            Toast.makeText(this, "Selecione uma nota em estrelas.", Toast.LENGTH_SHORT).show();
            return;
        }

        garantirPacoteExisteLocalmente(pacoteAtual);

        publicandoAvaliacao = true;
        botaoAvaliarPacote.setEnabled(false);

        AvaliacaoPacote novaAvaliacao = new AvaliacaoPacote(
                sessionManager.getNomeUsuario(),
                sessionManager.getEmailUsuario(),
                sessionManager.getFotoUsuario(),
                mensagem,
                nota,
                TimeUtils.agora()
        );

        boolean sucesso = pacoteStorage.adicionarAvaliacao(
                pacoteAtual.getId(),
                novaAvaliacao
        );

        if (sucesso) {
            PacoteIntercambio atualizado = pacoteStorage.buscarPacotePorId(pacoteAtual.getId());

            if (atualizado != null) {
                aplicarDadosEnriquecidos(pacoteAtual, atualizado);
            }

            preencherDadosPacote();
            carregarAvaliacoesPacote();

            Toast.makeText(this, "Avaliação publicada com sucesso.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Erro ao publicar avaliação.", Toast.LENGTH_SHORT).show();
        }

        botaoAvaliarPacote.postDelayed(() -> {
            publicandoAvaliacao = false;
            botaoAvaliarPacote.setEnabled(true);
        }, 300);
    }

    private void confirmarAlteracaoStatusPacote() {
        if (pacoteAtual == null) {
            return;
        }

        if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager)) {
            Toast.makeText(this, "Você não tem permissão para alterar este pacote.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean novoStatus = !pacoteAtual.isAtivo();

        String titulo = novoStatus ? "Ativar pacote" : "Desativar pacote";
        String mensagem = novoStatus
                ? "Deseja ativar este pacote novamente?"
                : "Deseja desativar este pacote? Ele continuará salvo, mas ficará marcado como inativo neste aparelho.";

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensagem)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(novoStatus ? "Ativar" : "Desativar", (dialog, which) -> {
                    garantirPacoteExisteLocalmente(pacoteAtual);

                    boolean sucesso = pacoteStorage.atualizarStatusPacote(pacoteAtual.getId(), novoStatus);

                    if (!sucesso) {
                        Toast.makeText(this, "Não foi possível alterar o status.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    PacoteIntercambio atualizado = pacoteStorage.buscarPacotePorId(pacoteAtual.getId());

                    if (atualizado != null) {
                        aplicarDadosEnriquecidos(pacoteAtual, atualizado);
                    }

                    preencherDadosPacote();

                    Toast.makeText(
                            this,
                            novoStatus
                                    ? "Pacote ativado localmente."
                                    : "Pacote desativado localmente.",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }

    private void garantirPacoteExisteLocalmente(PacoteIntercambio pacote) {
        if (pacote == null || isBlank(pacote.getId())) {
            return;
        }

        PacoteIntercambio local = pacoteStorage.buscarPacotePorId(pacote.getId());

        if (local == null) {
            pacoteStorage.adicionarPacote(pacote);
        }
    }

    private String montarLocalPacote() {
        String cidade = textoSeguro(pacoteAtual.getCidade(), "");
        String pais = textoSeguro(pacoteAtual.getPais(), "");

        if (!cidade.isEmpty() && !pais.isEmpty()) {
            return cidade + ", " + pais;
        }

        if (!pais.isEmpty()) {
            return pais;
        }

        if (!cidade.isEmpty()) {
            return cidade;
        }

        return "Destino internacional";
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(botaoVoltarDetalhePacote);
        AnimationUtils.applyPressAnimation(botaoTenhoInteressePacote);
        AnimationUtils.applyPressAnimation(botaoFavoritarPacote);
        AnimationUtils.applyPressAnimation(botaoAvaliarPacote);
        AnimationUtils.applyPressAnimation(botaoEditarPacoteDetalhe);
        AnimationUtils.applyPressAnimation(botaoAlterarStatusPacoteDetalhe);

        if (botaoVerDestinoRelacionado != null) {
            AnimationUtils.applyPressAnimation(botaoVerDestinoRelacionado);
        }
    }

    private boolean isPacoteLocal(PacoteIntercambio pacote) {
        return pacote != null
                && pacote.getId() != null
                && pacote.getId().startsWith("pacote_");
    }

    private void alternarFavoritoPacote() {
        if (pacoteAtual == null || isBlank(pacoteAtual.getId())) {
            Toast.makeText(this, "Pacote indisponivel para favoritar.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!sessionManager.estaLogado()) {
            Toast.makeText(this, "Entre em uma conta de intercambista para salvar pacotes.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sessionManager.isContaAgencia()) {
            Toast.makeText(this, "Favoritos de pacote estao disponiveis para intercambistas.", Toast.LENGTH_SHORT).show();
            return;
        }

        garantirPacoteExisteLocalmente(pacoteAtual);

        boolean agoraFavorito = pacoteFavoritosStorage.toggleFavorito(
                sessionManager.getEmailUsuario(),
                pacoteAtual.getId()
        );

        atualizarBotaoFavoritoPacote();

        Toast.makeText(
                this,
                agoraFavorito ? "Pacote salvo nos favoritos." : "Pacote removido dos favoritos.",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void atualizarBotaoFavoritoPacote() {
        if (botaoFavoritarPacote == null || pacoteAtual == null) {
            return;
        }

        boolean favorito = sessionManager.estaLogado()
                && !sessionManager.isContaAgencia()
                && pacoteFavoritosStorage.isFavorito(sessionManager.getEmailUsuario(), pacoteAtual.getId());

        botaoFavoritarPacote.setText(AppSettingsUtils.traduzir(
                this,
                favorito ? "Pacote salvo" : "Salvar pacote"
        ));
        botaoFavoritarPacote.setIconTint(ContextCompat.getColorStateList(
                this,
                favorito ? R.color.favorite_active : R.color.brand_blue
        ));
        botaoFavoritarPacote.setTextColor(ContextCompat.getColor(
                this,
                favorito ? R.color.favorite_active : R.color.brand_blue
        ));
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
        return texto.trim().isEmpty() ? fallback : texto.trim();
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}
