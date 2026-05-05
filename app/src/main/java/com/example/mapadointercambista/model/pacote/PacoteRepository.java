package com.example.mapadointercambista.model.pacote;

import java.util.ArrayList;
import java.util.List;

public class PacoteRepository {

    public static List<PacoteIntercambio> getPacotes() {
        List<PacoteIntercambio> lista = new ArrayList<>();

        lista.add(new PacoteIntercambio(
                "pacote_oxford_8_sem",
                "Inglês em Oxford",
                "Inglaterra",
                "Oxford",
                "destino_oxford",
                "Inglês",
                "Curso de idioma",
                "8 semanas",
                "Explore Abroad",
                "explore.abroad",
                "contato@exploreabroad.com",
                "inglaterra",
                "R$ 12.500",
                "Pacote de intercâmbio em Oxford com curso de inglês, suporte da agência e orientação pré-embarque.",
                4.8f,
                24,
                true
        ));

        lista.add(new PacoteIntercambio(
                "pacote_toronto_12_sem",
                "Inglês em Toronto",
                "Canadá",
                "Toronto",
                "destino_toronto",
                "Inglês",
                "Curso de idioma",
                "12 semanas",
                "Journey Hub",
                "journey.hub",
                "contato@journeyhub.com",
                "toronto",
                "R$ 18.900",
                "Experiência no Canadá com curso de inglês, apoio documental e acompanhamento durante o intercâmbio.",
                4.7f,
                18,
                true
        ));

        lista.add(new PacoteIntercambio(
                "pacote_lisboa_graduacao",
                "Experiência acadêmica em Lisboa",
                "Portugal",
                "Lisboa",
                "destino_lisboa",
                "Português",
                "Acadêmico",
                "6 meses",
                "Gateway Exchange",
                "gateway.exchange",
                "contato@gatewayexchange.com",
                "lisboa",
                "R$ 21.400",
                "Pacote voltado para estudantes que desejam viver uma experiência acadêmica em Portugal.",
                4.6f,
                15,
                true
        ));

        lista.add(new PacoteIntercambio(
                "pacote_kyoto_cultura",
                "Japonês e cultura em Kyoto",
                "Japão",
                "Kyoto",
                "destino_kyoto",
                "Japonês",
                "Idioma e cultura",
                "10 semanas",
                "Journey Hub",
                "journey.hub",
                "contato@journeyhub.com",
                "japao",
                "R$ 24.800",
                "Programa para estudar japonês e conhecer a cultura tradicional de Kyoto.",
                4.9f,
                31,
                true
        ));

        lista.add(new PacoteIntercambio(
                "pacote_barcelona_espanhol",
                "Espanhol em Barcelona",
                "Espanha",
                "Barcelona",
                "destino_barcelona",
                "Espanhol",
                "Curso de idioma",
                "8 semanas",
                "Explore Abroad",
                "explore.abroad",
                "contato@exploreabroad.com",
                "barcelona",
                "R$ 14.700",
                "Pacote de espanhol em Barcelona com foco em vivência cultural, estudo e suporte local.",
                4.5f,
                12,
                true
        ));

        return lista;
    }
}