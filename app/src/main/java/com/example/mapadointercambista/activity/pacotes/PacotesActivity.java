package com.example.mapadointercambista.activity.pacotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.activity.destinos.DestinosActivity;
import com.example.mapadointercambista.adapter.pacote.PacoteAdapter;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.pacote.PacoteStorage;
import com.example.mapadointercambista.navigation.NavigationHelper;
import com.example.mapadointercambista.network.ApiClient;
import com.example.mapadointercambista.ui.decoration.GridSpacingItemDecoration;
import com.example.mapadointercambista.util.AnimationUtils;
import com.example.mapadointercambista.util.AppSettingsUtils;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.example.mapadointercambista.util.PacoteApiMapper;
import com.example.mapadointercambista.util.TransitionHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PacotesActivity extends AppCompatActivity {

    public static final String EXTRA_DESTINO_ID = "destino_id";
    public static final String EXTRA_DESTINO_NOME = "destino_nome";
    private RecyclerView listaPacotes;
    private PacoteAdapter adapter;
    private final List<PacoteIntercambio> pacotesOriginais = new ArrayList<>();
    private final List<PacoteIntercambio> pacotesExibidos = new ArrayList<>();
    private EditText barraPesquisaPacotes;
    private ImageView iconeFiltroPacotes;
    private TextView textoResultadosPacotes;
    private LinearLayout containerVazioPacotes;
    private TextView textoTituloVazioPacotes;
    private TextView textoDescricaoVazioPacotes;
    private View botaoVerDestinos;
    private TextView textoTituloTelaPacotes;
    private TextView textoDescricaoTelaPacotes;
    private String filtroDestinoIdSelecionado = "";
    private String textoBuscaAtual = "";
    private String filtroPaisSelecionado = "Todos";
    private String filtroIdiomaSelecionado = "Todos";
    private String filtroTipoSelecionado = "Todos";
    private String filtroOrdenacaoSelecionado = "Melhor avaliação";

    private boolean carregandoApi = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pacotes);

        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
        inicializarViews();
        aplicarFiltroInicialPorDestino();
        configurarLista();
        configurarBusca();
        configurarAcoes();
        aplicarMicrointeracoes();
        carregarPacotes();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        NavigationHelper.configurarBottomNavigation(this, bottomNav, R.id.nav_mundo);
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarModoImersivo();
        AppSettingsUtils.aplicarPreferencias(this);
        carregarPacotes();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            aplicarModoImersivo();
        }
    }

    private void inicializarViews() {
        listaPacotes = findViewById(R.id.listaPacotes);
        barraPesquisaPacotes = findViewById(R.id.barraPesquisaPacotes);
        iconeFiltroPacotes = findViewById(R.id.iconeFiltroPacotes);
        textoResultadosPacotes = findViewById(R.id.textoResultadosPacotes);
        containerVazioPacotes = findViewById(R.id.containerVazioPacotes);
        textoTituloVazioPacotes = findViewById(R.id.textoTituloVazioPacotes);
        textoDescricaoVazioPacotes = findViewById(R.id.textoDescricaoVazioPacotes);
        botaoVerDestinos = findViewById(R.id.botaoVerDestinos);
        textoTituloTelaPacotes = findViewById(R.id.textoTituloTelaPacotes);
        textoDescricaoTelaPacotes = findViewById(R.id.textoDescricaoTelaPacotes);
    }

    private void aplicarFiltroInicialPorDestino() {
        String destinoId = getIntent().getStringExtra(EXTRA_DESTINO_ID);
        String destinoNome = getIntent().getStringExtra(EXTRA_DESTINO_NOME);

        if (destinoId == null || destinoId.trim().isEmpty()) {
            return;
        }

        filtroDestinoIdSelecionado = destinoId.trim();

        if (destinoNome != null && !destinoNome.trim().isEmpty()) {
            textoTituloTelaPacotes.setText(AppSettingsUtils.traduzirFormatado(
                    this,
                    "Pacotes para %s",
                    "Packages for %s",
                    "Paquetes para %s",
                    destinoNome.trim()
            ));
            textoDescricaoTelaPacotes.setText(AppSettingsUtils.traduzir(
                    this,
                    "Veja oportunidades relacionadas a este destino"
            ));
        }
    }

    private void configurarLista() {
        listaPacotes.setLayoutManager(new GridLayoutManager(this, 2));
        listaPacotes.setHasFixedSize(true);
        listaPacotes.setItemViewCacheSize(10);
        listaPacotes.setItemAnimator(null);

        if (listaPacotes.getItemDecorationCount() == 0) {
            int spacing = 24;
            listaPacotes.addItemDecoration(new GridSpacingItemDecoration(2, spacing, true));
        }

        adapter = new PacoteAdapter(this, pacotesExibidos);
        listaPacotes.setAdapter(adapter);
    }

    private void configurarBusca() {
        barraPesquisaPacotes.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBuscaAtual = InputSecurityUtils.sanitizeUserText(
                        s != null ? s.toString() : ""
                );
                aplicarFiltros();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void configurarAcoes() {
        iconeFiltroPacotes.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            abrirBottomSheetFiltros();
        });

        botaoVerDestinos.setOnClickListener(v -> {
            AnimationUtils.playBounce(v);
            startActivity(new Intent(this, DestinosActivity.class));
            TransitionHelper.slideForward(this);
        });
    }

    private void aplicarMicrointeracoes() {
        AnimationUtils.applyPressAnimation(iconeFiltroPacotes);
        AnimationUtils.applyPressAnimation(barraPesquisaPacotes);
        AnimationUtils.applyPressAnimation(botaoVerDestinos);
    }

    private void carregarPacotes() {
        if (carregandoApi) {
            return;
        }

        carregandoApi = true;
        setLoadingPacotes(true);

        ApiClient.getApiService(this).getPacotes().enqueue(new Callback<List<DestinoResponseDto>>() {
            @Override
            public void onResponse(Call<List<DestinoResponseDto>> call,
                                   Response<List<DestinoResponseDto>> response) {
                carregandoApi = false;
                setLoadingPacotes(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<PacoteIntercambio> pacotesApi = PacoteApiMapper.mapearLista(response.body());
                    List<PacoteIntercambio> pacotesMesclados = mesclarComDadosLocais(pacotesApi);

                    pacotesOriginais.clear();
                    pacotesOriginais.addAll(pacotesMesclados);

                    aplicarFiltros();
                    return;
                }

                carregarPacotesLocaisComoFallback();
            }

            @Override
            public void onFailure(Call<List<DestinoResponseDto>> call, Throwable t) {
                carregandoApi = false;
                setLoadingPacotes(false);
                carregarPacotesLocaisComoFallback();
            }
        });
    }

    private List<PacoteIntercambio> mesclarComDadosLocais(List<PacoteIntercambio> pacotesApi) {
        List<PacoteIntercambio> resultado = new ArrayList<>();

        if (pacotesApi == null) {
            return resultado;
        }

        PacoteStorage storage = new PacoteStorage(this);

        for (PacoteIntercambio pacoteApi : pacotesApi) {
            if (pacoteApi == null || isBlank(pacoteApi.getId())) {
                continue;
            }

            PacoteIntercambio pacoteLocal = storage.buscarPacotePorId(pacoteApi.getId());

            if (pacoteLocal != null) {
                aplicarDadosLocaisNoPacoteApi(pacoteApi, pacoteLocal);
            }

            resultado.add(pacoteApi);
        }

        adicionarPacotesLocaisQueAindaNaoVieramDaApi(resultado, storage);

        return resultado;
    }

    private void aplicarDadosLocaisNoPacoteApi(PacoteIntercambio pacoteApi,
                                               PacoteIntercambio pacoteLocal) {
        if (pacoteApi == null || pacoteLocal == null) {
            return;
        }

        if (isBlank(pacoteApi.getTitulo()) && !isBlank(pacoteLocal.getTitulo())) {
            pacoteApi.setTitulo(pacoteLocal.getTitulo());
        }

        if (isBlank(pacoteApi.getPais()) && !isBlank(pacoteLocal.getPais())) {
            pacoteApi.setPais(pacoteLocal.getPais());
        }

        if (isBlank(pacoteApi.getCidade()) && !isBlank(pacoteLocal.getCidade())) {
            pacoteApi.setCidade(pacoteLocal.getCidade());
        }

        if (isBlank(pacoteApi.getDestinoId()) && !isBlank(pacoteLocal.getDestinoId())) {
            pacoteApi.setDestinoId(pacoteLocal.getDestinoId());
        }

        if (isBlank(pacoteApi.getIdioma()) && !isBlank(pacoteLocal.getIdioma())) {
            pacoteApi.setIdioma(pacoteLocal.getIdioma());
        }

        if (isBlank(pacoteApi.getTipoPrograma()) && !isBlank(pacoteLocal.getTipoPrograma())) {
            pacoteApi.setTipoPrograma(pacoteLocal.getTipoPrograma());
        }

        if (isBlank(pacoteApi.getDuracao()) && !isBlank(pacoteLocal.getDuracao())) {
            pacoteApi.setDuracao(pacoteLocal.getDuracao());
        }

        if (isBlank(pacoteApi.getImagemUri()) && !isBlank(pacoteLocal.getImagemUri())) {
            pacoteApi.setImagemUri(pacoteLocal.getImagemUri());
        }

        if (isBlank(pacoteApi.getPrecoFormatado()) && !isBlank(pacoteLocal.getPrecoFormatado())) {
            pacoteApi.setPrecoFormatado(pacoteLocal.getPrecoFormatado());
        }

        if (isBlank(pacoteApi.getDescricao()) && !isBlank(pacoteLocal.getDescricao())) {
            pacoteApi.setDescricao(pacoteLocal.getDescricao());
        }

        if (isBlank(pacoteApi.getAgenciaNome()) && !isBlank(pacoteLocal.getAgenciaNome())) {
            pacoteApi.setAgenciaNome(pacoteLocal.getAgenciaNome());
        }

        if (isBlank(pacoteApi.getAgenciaUsername()) && !isBlank(pacoteLocal.getAgenciaUsername())) {
            pacoteApi.setAgenciaUsername(pacoteLocal.getAgenciaUsername());
        }

        if (isBlank(pacoteApi.getAgenciaEmail()) && !isBlank(pacoteLocal.getAgenciaEmail())) {
            pacoteApi.setAgenciaEmail(pacoteLocal.getAgenciaEmail());
        }

        pacoteApi.setAtivo(pacoteLocal.isAtivo());
        pacoteApi.setVisualizacoes(Math.max(pacoteApi.getVisualizacoes(), pacoteLocal.getVisualizacoes()));

        if (pacoteLocal.getListaAvaliacoes() != null && !pacoteLocal.getListaAvaliacoes().isEmpty()) {
            pacoteApi.setListaAvaliacoes(pacoteLocal.getListaAvaliacoes());
        }
    }

    private void adicionarPacotesLocaisQueAindaNaoVieramDaApi(List<PacoteIntercambio> resultado,
                                                              PacoteStorage storage) {
        List<PacoteIntercambio> locais = storage.carregarPacotes();

        for (PacoteIntercambio pacoteLocal : locais) {
            if (pacoteLocal == null || isBlank(pacoteLocal.getId())) {
                continue;
            }

            if (!pacoteLocal.getId().startsWith("pacote_")) {
                continue;
            }

            if (!pacoteExisteNaLista(resultado, pacoteLocal.getId())) {
                resultado.add(pacoteLocal);
            }
        }
    }

    private boolean pacoteExisteNaLista(List<PacoteIntercambio> lista, String id) {
        if (lista == null || isBlank(id)) {
            return false;
        }

        for (PacoteIntercambio pacote : lista) {
            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }

        return false;
    }

    private void setLoadingPacotes(boolean loading) {
        if (barraPesquisaPacotes != null) {
            barraPesquisaPacotes.setEnabled(!loading);
            barraPesquisaPacotes.setAlpha(loading ? 0.65f : 1f);
        }

        if (iconeFiltroPacotes != null) {
            iconeFiltroPacotes.setEnabled(!loading);
            iconeFiltroPacotes.setAlpha(loading ? 0.45f : 1f);
        }

        if (loading && textoResultadosPacotes != null) {
            textoResultadosPacotes.setText(AppSettingsUtils.traduzir(this, "Carregando pacotes..."));
        }
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    private void carregarPacotesLocaisComoFallback() {
        pacotesOriginais.clear();
        pacotesOriginais.addAll(new PacoteStorage(this).carregarPacotes());

        aplicarFiltros();

        if (!pacotesOriginais.isEmpty()) {
            Toast.makeText(
                    this,
                    "Não foi possível carregar a API. Exibindo pacotes salvos no app.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void aplicarFiltros() {
        String busca = textoSeguro(textoBuscaAtual).toLowerCase(java.util.Locale.ROOT);

        pacotesExibidos.clear();

        for (PacoteIntercambio pacote : pacotesOriginais) {
            if (pacote == null) {
                continue;
            }
            if (!pacote.isAtivo()) {
                continue;
            }

            String titulo = textoSeguro(pacote.getTitulo()).toLowerCase(java.util.Locale.ROOT);
            String pais = textoSeguro(pacote.getPais()).toLowerCase(java.util.Locale.ROOT);
            String destinoId = textoSeguro(pacote.getDestinoId());
            String cidade = textoSeguro(pacote.getCidade()).toLowerCase(java.util.Locale.ROOT);
            String idioma = textoSeguro(pacote.getIdioma()).toLowerCase(java.util.Locale.ROOT);
            String tipo = textoSeguro(pacote.getTipoPrograma()).toLowerCase(java.util.Locale.ROOT);
            String agencia = textoSeguro(pacote.getAgenciaNome()).toLowerCase(java.util.Locale.ROOT);

            boolean correspondeBusca = busca.isEmpty()
                    || titulo.contains(busca)
                    || pais.contains(busca)
                    || cidade.contains(busca)
                    || idioma.contains(busca)
                    || tipo.contains(busca)
                    || agencia.contains(busca);

            boolean correspondePais = filtroPaisSelecionado.equals("Todos")
                    || pais.equalsIgnoreCase(filtroPaisSelecionado);

            boolean correspondeDestinoInicial = filtroDestinoIdSelecionado.isEmpty()
                    || destinoId.equalsIgnoreCase(filtroDestinoIdSelecionado);

            boolean correspondeIdioma = filtroIdiomaSelecionado.equals("Todos")
                    || idioma.equalsIgnoreCase(filtroIdiomaSelecionado);

            boolean correspondeTipo = filtroTipoSelecionado.equals("Todos")
                    || tipo.equalsIgnoreCase(filtroTipoSelecionado);

            if (correspondeBusca
                    && correspondePais
                    && correspondeIdioma
                    && correspondeTipo
                    && correspondeDestinoInicial) {
                pacotesExibidos.add(pacote);
            }
        }

        ordenarPacotes();
        adapter.notifyDataSetChanged();
        atualizarResultados();
        atualizarEstadoVazio();
    }

    private void ordenarPacotes() {
        switch (filtroOrdenacaoSelecionado) {
            case "Menor preço":
                Collections.sort(pacotesExibidos, (a, b) ->
                        Integer.compare(extrairPreco(a.getPrecoFormatado()), extrairPreco(b.getPrecoFormatado()))
                );
                break;

            case "Mais avaliações":
                Collections.sort(pacotesExibidos, (a, b) ->
                        Integer.compare(b.getAvaliacoes(), a.getAvaliacoes())
                );
                break;

            case "Melhor avaliação":
            default:
                Collections.sort(pacotesExibidos, (a, b) ->
                        Float.compare(b.getNota(), a.getNota())
                );
                break;
        }
    }

    private void atualizarResultados() {
        int quantidade = pacotesExibidos.size();
        textoResultadosPacotes.setText(AppSettingsUtils.traduzirFormatado(
                this,
                quantidade == 1 ? "1 pacote encontrado" : "%d pacotes encontrados",
                quantidade == 1 ? "1 package found" : "%d packages found",
                quantidade == 1 ? "1 paquete encontrado" : "%d paquetes encontrados",
                quantidade
        ));
    }

    private void atualizarEstadoVazio() {
        boolean vazio = pacotesExibidos.isEmpty();

        containerVazioPacotes.setVisibility(vazio ? View.VISIBLE : View.GONE);
        listaPacotes.setVisibility(vazio ? View.GONE : View.VISIBLE);

        if (!vazio) {
            return;
        }

        textoTituloVazioPacotes.setText(AppSettingsUtils.traduzir(this, "Nenhum pacote encontrado"));
        textoDescricaoVazioPacotes.setText(AppSettingsUtils.traduzir(
                this,
                "Tente ajustar os filtros ou buscar por outro pais, idioma, cidade ou agencia"
        ));
    }

    private void abrirBottomSheetFiltros() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        android.view.ViewGroup root = findViewById(android.R.id.content);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_filtros_pacotes, root, false);
        dialog.setContentView(view);

        View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            bottomSheet.setBackgroundResource(android.R.color.transparent);
        }

        Spinner spinnerPais = view.findViewById(R.id.spinnerFiltroPaisPacote);
        Spinner spinnerIdioma = view.findViewById(R.id.spinnerFiltroIdiomaPacote);
        Spinner spinnerTipo = view.findViewById(R.id.spinnerFiltroTipoPacote);
        Spinner spinnerOrdenacao = view.findViewById(R.id.spinnerFiltroOrdenacaoPacote);

        List<String> paises = criarListaPaises();
        List<String> idiomas = criarListaIdiomas();
        List<String> tipos = criarListaTipos();
        List<String> ordenacoes = criarListaOrdenacoes();

        spinnerPais.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, paises));
        spinnerIdioma.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, idiomas));
        spinnerTipo.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tipos));
        spinnerOrdenacao.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ordenacoes));

        spinnerPais.setSelection(Math.max(0, paises.indexOf(filtroPaisSelecionado)));
        spinnerIdioma.setSelection(Math.max(0, idiomas.indexOf(filtroIdiomaSelecionado)));
        spinnerTipo.setSelection(Math.max(0, tipos.indexOf(filtroTipoSelecionado)));
        spinnerOrdenacao.setSelection(Math.max(0, ordenacoes.indexOf(filtroOrdenacaoSelecionado)));

        view.findViewById(R.id.botaoLimparFiltrosPacotes).setOnClickListener(v -> {
            limparFiltros();
            dialog.dismiss();
        });

        view.findViewById(R.id.botaoAplicarFiltrosPacotes).setOnClickListener(v -> {
            filtroPaisSelecionado = spinnerPais.getSelectedItem().toString();
            filtroIdiomaSelecionado = spinnerIdioma.getSelectedItem().toString();
            filtroTipoSelecionado = spinnerTipo.getSelectedItem().toString();
            filtroOrdenacaoSelecionado = spinnerOrdenacao.getSelectedItem().toString();

            aplicarFiltros();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void limparFiltros() {
        filtroPaisSelecionado = "Todos";
        filtroIdiomaSelecionado = "Todos";
        filtroTipoSelecionado = "Todos";
        filtroOrdenacaoSelecionado = "Melhor avaliação";
        textoBuscaAtual = "";

        barraPesquisaPacotes.setText("");
        aplicarFiltros();
    }

    private List<String> criarListaPaises() {
        Set<String> unicos = new LinkedHashSet<>();
        unicos.add("Todos");

        for (PacoteIntercambio pacote : pacotesOriginais) {
            if (pacote != null && pacote.getPais() != null && !pacote.getPais().trim().isEmpty()) {
                unicos.add(pacote.getPais());
            }
        }

        return new ArrayList<>(unicos);
    }

    private List<String> criarListaIdiomas() {
        Set<String> unicos = new LinkedHashSet<>();
        unicos.add("Todos");

        for (PacoteIntercambio pacote : pacotesOriginais) {
            if (pacote != null && pacote.getIdioma() != null && !pacote.getIdioma().trim().isEmpty()) {
                unicos.add(pacote.getIdioma());
            }
        }

        return new ArrayList<>(unicos);
    }

    private List<String> criarListaTipos() {
        Set<String> unicos = new LinkedHashSet<>();
        unicos.add("Todos");

        for (PacoteIntercambio pacote : pacotesOriginais) {
            if (pacote != null && pacote.getTipoPrograma() != null && !pacote.getTipoPrograma().trim().isEmpty()) {
                unicos.add(pacote.getTipoPrograma());
            }
        }

        return new ArrayList<>(unicos);
    }

    private List<String> criarListaOrdenacoes() {
        List<String> lista = new ArrayList<>();
        lista.add("Melhor avaliação");
        lista.add("Mais avaliações");
        lista.add("Menor preço");
        return lista;
    }

    private int extrairPreco(String precoFormatado) {
        if (precoFormatado == null) {
            return Integer.MAX_VALUE;
        }

        String numeros = precoFormatado.replaceAll("\\D", "");

        if (numeros.isEmpty()) {
            return Integer.MAX_VALUE;
        }

        try {
            return Integer.parseInt(numeros);
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    private String textoSeguro(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor != null ? valor : "");
    }

    private void aplicarModoImersivo() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }
}
