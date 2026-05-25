package com.example.mapadointercambista.util;

import com.example.mapadointercambista.BuildConfig;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.dto.response.IntercambistaResponseDto;
import com.example.mapadointercambista.dto.response.RespostaResponseDto;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.forum.RespostaForum;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ForumApiMapper {

    private ForumApiMapper() {
    }

    public static List<PostForum> mapearForuns(List<ForumResponseDto> responses) {
        List<PostForum> posts = new ArrayList<>();

        if (responses == null) {
            return posts;
        }

        for (ForumResponseDto response : responses) {
            PostForum post = mapearForum(response);
            if (post != null) {
                posts.add(post);
            }
        }

        return posts;
    }

    public static PostForum mapearForum(ForumResponseDto response) {
        if (response == null || isBlank(response.getId())) {
            return null;
        }

        IntercambistaResponseDto autor = response.getIntercambista();

        String username = autor != null ? textoSeguro(autor.getUsername()) : "";
        String nome = autor != null ? textoSeguro(autor.getNome()) : "";
        String foto = autor != null ? normalizarUrlArquivoApi(autor.getUrlFotoPerfil()) : "";

        if (nome.isEmpty()) {
            nome = !username.isEmpty() ? username : "Intercambista";
        }

        PostForum post = new PostForum(
                response.getId(),
                nome,
                username,
                foto,
                textoSeguro(response.getTitulo()),
                textoSeguro(response.getComentario()),
                normalizarUrlArquivoApi(response.getUrlFotoDestino()),
                parseDataApi(response.getCreatedAt()),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );

        post.setLikesServidor(response.getLikes() != null ? response.getLikes() : 0);
        post.setDislikesServidor(response.getDislikes() != null ? response.getDislikes() : 0);

        if (response.getQuantidadeRespostas() != null) {
            post.setQuantidadeRespostasServidor(response.getQuantidadeRespostas());
        }

        return post;
    }

    public static List<RespostaForum> mapearRespostas(List<RespostaResponseDto> responses) {
        List<RespostaForum> respostas = new ArrayList<>();

        if (responses == null) {
            return respostas;
        }

        for (RespostaResponseDto response : responses) {
            RespostaForum resposta = mapearResposta(response);
            if (resposta != null) {
                respostas.add(resposta);
            }
        }

        return respostas;
    }

    public static RespostaForum mapearResposta(RespostaResponseDto response) {
        if (response == null || isBlank(response.getId())) {
            return null;
        }

        IntercambistaResponseDto autor = response.getIntercambistaResponse();

        String username = autor != null ? textoSeguro(autor.getUsername()) : "";
        String nome = autor != null ? textoSeguro(autor.getNome()) : "";
        String foto = autor != null ? normalizarUrlArquivoApi(autor.getUrlFotoPerfil()) : "";

        if (nome.isEmpty()) {
            nome = !username.isEmpty() ? username : "Intercambista";
        }

        RespostaForum resposta = new RespostaForum(
                response.getId(),
                nome,
                username,
                foto,
                textoSeguro(response.getComentario()),
                parseDataApi(response.getCreatedAt()),
                0,
                true,
                false,
                new ArrayList<>(),
                new ArrayList<>()
        );

        resposta.setLikesServidor(response.getLikes() != null ? response.getLikes() : 0);
        resposta.setDislikesServidor(response.getDislikes() != null ? response.getDislikes() : 0);

        return resposta;
    }

    public static String normalizarUrlArquivoApi(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "";
        }

        String urlSegura = url.trim();

        if (urlSegura.contains("default-profile")) {
            return "";
        }

        if (urlSegura.startsWith("https://")) {
            return urlSegura;
        }

        if (urlSegura.startsWith("http://")) {
            return "";
        }

        String baseUrl = BuildConfig.API_BASE_URL;

        if (baseUrl.endsWith("/") && urlSegura.startsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1) + urlSegura;
        }

        if (!baseUrl.endsWith("/") && !urlSegura.startsWith("/")) {
            return baseUrl + "/" + urlSegura;
        }

        return baseUrl + urlSegura;
    }

    private static long parseDataApi(String data) {
        if (data == null || data.trim().isEmpty()) {
            return System.currentTimeMillis();
        }

        String dataNormalizada = normalizarDataApi(data.trim());
        String[] formatos = {
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd HH:mm:ss"
        };

        for (String formato : formatos) {
            try {
                SimpleDateFormat parser = new SimpleDateFormat(formato, Locale.ROOT);
                parser.setLenient(false);
                Date date = parser.parse(dataNormalizada);
                if (date != null) {
                    return date.getTime();
                }
            } catch (ParseException ignored) {
                // Tenta o proximo formato conhecido da API.
            }
        }

        return System.currentTimeMillis();
    }

    private static String normalizarDataApi(String data) {
        int ponto = data.indexOf('.');
        if (ponto < 0) {
            return data;
        }

        int fimFracao = ponto + 1;
        while (fimFracao < data.length() && Character.isDigit(data.charAt(fimFracao))) {
            fimFracao++;
        }

        String fracao = data.substring(ponto + 1, fimFracao);
        if (fracao.length() > 3) {
            fracao = fracao.substring(0, 3);
        }

        while (fracao.length() < 3) {
            fracao += "0";
        }

        return data.substring(0, ponto + 1) + fracao + data.substring(fimFracao);
    }

    private static String textoSeguro(String texto) {
        return texto != null ? InputSecurityUtils.sanitizeUserText(texto).trim() : "";
    }

    private static boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}
