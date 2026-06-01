package com.example.mapadointercambista.model.destino;

import java.util.ArrayList;
import java.util.List;

public class DestinoRepository {

    public static List<Destino> getDestinos() {
        List<Destino> lista = new ArrayList<>();
        lista.add(new Destino(
                "destino_oxford",
                "Inglaterra - Oxford",
                "inglaterra",
                "Inglaterra",
                "Europa",
                "Ingles",
                "Libra Esterlina",
                "Oxford e uma cidade historica e academica, conhecida por abrigar uma das universidades mais prestigiadas do mundo.",
                new ArrayList<>(),
                new ArrayList<>()
        ));

        lista.add(new Destino(
                "destino_kyoto",
                "Japao - Kyoto",
                "japao",
                "Japao",
                "Asia",
                "Japones",
                "Iene",
                "Kyoto e famosa por seus templos e cultura tradicional.",
                new ArrayList<>(),
                new ArrayList<>()
        ));

        lista.add(new Destino(
                "destino_berlim",
                "Alemanha - Berlim",
                "alemanha",
                "Alemanha",
                "Europa",
                "Alemao",
                "Euro",
                "Berlim e uma cidade moderna e multicultural.",
                new ArrayList<>(),
                new ArrayList<>()
        ));

        lista.add(new Destino(
                "destino_toronto",
                "Canada - Toronto",
                "toronto",
                "Canada",
                "America do Norte",
                "Ingles",
                "Dolar Canadense",
                "Toronto e um dos destinos mais procurados por intercambistas.",
                new ArrayList<>(),
                new ArrayList<>()
        ));

        lista.add(new Destino(
                "destino_barcelona",
                "Espanha - Barcelona",
                "barcelona",
                "Espanha",
                "Europa",
                "Espanhol",
                "Euro",
                "Barcelona mistura cultura, praia e educacao.",
                new ArrayList<>(),
                new ArrayList<>()
        ));

        lista.add(new Destino(
                "destino_sydney",
                "Australia - Sydney",
                "australia",
                "Australia",
                "Oceania",
                "Ingles",
                "Dolar Australiano",
                "Sydney e conhecida por sua qualidade de vida.",
                new ArrayList<>(),
                new ArrayList<>()
        ));

        lista.add(new Destino(
                "destino_lisboa",
                "Portugal - Lisboa",
                "lisboa",
                "Portugal",
                "Europa",
                "Portugues",
                "Euro",
                "Lisboa e um otimo destino com custo acessivel.",
                new ArrayList<>(),
                new ArrayList<>()
        ));

        return lista;
    }
}
