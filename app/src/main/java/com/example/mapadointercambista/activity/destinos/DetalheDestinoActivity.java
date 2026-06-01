package com.example.mapadointercambista.activity.destinos;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.agencia.AgenciaPublicaActivity;
import com.example.mapadointercambista.activity.pacotes.PacotesActivity;
import com.example.mapadointercambista.adapter.destino.AvaliacaoDestinoAdapter;
import com.example.mapadointercambista.adapter.pacote.PacoteAdapter;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.model.destino.AvaliacaoDestino;
import com.example.mapadointercambista.model.destino.Destino;
import com.example.mapadointercambista.model.destino.DestinoStorage;
import com.example.mapadointercambista.model.destino.FavoritosStorage;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.model.user.SessionManager;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.util.AgenciaImageUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.ImageUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.TimeUtils;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalheDestinoActivity extends AppCompatActivity {

    private DestinoStorage destinoStorage;
    private SessionManager sessionManager;
    private PacoteStorage pacoteStorage;
    private Destino destinoAtual;

    private ImageView imagem;
    private ImageView botaoVoltar;
    private TextView nome;
    private TextView pais;
    private TextView idioma;
    private TextView moeda;
    private TextView descricao;
    private TextView textoResumoAvaliacoes;
    private RecyclerView listaAvaliacoes;
    private TextView textoVerMaisDescricao;
    private boolean descricaoExpandida = false;
    private String descricaoCompleta = "";
    private final List<AvaliacaoDestino> avaliacoesExibidas = new ArrayList<>();
    private AvaliacaoDestinoAdapter avaliacaoAdapter;
    private int ultimoHashDestino = -1;

    private ImageView botaoFavoritoDestino;
    private FavoritosStorage favoritosStorage;
    private MaterialButton botaoAvaliarDestino;

    private boolean alterandoFavorito = false;
    private boolean publicandoAvaliacao = false;
    private View cardPacotesRelacionadosDestino;
    private RecyclerView listaPacotesRelacionadosDestino;
    private TextView textoResumoPacotesRelacionadosDestino;
    private TextView textoVazioPacotesRelacionadosDestino;
    private TextView textoVerTodosPacotesRelacionados;
    private View cardAgenciasParceirasDestino;
    private View containerAgenciasParceirasDestino;
    private TextView textoResumoAgenciasParceirasDestino;
    private TextView textoVazioAgenciasParceirasDestino;
    private View[] containersAgencia;
    private View[] espacosAgencia;
    private ImageView[] logosAgencia;
    private TextView[] textosAgencia;

    private PacoteAdapter pacotesRelacionadosAdapter;
    private final List<PacoteIntercambio> pacotesRelacionados = new ArrayList<>();
    private final List<String> agenciasDisponiveisDestino = new ArrayList<>();
    private boolean carregandoPacotesApi = false;
    private boolean pacotesApiConsultados = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalhe_destino);

        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);

        destinoStorage = new DestinoStorage(this);
        sessionManager = new SessionManager(this);
        favoritosStorage = new FavoritosStorage(this);
        pacoteStorage = new PacoteStorage(this);

        Destino destinoRecebido = (Destino) getIntent().getSerializableExtra("destino");
        if (destinoRecebido != null && destinoRecebido.getId() != null) {
            destinoAtual = destinoStorage.buscarDestinoPorId(destinoRecebido.getId());
            if (destinoAtual == null) {
                destinoAtual = destinoRecebido;
            }
        }

        if (destinoAtual == null) {
            Toast.makeText(this, "Destino não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        imagem = findViewById(R.id.imagemDestino);
        botaoVoltar = findViewById(R.id.botaoVoltarDestino);
        nome = findViewById(R.id.nomeDestino);
        pais = findViewById(R.id.textoPais);
        idioma = findViewById(R.id.textoIdioma);
        moeda = findViewById(R.id.textoMoeda);
        descricao = findViewById(R.id.textoDescricao);
        textoResumoAvaliacoes = findViewById(R.id.textoResumoAvaliacoesDestino);
        listaAvaliacoes = findViewById(R.id.listaAvaliacoesDestino);
        textoVerMaisDescricao = findViewById(R.id.textoVerMaisDescricao);
        botaoFavoritoDestino = findViewById(R.id.botaoFavoritoDestino);
        botaoAvaliarDestino = findViewById(R.id.botaoAvaliarDestino);

        cardPacotesRelacionadosDestino = findViewById(R.id.cardPacotesRelacionadosDestino);
        listaPacotesRelacionadosDestino = findViewById(R.id.listaPacotesRelacionadosDestino);
        textoResumoPacotesRelacionadosDestino = findViewById(R.id.textoResumoPacotesRelacionadosDestino);
        textoVazioPacotesRelacionadosDestino = findViewById(R.id.textoVazioPacotesRelacionadosDestino);
        textoVerTodosPacotesRelacionados = findViewById(R.id.textoVerTodosPacotesRelacionados);
        cardAgenciasParceirasDestino = findViewById(R.id.cardAgenciasParceirasDestino);
        containerAgenciasParceirasDestino = findViewById(R.id.containerAgenciasParceirasDestino);
        textoResumoAgenciasParceirasDestino = findViewById(R.id.textoResumoAgenciasParceirasDestino);
        textoVazioAgenciasParceirasDestino = findViewById(R.id.textoVazioAgenciasParceirasDestino);
        containersAgencia = new View[]{
                findViewById(R.id.containerAgencia1),
                findViewById(R.id.containerAgencia2),
                findViewById(R.id.containerAgencia3)
        };
        espacosAgencia = new View[]{
                findViewById(R.id.espacoAgencia1),
                findViewById(R.id.espacoAgencia2)
        };
        logosAgencia = new ImageView[]{
                findViewById(R.id.logoAgencia1),
                findViewById(R.id.logoAgencia2),
                findViewById(R.id.logoAgencia3)
        };
        textosAgencia = new TextView[]{
                findViewById(R.id.textoAgencia1),
                findViewById(R.id.textoAgencia2),
                findViewById(R.id.textoAgencia3)
        };

        listaAvaliacoes.setLayoutManager(new LinearLayoutManager(this));
        listaAvaliacoes.setHasFixedSize(false);
        listaAvaliacoes.setItemViewCacheSize(8);
        listaAvaliacoes.setItemAnimator(null);

        avaliacaoAdapter = new AvaliacaoDestinoAdapter(
                this,
                destinoAtual.getId(),
                agenciasDisponiveisDestino,
                avaliacoesExibidas
        );
        listaAvaliacoes.setAdapter(avaliacaoAdapter);

        listaPacotesRelacionadosDestino.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        listaPacotesRelacionadosDestino.setHasFixedSize(true);
        listaPacotesRelacionadosDestino.setItemViewCacheSize(6);
        listaPacotesRelacionadosDestino.setItemAnimator(null);

        pacotesRelacionadosAdapter = new PacoteAdapter(this, pacotesRelacionados);
        listaPacotesRelacionadosDestino.setAdapter(pacotesRelacionadosAdapter);

        botaoVoltar.setOnClickListener(v -> {
            finish();
            TransitionHelper.slideBack(this);
        });

        botaoFavoritoDestino.setOnClickListener(v -> {
            if (!sessionManager.estaLogado()) {
                Toast.makeText(this, "Entre em sua conta para favoritar.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (destinoAtual == null || alterandoFavorito) {
                return;
            }

            alterandoFavorito = true;
            v.setEnabled(false);

            boolean agoraFavorito = favoritosStorage.toggleFavorito(
                    sessionManager.getEmailUsuario(),
                    destinoAtual.getId()
            );

            atualizarBotaoFavorito(agoraFavorito);

            Toast.makeText(
                    this,
                    agoraFavorito ? "Destino adicionado aos favoritos." : "Destino removido dos favoritos.",
                    Toast.LENGTH_SHORT
            ).show();

            v.postDelayed(() -> {
                alterandoFavorito = false;
                v.setEnabled(true);
            }, 250);
        });

        botaoAvaliarDestino.setOnClickListener(v -> abrirDialogNovaAvaliacao());

        preencherCabecalho();
        carregarAvaliacoes();
        ultimoHashDestino = calcularHashDestinoAtual();
        carregarPacotesRelacionados();

        textoVerMaisDescricao.setOnClickListener(v -> {
            descricaoExpandida = !descricaoExpandida;

            if (descricaoExpandida) {
                descricao.setMaxLines(Integer.MAX_VALUE);
                textoVerMaisDescricao.setText(AppSettingsUtils.traduzir(this, "Ver menos"));
            } else {
                descricao.setMaxLines(4);
                textoVerMaisDescricao.setText(AppSettingsUtils.traduzir(this, "Ver mais"));
            }
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_mundo);

        textoVerTodosPacotesRelacionados.setOnClickListener(v -> {
            if (destinoAtual == null) {
                startActivity(new Intent(this, PacotesActivity.class));
                TransitionHelper.slideForward(this);
                return;
            }

            Intent intent = new Intent(this, PacotesActivity.class);
            intent.putExtra(PacotesActivity.EXTRA_DESTINO_ID, destinoAtual.getId());
            intent.putExtra(PacotesActivity.EXTRA_DESTINO_NOME, destinoAtual.getNome());
            startActivity(intent);
            TransitionHelper.slideForward(this);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);

        if (destinoAtual != null) {
            Destino atualizado = destinoStorage.buscarDestinoPorId(destinoAtual.getId());
            if (atualizado != null) {
                destinoAtual = atualizado;
            }
        }

        int hashAtual = calcularHashDestinoAtual();
        if (hashAtual != ultimoHashDestino) {
            preencherCabecalho();
            carregarAvaliacoes();
            ultimoHashDestino = hashAtual;
        }
        carregarPacotesRelacionados();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            aplicarModoImersivo();
        }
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

    private void atualizarBotaoFavorito(boolean favorito) {
        botaoFavoritoDestino.setColorFilter(ContextCompat.getColor(
                this,
                favorito ? R.color.favorite_active : R.color.white
        ));
    }

    private int calcularHashDestinoAtual() {
        if (destinoAtual == null) return -1;

        int hash = destinoAtual.getId() != null ? destinoAtual.getId().hashCode() : 0;
        hash = 31 * hash + Float.floatToIntBits(destinoAtual.getNota());
        hash = 31 * hash + destinoAtual.getAvaliacoes();
        hash = 31 * hash + (destinoAtual.getDescricao() != null ? destinoAtual.getDescricao().hashCode() : 0);
        return hash;
    }

    private void preencherCabecalho() {
        if (destinoAtual == null) {
            return;
        }

        int drawableId = ImageUtils.getDrawableId(this, destinoAtual.getImagemNome());
        imagem.setImageResource(drawableId != 0 ? drawableId : R.drawable.ic_world);

        nome.setText(textoSeguro(destinoAtual.getNome(), "Destino"));
        pais.setText(textoSeguro(destinoAtual.getPais(), "-"));
        idioma.setText(textoSeguro(destinoAtual.getIdioma(), "-"));
        moeda.setText(textoSeguro(destinoAtual.getMoeda(), "-"));

        descricaoCompleta = textoSeguro(destinoAtual.getDescricao(), "");
        descricao.setText(descricaoCompleta);

        descricao.post(() -> {
            if (descricao.getLineCount() > 4) {
                descricao.setMaxLines(descricaoExpandida ? Integer.MAX_VALUE : 4);
                textoVerMaisDescricao.setVisibility(View.VISIBLE);
                textoVerMaisDescricao.setText(AppSettingsUtils.traduzir(
                        this,
                        descricaoExpandida ? "Ver menos" : "Ver mais"
                ));
            } else {
                textoVerMaisDescricao.setVisibility(View.GONE);
            }
        });

        int quantidade = destinoAtual.getListaAvaliacoes() != null ? destinoAtual.getListaAvaliacoes().size() : 0;
        String notaMedia = String.format(Locale.getDefault(), "%.1f", destinoAtual.getNota());

        textoResumoAvaliacoes.setText(
                quantidade == 1
                        ? notaMedia + " • 1 avaliação"
                        : notaMedia + " • " + quantidade + " avaliações"
        );

        if (sessionManager.estaLogado()) {
            boolean favorito = favoritosStorage.isFavorito(
                    sessionManager.getEmailUsuario(),
                    destinoAtual.getId()
            );
            atualizarBotaoFavorito(favorito);
        } else {
            atualizarBotaoFavorito(false);
        }
    }

    private void carregarPacotesRelacionados() {
        atualizarPacotesRelacionados(pacoteStorage.carregarPacotes());
        carregarPacotesApiSeNecessario();
    }

    private void atualizarPacotesRelacionados(List<PacoteIntercambio> todosPacotes) {
        pacotesRelacionados.clear();

        if (destinoAtual == null || destinoAtual.getId() == null) {
            atualizarEstadoPacotesRelacionados();
            atualizarAgenciasParceiras();
            return;
        }

        for (PacoteIntercambio pacote : todosPacotes) {
            if (pacote == null || !pacote.isAtivo()) {
                continue;
            }

            if (pacoteCorrespondeDestino(pacote)) {
                pacotesRelacionados.add(pacote);
            }
        }

        Collections.sort(pacotesRelacionados, (a, b) -> Float.compare(b.getNota(), a.getNota()));

        pacotesRelacionadosAdapter.notifyDataSetChanged();
        atualizarAgenciasParceiras();
        atualizarEstadoPacotesRelacionados();
    }

    private void carregarPacotesApiSeNecessario() {
        if (carregandoPacotesApi || pacotesApiConsultados) {
            return;
        }

        carregandoPacotesApi = true;

        ApiClient.getApiService(this)
                .getPacotes()
                .enqueue(new Callback<List<DestinoResponseDto>>() {
                    @Override
                    public void onResponse(Call<List<DestinoResponseDto>> call,
                                           Response<List<DestinoResponseDto>> response) {
                        carregandoPacotesApi = false;
                        pacotesApiConsultados = true;

                        if (!response.isSuccessful() || response.body() == null) {
                            return;
                        }

                        List<PacoteIntercambio> pacotesApi = PacoteApiMapper.mapearLista(response.body());
                        List<PacoteIntercambio> pacotesMesclados = mesclarPacotesComLocais(pacotesApi);
                        pacoteStorage.salvarPacotes(pacotesMesclados);
                        atualizarPacotesRelacionados(pacotesMesclados);
                    }

                    @Override
                    public void onFailure(Call<List<DestinoResponseDto>> call, Throwable t) {
                        carregandoPacotesApi = false;
                        pacotesApiConsultados = true;
                    }
                });
    }

    private List<PacoteIntercambio> mesclarPacotesComLocais(List<PacoteIntercambio> pacotesApi) {
        Map<String, PacoteIntercambio> mapa = new LinkedHashMap<>();
        List<PacoteIntercambio> locais = pacoteStorage.carregarPacotes();
        Map<String, PacoteIntercambio> locaisPorId = new LinkedHashMap<>();

        for (PacoteIntercambio local : locais) {
            if (local != null && local.getId() != null) {
                locaisPorId.put(local.getId(), local);
            }
        }

        if (pacotesApi != null) {
            for (PacoteIntercambio pacoteApi : pacotesApi) {
                if (pacoteApi == null || pacoteApi.getId() == null) {
                    continue;
                }

                PacoteIntercambio pacoteLocal = locaisPorId.get(pacoteApi.getId());
                if (pacoteLocal != null) {
                    aplicarDadosLocaisNoPacoteApi(pacoteApi, pacoteLocal);
                }

                mapa.put(pacoteApi.getId(), pacoteApi);
            }
        }

        for (PacoteIntercambio local : locais) {
            if (local == null || local.getId() == null || mapa.containsKey(local.getId())) {
                continue;
            }

            mapa.put(local.getId(), local);
        }

        return new ArrayList<>(mapa.values());
    }

    private void aplicarDadosLocaisNoPacoteApi(PacoteIntercambio pacoteApi,
                                               PacoteIntercambio pacoteLocal) {
        if (pacoteApi == null || pacoteLocal == null) {
            return;
        }

        if ((pacoteApi.getListaAvaliacoes() == null || pacoteApi.getListaAvaliacoes().isEmpty())
                && pacoteLocal.getListaAvaliacoes() != null
                && !pacoteLocal.getListaAvaliacoes().isEmpty()) {
            pacoteApi.setListaAvaliacoes(pacoteLocal.getListaAvaliacoes());
        }

        if (pacoteApi.getImagemUri().isEmpty() && !pacoteLocal.getImagemUri().isEmpty()) {
            pacoteApi.setImagemUri(pacoteLocal.getImagemUri());
        }

        if (pacoteApi.getAgenciaFotoUri().isEmpty() && !pacoteLocal.getAgenciaFotoUri().isEmpty()) {
            pacoteApi.setAgenciaFotoUri(pacoteLocal.getAgenciaFotoUri());
        }

        pacoteApi.setVisualizacoes(Math.max(pacoteApi.getVisualizacoes(), pacoteLocal.getVisualizacoes()));
    }

    private void atualizarEstadoPacotesRelacionados() {
        int quantidade = pacotesRelacionados.size();

        if (quantidade == 0) {
            listaPacotesRelacionadosDestino.setVisibility(View.GONE);
            textoVazioPacotesRelacionadosDestino.setVisibility(View.VISIBLE);
            textoVerTodosPacotesRelacionados.setVisibility(View.VISIBLE);
            textoResumoPacotesRelacionadosDestino.setText("Nenhum pacote vinculado diretamente a este destino");
            return;
        }

        listaPacotesRelacionadosDestino.setVisibility(View.VISIBLE);
        textoVazioPacotesRelacionadosDestino.setVisibility(View.GONE);
        textoVerTodosPacotesRelacionados.setVisibility(View.VISIBLE);

        textoResumoPacotesRelacionadosDestino.setText(
                quantidade == 1
                        ? "1 pacote encontrado para este destino"
                        : quantidade + " pacotes encontrados para este destino"
        );
    }

    private void atualizarAgenciasParceiras() {
        Map<String, AgenciaParceira> agencias = new LinkedHashMap<>();

        for (PacoteIntercambio pacote : pacotesRelacionados) {
            if (pacote == null || !pacote.isAtivo()) {
                continue;
            }

            String nomeAgencia = textoSeguro(pacote.getAgenciaNome(), "Agência parceira");
            String username = textoSeguro(pacote.getAgenciaUsername(), "");
            String email = textoSeguro(pacote.getAgenciaEmail(), "");
            String foto = textoSeguro(pacote.getAgenciaFotoUri(), "");

            String chave = !username.isEmpty()
                    ? "u:" + username.toLowerCase(Locale.ROOT)
                    : (!email.isEmpty()
                    ? "e:" + email.toLowerCase(Locale.ROOT)
                    : "n:" + nomeAgencia.toLowerCase(Locale.ROOT));

            AgenciaParceira existente = agencias.get(chave);
            if (existente == null) {
                agencias.put(chave, new AgenciaParceira(nomeAgencia, username, email, foto));
            } else if (existente.fotoUri.isEmpty() && !foto.isEmpty()) {
                existente.fotoUri = foto;
            }
        }

        agenciasDisponiveisDestino.clear();

        List<AgenciaParceira> listaAgencias = new ArrayList<>(agencias.values());
        for (AgenciaParceira agencia : listaAgencias) {
            agenciasDisponiveisDestino.add(agencia.nome);
        }

        for (int i = 0; i < containersAgencia.length; i++) {
            containersAgencia[i].setVisibility(View.GONE);
            containersAgencia[i].setOnClickListener(null);
        }

        for (View espaco : espacosAgencia) {
            espaco.setVisibility(View.GONE);
        }

        int limite = Math.min(listaAgencias.size(), containersAgencia.length);
        for (int i = 0; i < limite; i++) {
            AgenciaParceira agencia = listaAgencias.get(i);
            containersAgencia[i].setVisibility(View.VISIBLE);
            textosAgencia[i].setText(agencia.nome);
            AgenciaImageUtils.carregarImagemAgencia(this, logosAgencia[i], agencia.fotoUri);
            containersAgencia[i].setOnClickListener(v -> abrirAgenciaParceira(agencia));

            if (i > 0 && i - 1 < espacosAgencia.length) {
                espacosAgencia[i - 1].setVisibility(View.VISIBLE);
            }
        }

        boolean vazio = listaAgencias.isEmpty();
        containerAgenciasParceirasDestino.setVisibility(vazio ? View.GONE : View.VISIBLE);
        textoVazioAgenciasParceirasDestino.setVisibility(vazio ? View.VISIBLE : View.GONE);
        cardAgenciasParceirasDestino.setVisibility(View.VISIBLE);

        if (vazio) {
            textoResumoAgenciasParceirasDestino.setText(
                    "Agências aparecerão aqui quando houver pacotes ativos vinculados."
            );
            return;
        }

        textoResumoAgenciasParceirasDestino.setText(
                listaAgencias.size() == 1
                        ? "1 agência possui pacote ativo para este destino"
                        : listaAgencias.size() + " agências possuem pacotes ativos para este destino"
        );
    }

    private void abrirAgenciaParceira(AgenciaParceira agencia) {
        if (agencia == null || agencia.username.isEmpty()) {
            Toast.makeText(this, "Perfil da agência indisponível no momento.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, AgenciaPublicaActivity.class);
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_USERNAME, agencia.username);
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_NOME, agencia.nome);
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_EMAIL, agencia.email);
        intent.putExtra(AgenciaPublicaActivity.EXTRA_AGENCIA_FOTO, agencia.fotoUri);
        startActivity(intent);
        TransitionHelper.slideForward(this);
    }

    private boolean pacoteCorrespondeDestino(PacoteIntercambio pacote) {
        if (pacote == null || destinoAtual == null) {
            return false;
        }

        String destinoId = textoSeguro(destinoAtual.getId(), "");
        String pacoteDestinoId = textoSeguro(pacote.getDestinoId(), "");

        if (!destinoId.isEmpty() && destinoId.equalsIgnoreCase(pacoteDestinoId)) {
            return true;
        }

        String cidadeDestino = normalizarBusca(extrairCidadeDestino(destinoAtual));
        String cidadePacote = normalizarBusca(pacote.getCidade());

        if (!cidadeDestino.isEmpty() && !cidadePacote.isEmpty() && cidadeDestino.equals(cidadePacote)) {
            return true;
        }

        String paisDestino = normalizarBusca(destinoAtual.getPais());
        String paisPacote = normalizarBusca(pacote.getPais());

        return !paisDestino.isEmpty()
                && paisDestino.equals(paisPacote)
                && (cidadeDestino.isEmpty() || cidadePacote.isEmpty());
    }

    private String extrairCidadeDestino(Destino destino) {
        if (destino == null) {
            return "";
        }

        String nomeDestino = textoSeguro(destino.getNome(), "");
        if (nomeDestino.contains("-")) {
            return nomeDestino.substring(nomeDestino.lastIndexOf('-') + 1).trim();
        }

        if (nomeDestino.contains(",")) {
            return nomeDestino.substring(0, nomeDestino.indexOf(',')).trim();
        }

        return nomeDestino;
    }

    private String normalizarBusca(String valor) {
        String texto = InputSecurityUtils.sanitizeUserText(valor != null ? valor : "").trim();
        if (texto.isEmpty()) {
            return "";
        }

        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    private List<String> obterAgenciasParaAvaliacao() {
        if (agenciasDisponiveisDestino.isEmpty()) {
            atualizarAgenciasParceiras();
        }

        List<String> agencias = new ArrayList<>(agenciasDisponiveisDestino);
        if (agencias.isEmpty()) {
            agencias.add("Agência não informada");
        }

        return agencias;
    }

    private void carregarAvaliacoes() {
        avaliacoesExibidas.clear();

        if (destinoAtual != null && destinoAtual.getListaAvaliacoes() != null) {
            avaliacoesExibidas.addAll(destinoAtual.getListaAvaliacoes());
        }

        avaliacaoAdapter.notifyDataSetChanged();
    }

    private void abrirDialogNovaAvaliacao() {
        if (!sessionManager.estaLogado()) {
            Toast.makeText(this, "Entre em sua conta para avaliar.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (destinoAtual == null || publicandoAvaliacao) {
            Toast.makeText(this, "Destino não encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_avaliacao_destino, null);

        EditText inputMensagem = view.findViewById(R.id.inputMensagemAvaliacao);
        RatingBar ratingBar = view.findViewById(R.id.ratingNovaAvaliacao);
        Spinner spinnerAgencia = view.findViewById(R.id.spinnerAgenciaAvaliacao);

        List<String> agencias = obterAgenciasParaAvaliacao();

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                agencias
        );
        spinnerAgencia.setAdapter(spinnerAdapter);

        new AlertDialog.Builder(this)
                .setTitle("Nova avaliação")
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
                    String agencia = spinnerAgencia.getSelectedItem() != null
                            ? spinnerAgencia.getSelectedItem().toString()
                            : "Agência não informada";

                    if (InputSecurityUtils.isNullOrBlank(mensagem)) {
                        Toast.makeText(this, "Digite sua avaliação.", Toast.LENGTH_SHORT).show();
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
                    botaoAvaliarDestino.setEnabled(false);

                    AvaliacaoDestino novaAvaliacao = new AvaliacaoDestino(
                            sessionManager.getNomeUsuario(),
                            sessionManager.getEmailUsuario(),
                            sessionManager.getFotoUsuario(),
                            mensagem,
                            nota,
                            agencia,
                            TimeUtils.agora()
                    );

                    boolean sucesso = destinoStorage.adicionarAvaliacao(destinoAtual.getId(), novaAvaliacao);

                    if (sucesso) {
                        Destino atualizado = destinoStorage.buscarDestinoPorId(destinoAtual.getId());
                        if (atualizado != null) {
                            destinoAtual = atualizado;
                        }

                        preencherCabecalho();
                        carregarAvaliacoes();

                        Toast.makeText(this, "Avaliação publicada com sucesso.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Erro ao publicar avaliação.", Toast.LENGTH_SHORT).show();
                    }

                    botaoAvaliarDestino.postDelayed(() -> {
                        publicandoAvaliacao = false;
                        botaoAvaliarDestino.setEnabled(true);
                    }, 300);
                })
                .show();
    }

    private String textoSeguro(String valor, String fallback) {
        String texto = InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
        return texto.isEmpty() ? fallback : texto;
    }

    private static class AgenciaParceira {
        final String nome;
        final String username;
        final String email;
        String fotoUri;

        AgenciaParceira(String nome, String username, String email, String fotoUri) {
            this.nome = nome != null ? nome : "";
            this.username = username != null ? username : "";
            this.email = email != null ? email : "";
            this.fotoUri = fotoUri != null ? fotoUri : "";
        }
    }
}
