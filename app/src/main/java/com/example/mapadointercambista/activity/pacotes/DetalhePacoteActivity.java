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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.CriarPacoteAgenciaActivity;
import com.example.mapadointercambista.activity.destinos.DetalheDestinoActivity;
import com.example.mapadointercambista.adapter.pacote.AvaliacaoPacoteAdapter;
import com.example.mapadointercambista.model.destino.Destino;
import com.example.mapadointercambista.model.destino.DestinoRepository;
import com.example.mapadointercambista.model.destino.DestinoStorage;
import com.example.mapadointercambista.model.pacote.AvaliacaoPacote;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.ImageUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteSecurityUtils;
import com.example.mapadointercambista.util.TimeUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetalhePacoteActivity extends AppCompatActivity {

    private PacoteIntercambio pacoteAtual;
    private SessionManager sessionManager;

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
    private MaterialButton botaoTenhoInteressePacote;
    private MaterialButton botaoVerDestinoRelacionado;
    private PacoteStorage pacoteStorage;
    private MaterialButton botaoAvaliarPacote;
    private RecyclerView listaAvaliacoesPacote;
    private TextView textoResumoListaAvaliacoesPacote;
    private TextView textoVazioAvaliacoesPacote;
    private AvaliacaoPacoteAdapter avaliacaoPacoteAdapter;
    private final List<AvaliacaoPacote> avaliacoesPacote = new ArrayList<>();
    private View secaoAcoesDonoPacote;
    private MaterialButton botaoEditarPacoteDetalhe;
    private MaterialButton botaoAlterarStatusPacoteDetalhe;
    private MaterialButton botaoExcluirPacoteDetalhe;
    private View containerAcoesAgenciaPacote;
    private boolean publicandoAvaliacao = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalhe_pacote);

        aplicarModoImersivo();

        sessionManager = new SessionManager(this);
        pacoteStorage = new PacoteStorage(this);
        pacoteAtual = (PacoteIntercambio) getIntent().getSerializableExtra("pacote");

        if (pacoteAtual != null && pacoteAtual.getId() != null) {
            PacoteIntercambio atualizado = pacoteStorage.buscarPacotePorId(pacoteAtual.getId());

            if (atualizado != null) {
                pacoteAtual = atualizado;
            }
        }

        if (pacoteAtual == null) {
            Toast.makeText(this, "Pacote não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        registrarVisualizacaoPacote();

        inicializarViews();
        configurarListaAvaliacoes();
        preencherDadosPacote();
        configurarAcoes();
        aplicarMicrointeracoes();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_mundo);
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

    private void inicializarViews() {
        imagemPacoteDetalhe = findViewById(R.id.imagemPacoteDetalhe);
        botaoVoltarDetalhePacote = findViewById(R.id.botaoVoltarDetalhePacote);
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
        botaoAvaliarPacote = findViewById(R.id.botaoAvaliarPacote);
        listaAvaliacoesPacote = findViewById(R.id.listaAvaliacoesPacote);
        textoResumoListaAvaliacoesPacote = findViewById(R.id.textoResumoListaAvaliacoesPacote);
        textoVazioAvaliacoesPacote = findViewById(R.id.textoVazioAvaliacoesPacote);
        containerAcoesAgenciaPacote = findViewById(R.id.containerAcoesAgenciaPacote);
        botaoEditarPacoteDetalhe = findViewById(R.id.botaoEditarPacoteDetalhe);
        botaoAlterarStatusPacoteDetalhe = findViewById(R.id.botaoAlterarStatusPacoteDetalhe);
        ratingPacoteDetalhe = findViewById(R.id.ratingPacoteDetalhe);
        botaoTenhoInteressePacote = findViewById(R.id.botaoTenhoInteressePacote);
        botaoVerDestinoRelacionado = findViewById(R.id.botaoVerDestinoRelacionado);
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

    private void registrarVisualizacaoPacote() {
        if (pacoteAtual == null || pacoteAtual.getId() == null) {
            return;
        }

        if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager)) {
            return;
        }

        boolean registrado = pacoteStorage.registrarVisualizacao(pacoteAtual.getId());

        if (registrado) {
            PacoteIntercambio atualizado = pacoteStorage.buscarPacotePorId(pacoteAtual.getId());

            if (atualizado != null) {
                pacoteAtual = atualizado;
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
        int drawableId = ImageUtils.getDrawableId(this, pacoteAtual.getImagemNome());
        imagemPacoteDetalhe.setImageResource(drawableId != 0 ? drawableId : R.drawable.ic_world);

        textoTituloPacoteDetalhe.setText(textoSeguro(pacoteAtual.getTitulo(), "Pacote de intercâmbio"));
        textoLocalPacoteDetalhe.setText(montarLocalPacote());
        textoAgenciaPacoteDetalhe.setText("Agência: " + textoSeguro(pacoteAtual.getAgenciaNome(), "Agência parceira"));
        textoPrecoPacoteDetalhe.setText(textoSeguro(pacoteAtual.getPrecoFormatado(), "Preço sob consulta"));

        textoDuracaoPacoteDetalhe.setText(textoSeguro(pacoteAtual.getDuracao(), "-"));
        textoIdiomaPacoteDetalhe.setText(textoSeguro(pacoteAtual.getIdioma(), "-"));
        textoTipoPacoteDetalhe.setText(textoSeguro(pacoteAtual.getTipoPrograma(), "-"));

        textoDescricaoPacoteDetalhe.setText(textoSeguro(
                pacoteAtual.getDescricao(),
                "Descrição do pacote indisponível no momento."
        ));

        ratingPacoteDetalhe.setRating(pacoteAtual.getNota());

        textoResumoAvaliacoesPacote.setText(String.format(
                Locale.getDefault(),
                "%.1f • %d avaliações",
                pacoteAtual.getNota(),
                pacoteAtual.getAvaliacoes()
        ));
        configurarVisibilidadeAcoesAgencia();
        textoStatusPacoteDetalhe.setText(pacoteAtual.isAtivo() ? "Ativo" : "Indisponível");

        if (!pacoteAtual.isAtivo()) {
            botaoTenhoInteressePacote.setEnabled(false);
            botaoTenhoInteressePacote.setText("Pacote indisponível");
        }
        if (PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager)) {
            botaoTenhoInteressePacote.setEnabled(false);
            botaoTenhoInteressePacote.setText("Seu pacote");
        }
    }

    private void configurarVisibilidadeAcoesAgencia() {
        boolean agenciaDona = PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager);

        containerAcoesAgenciaPacote.setVisibility(agenciaDona ? View.VISIBLE : View.GONE);

        if (agenciaDona) {
            botaoTenhoInteressePacote.setEnabled(false);
            botaoTenhoInteressePacote.setText("Seu pacote");
            botaoAlterarStatusPacoteDetalhe.setText(pacoteAtual.isAtivo() ? "Desativar" : "Ativar");
        }
    }

    private void configurarAcoes() {
        botaoVoltarDetalhePacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            finish();
            TransitionHelper.slideBack(this);
        });

        botaoTenhoInteressePacote.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            if (!pacoteAtual.isAtivo()) {
                Toast.makeText(this, "Este pacote está indisponível no momento.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em uma conta para demonstrar interesse.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (sessionManager.isContaAgencia()) {
                Toast.makeText(this, "Entre como intercambista para demonstrar interesse em pacotes.", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Interesse registrado! Em breve a agência poderá responder você.", Toast.LENGTH_LONG).show();
        });

        botaoVerDestinoRelacionado.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirDestinoRelacionado();
        });

        botaoAvaliarPacote.setOnClickListener(v -> abrirDialogNovaAvaliacaoPacote());
        botaoEditarPacoteDetalhe.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);

            if (!PacoteSecurityUtils.pacotePertenceAgenciaLogada(pacoteAtual, sessionManager)) {
                Toast.makeText(this, "Você não tem permissão para editar este pacote.", Toast.LENGTH_SHORT).show();
                return;
            }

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
                .setPositiveButton("Publicar", (dialog, which) -> {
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
                            pacoteAtual = atualizado;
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
                })
                .show();
    }

    private void abrirDestinoRelacionado() {
        String destinoId = pacoteAtual.getDestinoId();

        if (destinoId == null || destinoId.trim().isEmpty()) {
            Toast.makeText(this, "Destino relacionado não encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        DestinoStorage destinoStorage = new DestinoStorage(this);
        List<Destino> destinos = destinoStorage.carregarDestinos();

        if (destinos == null || destinos.isEmpty()) {
            destinos = DestinoRepository.getDestinos();
            destinoStorage.salvarDestinos(destinos);
        }

        Destino destinoRelacionado = null;

        for (Destino destino : destinos) {
            if (destino != null
                    && destino.getId() != null
                    && destino.getId().equalsIgnoreCase(destinoId)) {
                destinoRelacionado = destino;
                break;
            }
        }

        if (destinoRelacionado == null) {
            Toast.makeText(this, "Destino relacionado não encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, DetalheDestinoActivity.class);
        intent.putExtra("destino", destinoRelacionado);
        startActivity(intent);
        TransitionHelper.slideForward(this);
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(botaoVoltarDetalhePacote);
        AnimationUtils.applyPressAnimation(botaoTenhoInteressePacote);
        AnimationUtils.applyPressAnimation(botaoVerDestinoRelacionado);
        AnimationUtils.applyPressAnimation(botaoAvaliarPacote);
        AnimationUtils.applyPressAnimation(botaoEditarPacoteDetalhe);
        AnimationUtils.applyPressAnimation(botaoAlterarStatusPacoteDetalhe);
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
                : "Deseja desativar este pacote? Ele continuará salvo, mas ficará marcado como inativo.";

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensagem)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(novoStatus ? "Ativar" : "Desativar", (dialog, which) -> {
                    boolean sucesso = pacoteStorage.atualizarStatusPacote(pacoteAtual.getId(), novoStatus);

                    if (!sucesso) {
                        Toast.makeText(this, "Não foi possível alterar o status.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    PacoteIntercambio atualizado = pacoteStorage.buscarPacotePorId(pacoteAtual.getId());

                    if (atualizado != null) {
                        pacoteAtual = atualizado;
                    }

                    preencherDadosPacote();

                    Toast.makeText(
                            this,
                            novoStatus ? "Pacote ativado com sucesso." : "Pacote desativado com sucesso.",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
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

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
        return texto.trim().isEmpty() ? fallback : texto.trim();
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}