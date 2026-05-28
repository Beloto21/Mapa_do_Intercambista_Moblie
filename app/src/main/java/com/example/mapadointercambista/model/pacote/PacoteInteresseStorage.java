package com.example.mapadointercambista.model.pacote;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.mapadointercambista.model.user.SessionManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PacoteInteresseStorage {

    private static final String PREF_NAME = "pacote_interesse_storage";
    private static final String KEY_INTERESSES = "interesses";

    private final SharedPreferences prefs;
    private final Gson gson;

    public PacoteInteresseStorage(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public boolean registrarInteresse(PacoteIntercambio pacote, SessionManager sessionManager) {
        if (pacote == null || sessionManager == null) {
            return false;
        }

        String pacoteId = valorSeguro(pacote.getId());
        String usuarioEmail = valorSeguro(sessionManager.getEmailUsuario()).toLowerCase(Locale.ROOT);
        String usuarioUsername = valorSeguro(sessionManager.getUsernameAutorForum()).toLowerCase(Locale.ROOT);
        String usuarioKey = !usuarioEmail.isEmpty() ? usuarioEmail : usuarioUsername;

        if (pacoteId.isEmpty() || usuarioKey.isEmpty()) {
            return false;
        }

        List<InteressePacote> interesses = carregarTodos();
        String idInteresse = criarIdInteresse(pacoteId, usuarioKey);

        for (InteressePacote interesse : interesses) {
            if (interesse != null && idInteresse.equals(interesse.getId())) {
                return false;
            }
        }

        interesses.add(0, new InteressePacote(
                idInteresse,
                pacoteId,
                valorSeguro(pacote.getTitulo()),
                valorSeguro(pacote.getAgenciaUsername()).toLowerCase(Locale.ROOT),
                valorSeguro(pacote.getAgenciaEmail()).toLowerCase(Locale.ROOT),
                valorSeguro(pacote.getAgenciaNome()),
                valorSeguro(sessionManager.getNomeUsuario()),
                usuarioEmail,
                usuarioUsername,
                System.currentTimeMillis(),
                false
        ));

        salvarTodos(interesses);
        return true;
    }

    public List<InteressePacote> carregarInteressesPendentesDaAgencia(String agenciaUsername,
                                                                      String agenciaEmail) {
        String usernameSeguro = normalizarIdentidade(agenciaUsername);
        String emailSeguro = valorSeguro(agenciaEmail).toLowerCase(Locale.ROOT);
        List<InteressePacote> pendentes = new ArrayList<>();

        for (InteressePacote interesse : carregarTodos()) {
            if (interesse == null || interesse.isNotificadoAgencia()) {
                continue;
            }

            boolean mesmaAgenciaPorUsername = !usernameSeguro.isEmpty()
                    && usernameSeguro.equals(normalizarIdentidade(interesse.getAgenciaUsername()));
            boolean mesmaAgenciaPorEmail = !emailSeguro.isEmpty()
                    && emailSeguro.equals(valorSeguro(interesse.getAgenciaEmail()).toLowerCase(Locale.ROOT));

            if (mesmaAgenciaPorUsername || mesmaAgenciaPorEmail) {
                pendentes.add(interesse);
            }
        }

        return pendentes;
    }

    public void marcarComoNotificados(List<InteressePacote> interessesNotificados) {
        if (interessesNotificados == null || interessesNotificados.isEmpty()) {
            return;
        }

        Set<String> ids = new HashSet<>();
        for (InteressePacote interesse : interessesNotificados) {
            if (interesse != null && !valorSeguro(interesse.getId()).isEmpty()) {
                ids.add(interesse.getId());
            }
        }

        if (ids.isEmpty()) {
            return;
        }

        List<InteressePacote> interesses = carregarTodos();
        boolean alterou = false;

        for (InteressePacote interesse : interesses) {
            if (interesse != null && ids.contains(interesse.getId()) && !interesse.isNotificadoAgencia()) {
                interesse.setNotificadoAgencia(true);
                alterou = true;
            }
        }

        if (alterou) {
            salvarTodos(interesses);
        }
    }

    private List<InteressePacote> carregarTodos() {
        String json = prefs.getString(KEY_INTERESSES, null);
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }

        Type type = new TypeToken<List<InteressePacote>>() {}.getType();
        List<InteressePacote> interesses = gson.fromJson(json, type);
        return interesses != null ? interesses : new ArrayList<>();
    }

    private void salvarTodos(List<InteressePacote> interesses) {
        prefs.edit().putString(KEY_INTERESSES, gson.toJson(interesses)).apply();
    }

    private String criarIdInteresse(String pacoteId, String usuarioKey) {
        return normalizarIdentidade(pacoteId) + "_" + normalizarIdentidade(usuarioKey);
    }

    private String normalizarIdentidade(String valor) {
        return valorSeguro(valor)
                .replace("@", "")
                .toLowerCase(Locale.ROOT);
    }

    private String valorSeguro(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static class InteressePacote {
        private String id;
        private String pacoteId;
        private String pacoteTitulo;
        private String agenciaUsername;
        private String agenciaEmail;
        private String agenciaNome;
        private String usuarioNome;
        private String usuarioEmail;
        private String usuarioUsername;
        private long criadoEm;
        private boolean notificadoAgencia;

        public InteressePacote() {
        }

        public InteressePacote(String id,
                               String pacoteId,
                               String pacoteTitulo,
                               String agenciaUsername,
                               String agenciaEmail,
                               String agenciaNome,
                               String usuarioNome,
                               String usuarioEmail,
                               String usuarioUsername,
                               long criadoEm,
                               boolean notificadoAgencia) {
            this.id = id;
            this.pacoteId = pacoteId;
            this.pacoteTitulo = pacoteTitulo;
            this.agenciaUsername = agenciaUsername;
            this.agenciaEmail = agenciaEmail;
            this.agenciaNome = agenciaNome;
            this.usuarioNome = usuarioNome;
            this.usuarioEmail = usuarioEmail;
            this.usuarioUsername = usuarioUsername;
            this.criadoEm = criadoEm;
            this.notificadoAgencia = notificadoAgencia;
        }

        public String getId() {
            return id;
        }

        public String getPacoteId() {
            return pacoteId;
        }

        public String getPacoteTitulo() {
            return pacoteTitulo;
        }

        public String getAgenciaUsername() {
            return agenciaUsername;
        }

        public String getAgenciaEmail() {
            return agenciaEmail;
        }

        public String getAgenciaNome() {
            return agenciaNome;
        }

        public String getUsuarioNome() {
            return usuarioNome;
        }

        public String getUsuarioEmail() {
            return usuarioEmail;
        }

        public String getUsuarioUsername() {
            return usuarioUsername;
        }

        public long getCriadoEm() {
            return criadoEm;
        }

        public boolean isNotificadoAgencia() {
            return notificadoAgencia;
        }

        public void setNotificadoAgencia(boolean notificadoAgencia) {
            this.notificadoAgencia = notificadoAgencia;
        }
    }
}
