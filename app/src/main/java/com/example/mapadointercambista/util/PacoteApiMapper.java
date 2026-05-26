package com.example.mapadointercambista.util;

import com.example.mapadointercambista.BuildConfig;
import com.example.mapadointercambista.dto.response.AgenciaResponseDto;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.dto.response.PaisResponseDto;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PacoteApiMapper {

    private PacoteApiMapper() {
    }

    public static List<PacoteIntercambio> mapearLista(List<DestinoResponseDto> responses) {
        List<PacoteIntercambio> pacotes = new ArrayList<>();

        if (responses == null) {
            return pacotes;
        }

        for (DestinoResponseDto response : responses) {
            PacoteIntercambio pacote = mapear(response);

            if (pacote != null) {
                pacotes.add(pacote);
            }
        }

        return pacotes;
    }

    public static PacoteIntercambio mapear(DestinoResponseDto response) {
        if (response == null || isBlank(response.getId())) {
            return null;
        }

        PaisResponseDto pais = response.getPaisResponse();
        AgenciaResponseDto agencia = response.getAgenciaResponse();

        String cidade = sanitizar(response.getCidade());
        String nomePais = pais != null ? sanitizar(pais.getNome()) : "";
        String idPais = pais != null ? sanitizar(pais.getId()) : "";
        String idioma = pais != null ? sanitizar(pais.getIdiomaPrincipal()) : "";
        String universidade = sanitizar(response.getUniversidade());

        String nomeAgencia = agencia != null ? sanitizar(agencia.getNomeFantasia()) : "Agência parceira";
        String usernameAgencia = agencia != null ? sanitizar(agencia.getUsername()) : "";
        String emailAgencia = agencia != null ? sanitizar(agencia.getEmail()) : "";
        String fotoAgencia = agencia != null ? normalizarUrlArquivoApi(agencia.getUrlFotoPerfil()) : "";

        String tipoPrograma = sanitizar(response.getTipoPrograma());

        if (isBlank(tipoPrograma)) {
            tipoPrograma = !isBlank(universidade) ? universidade : "Programa de intercâmbio";
        }

        String duracao = formatarDuracao(response.getDuracao(), response.getTipoDuracao());
        String titulo = montarTitulo(cidade, nomePais, universidade, tipoPrograma);

        PacoteIntercambio pacote = new PacoteIntercambio(
                response.getId(),
                titulo,
                nomePais,
                cidade,
                idPais,
                idioma,
                tipoPrograma,
                duracao,
                nomeAgencia,
                usernameAgencia,
                emailAgencia,
                "",
                formatarPreco(response.getPreco()),
                sanitizar(response.getDescricao()),
                0f,
                0,
                response.isAtivo()
        );

        pacote.setImagemUri(normalizarUrlArquivoApi(response.getUrlFoto()));
        pacote.setVisualizacoes(0);
        pacote.setAgenciaFotoUri(fotoAgencia);

        return pacote;
    }

    private static String montarTitulo(String cidade,
                                       String pais,
                                       String universidade,
                                       String tipoPrograma) {
        if (!isBlank(universidade) && !isBlank(cidade)) {
            return universidade + " em " + cidade;
        }

        if (!isBlank(tipoPrograma) && !isBlank(cidade)) {
            return tipoPrograma + " em " + cidade;
        }

        if (!isBlank(cidade) && !isBlank(pais)) {
            return "Intercâmbio em " + cidade + ", " + pais;
        }

        if (!isBlank(pais)) {
            return "Intercâmbio em " + pais;
        }

        return "Pacote de intercâmbio";
    }

    private static String formatarDuracao(int duracao, String tipoDuracao) {
        if (duracao <= 0) {
            return "Consulte a agência";
        }

        String tipo = normalizarUnidadeDuracao(sanitizar(tipoDuracao), duracao);

        if (tipo.isEmpty()) {
            tipo = duracao == 1 ? "semana" : "semanas";
        }

        return duracao + " " + tipo;
    }

    private static String normalizarUnidadeDuracao(String tipoDuracao, int duracao) {
        if (tipoDuracao == null || tipoDuracao.trim().isEmpty()) {
            return "";
        }

        String tipo = tipoDuracao.trim().toLowerCase(Locale.ROOT);

        if (tipo.contains("dia")) {
            return duracao == 1 ? "dia" : "dias";
        }

        if (tipo.contains("semana")) {
            return duracao == 1 ? "semana" : "semanas";
        }

        if (tipo.contains("mes") || tipo.contains("mês") || tipo.contains("mÃªs")) {
            return duracao == 1 ? "mês" : "meses";
        }

        if (tipo.contains("ano")) {
            return duracao == 1 ? "ano" : "anos";
        }

        return "";
    }

    private static String formatarPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            return "Preço sob consulta";
        }

        NumberFormat formatador = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return formatador.format(preco);
    }

    public static String normalizarUrlArquivoApi(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "";
        }

        String segura = url.trim();

        if (segura.startsWith("https://")) {
            return segura;
        }

        if (segura.startsWith("http://")) {
            return "";
        }

        String baseUrl = BuildConfig.API_BASE_URL;

        if (baseUrl.endsWith("/") && segura.startsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1) + segura;
        }

        if (!baseUrl.endsWith("/") && !segura.startsWith("/")) {
            return baseUrl + "/" + segura;
        }

        return baseUrl + segura;
    }

    private static String sanitizar(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor != null ? valor : "").trim();
    }

    private static boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
