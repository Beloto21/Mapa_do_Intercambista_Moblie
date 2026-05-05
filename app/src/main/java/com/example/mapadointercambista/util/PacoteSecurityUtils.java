package com.example.mapadointercambista.util;

import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.example.mapadointercambista.model.user.SessionManager;

public class PacoteSecurityUtils {

    private PacoteSecurityUtils() {
        // Classe utilitária
    }

    public static boolean pacotePertenceAgenciaLogada(PacoteIntercambio pacote,
                                                      SessionManager sessionManager) {
        if (pacote == null || sessionManager == null) {
            return false;
        }

        if (!sessionManager.estaLogado() || !sessionManager.isContaAgencia()) {
            return false;
        }

        String pacoteUsername = normalizar(pacote.getAgenciaUsername());
        String pacoteEmail = normalizar(pacote.getAgenciaEmail());
        String pacoteAgenciaNome = normalizar(pacote.getAgenciaNome());

        String usernameLogado = normalizar(sessionManager.getAgenciaUsername());
        String emailLogado = normalizar(sessionManager.getEmailUsuario());
        String nomeLogado = normalizar(sessionManager.getAgenciaNomeFantasia());

        if (!usernameLogado.isEmpty() && pacoteUsername.equals(usernameLogado)) {
            return true;
        }

        if (!emailLogado.isEmpty() && pacoteEmail.equals(emailLogado)) {
            return true;
        }

        return !nomeLogado.isEmpty() && pacoteAgenciaNome.equals(nomeLogado);
    }

    public static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase();
    }
}