package com.example.mapadointercambista.util;

import com.example.mapadointercambista.BuildConfig;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.dto.response.IntercambistaResponseDto;
import com.example.mapadointercambista.dto.response.RespostaResponseDto;
import com.example.mapadointercambista.model.forum.PostForum;
import com.example.mapadointercambista.model.forum.RespostaForum;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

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

        if (urlSegura.startsWith("http://") || urlSegura.startsWith("https://")) {
            return urlSegura;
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

        try {
            return LocalDateTime.parse(data)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }

    private static String textoSeguro(String texto) {
        return texto != null ? InputSecurityUtils.sanitizeUserText(texto).trim() : "";
    }

    private static boolean isBlank(String valor) {
        return valor == null || valor.trim().isEmpty();
    }
}