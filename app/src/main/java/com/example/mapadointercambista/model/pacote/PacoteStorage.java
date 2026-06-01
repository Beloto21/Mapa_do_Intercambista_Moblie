package com.example.mapadointercambista.model.pacote;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PacoteStorage {

    private static final String PREF_NAME = "mapa_intercambista_pacotes";
    private static final String KEY_PACOTES = "pacotes";

    private final SharedPreferences prefs;
    private final Gson gson;

    public PacoteStorage(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public List<PacoteIntercambio> carregarPacotes() {
        String json = prefs.getString(KEY_PACOTES, null);

        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }

        Type type = new TypeToken<List<PacoteIntercambio>>() {}.getType();
        List<PacoteIntercambio> pacotes = gson.fromJson(json, type);

        if (pacotes == null) {
            return new ArrayList<>();
        }

        boolean pacotesAtualizados = false;

        if (pacotes.removeIf(this::isPacoteMockado)) {
            pacotesAtualizados = true;
        }

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote != null) {
                if (pacote.atualizarAvaliacoesPadraoSeNecessario()) {
                    pacotesAtualizados = true;
                } else {
                    pacote.recalcularResumoAvaliacoes();
                }
            }
        }

        if (pacotesAtualizados) {
            salvarPacotes(pacotes);
        }

        return pacotes;
    }

    public void salvarPacotes(List<PacoteIntercambio> pacotes) {
        prefs.edit().putString(KEY_PACOTES, gson.toJson(pacotes)).apply();
    }

    public PacoteIntercambio buscarPacotePorId(String pacoteId) {
        if (pacoteId == null || pacoteId.trim().isEmpty()) {
            return null;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(pacoteId)) {
                return pacote;
            }
        }

        return null;
    }

    public boolean adicionarPacote(PacoteIntercambio novoPacote) {
        if (novoPacote == null || novoPacote.getId() == null || novoPacote.getId().trim().isEmpty()) {
            return false;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(novoPacote.getId())) {
                return false;
            }
        }

        pacotes.add(0, novoPacote);
        salvarPacotes(pacotes);
        return true;
    }

    public String gerarNovoIdPacote() {
        return "pacote_" + System.currentTimeMillis();
    }

    public void resetarPacotesIniciais() {
        salvarPacotes(new ArrayList<>());
    }

    public boolean adicionarAvaliacao(String pacoteId, AvaliacaoPacote avaliacao) {
        if (pacoteId == null || pacoteId.trim().isEmpty() || avaliacao == null) {
            return false;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();
        boolean encontrado = false;

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(pacoteId)) {
                pacote.adicionarAvaliacao(avaliacao);
                encontrado = true;
                break;
            }
        }

        if (encontrado) {
            salvarPacotes(pacotes);
        }

        return encontrado;
    }

    public boolean atualizarPacote(PacoteIntercambio pacoteAtualizado) {
        if (pacoteAtualizado == null
                || pacoteAtualizado.getId() == null
                || pacoteAtualizado.getId().trim().isEmpty()) {
            return false;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();

        for (int i = 0; i < pacotes.size(); i++) {
            PacoteIntercambio pacote = pacotes.get(i);

            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(pacoteAtualizado.getId())) {

                pacotes.set(i, pacoteAtualizado);
                salvarPacotes(pacotes);
                return true;
            }
        }

        return false;
    }

    public boolean registrarVisualizacao(String pacoteId) {
        if (pacoteId == null || pacoteId.trim().isEmpty()) {
            return false;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(pacoteId)) {

                pacote.incrementarVisualizacao();
                salvarPacotes(pacotes);
                return true;
            }
        }

        return false;
    }

    public boolean atualizarStatusPacote(String pacoteId, boolean ativo) {
        if (pacoteId == null || pacoteId.trim().isEmpty()) {
            return false;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(pacoteId)) {

                pacote.setAtivo(ativo);
                salvarPacotes(pacotes);
                return true;
            }
        }

        return false;
    }

    public boolean excluirPacote(String pacoteId) {
        if (pacoteId == null || pacoteId.trim().isEmpty()) {
            return false;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();

        for (int i = 0; i < pacotes.size(); i++) {
            PacoteIntercambio pacote = pacotes.get(i);

            if (pacote != null
                    && pacote.getId() != null
                    && pacote.getId().equalsIgnoreCase(pacoteId)) {

                pacotes.remove(i);
                salvarPacotes(pacotes);
                return true;
            }
        }

        return false;
    }

    public int atualizarUsernameAgenciaNosPacotes(String emailAgencia,
                                                  String usernameAntigo,
                                                  String usernameNovo) {
        String emailSeguro = normalizar(emailAgencia);
        String usernameAntigoSeguro = normalizar(usernameAntigo);
        String usernameNovoSeguro = normalizar(usernameNovo);

        if (usernameNovoSeguro.isEmpty()) {
            return 0;
        }

        List<PacoteIntercambio> pacotes = carregarPacotes();
        int alterados = 0;

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote == null) {
                continue;
            }

            String pacoteEmail = normalizar(pacote.getAgenciaEmail());
            String pacoteUsername = normalizar(pacote.getAgenciaUsername());

            boolean pertencePorEmail = !emailSeguro.isEmpty() && pacoteEmail.equals(emailSeguro);
            boolean pertencePorUsernameAntigo = !usernameAntigoSeguro.isEmpty()
                    && pacoteUsername.equals(usernameAntigoSeguro);

            if (pertencePorEmail || pertencePorUsernameAntigo) {
                pacote.setAgenciaUsername(usernameNovoSeguro);
                alterados++;
            }
        }

        if (alterados > 0) {
            salvarPacotes(pacotes);
        }

        return alterados;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private boolean isPacoteMockado(PacoteIntercambio pacote) {
        if (pacote == null || pacote.getId() == null) {
            return false;
        }

        String id = normalizar(pacote.getId());
        return id.equals("pacote_oxford_8_sem")
                || id.equals("pacote_toronto_12_sem")
                || id.equals("pacote_lisboa_graduacao")
                || id.equals("pacote_kyoto_cultura")
                || id.equals("pacote_barcelona_espanhol");
    }
}
