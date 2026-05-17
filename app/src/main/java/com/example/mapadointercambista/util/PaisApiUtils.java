package com.example.mapadointercambista.util;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class PaisApiUtils {

    private static final Map<String, String> PAISES = new HashMap<>();

    static {
        adicionar("US", "Estados Unidos", "EUA", "United States");
        adicionar("CA", "Canadá", "Canada");
        adicionar("GB", "Reino Unido", "Inglaterra", "UK", "United Kingdom");
        adicionar("IE", "Irlanda", "Ireland");
        adicionar("AU", "Austrália", "Australia");
        adicionar("NZ", "Nova Zelândia", "New Zealand");
        adicionar("FR", "França", "France");
        adicionar("DE", "Alemanha", "Germany");
        adicionar("ES", "Espanha", "Spain");
        adicionar("IT", "Itália", "Italy");
        adicionar("PT", "Portugal");
        adicionar("NL", "Países Baixos", "Holanda", "Netherlands");
        adicionar("BE", "Bélgica", "Belgium");
        adicionar("CH", "Suíça", "Switzerland");
        adicionar("AT", "Áustria", "Austria");
        adicionar("SE", "Suécia", "Sweden");
        adicionar("NO", "Noruega", "Norway");
        adicionar("DK", "Dinamarca", "Denmark");
        adicionar("FI", "Finlândia", "Finland");
        adicionar("PL", "Polônia", "Poland");
        adicionar("CZ", "República Tcheca", "Tchéquia", "Czech Republic");
        adicionar("HU", "Hungria", "Hungary");
        adicionar("GR", "Grécia", "Greece");
        adicionar("TR", "Turquia", "Turkey");
        adicionar("JP", "Japão", "Japan");
        adicionar("KR", "Coreia do Sul", "South Korea");
        adicionar("CN", "China");
        adicionar("IN", "Índia", "India");
        adicionar("TH", "Tailândia", "Thailand");
        adicionar("SG", "Singapura", "Singapore");
        adicionar("MY", "Malásia", "Malaysia");
        adicionar("ID", "Indonésia", "Indonesia");
        adicionar("PH", "Filipinas", "Philippines");
        adicionar("VN", "Vietnã", "Vietnam");
        adicionar("AE", "Emirados Árabes Unidos", "UAE");
        adicionar("IL", "Israel");
        adicionar("SA", "Arábia Saudita", "Saudi Arabia");
        adicionar("ZA", "África do Sul", "South Africa");
        adicionar("EG", "Egito", "Egypt");
        adicionar("MA", "Marrocos", "Morocco");
        adicionar("BR", "Brasil", "Brazil");
        adicionar("AR", "Argentina");
        adicionar("CL", "Chile");
        adicionar("CO", "Colômbia", "Colombia");
        adicionar("MX", "México", "Mexico");
        adicionar("PE", "Peru");
        adicionar("UY", "Uruguai", "Uruguay");
        adicionar("CR", "Costa Rica");
        adicionar("PA", "Panamá", "Panama");
    }

    private PaisApiUtils() {
    }

    private static void adicionar(String id, String... nomes) {
        PAISES.put(normalizar(id), id);

        for (String nome : nomes) {
            PAISES.put(normalizar(nome), id);
        }
    }

    public static String obterIdPais(String texto) {
        String chave = normalizar(texto);

        if (chave.isEmpty()) {
            return "";
        }

        String id = PAISES.get(chave);
        return id != null ? id : "";
    }

    private static String normalizar(String valor) {
        if (valor == null) {
            return "";
        }

        String semAcento = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        return semAcento.toLowerCase(Locale.ROOT);
    }
}