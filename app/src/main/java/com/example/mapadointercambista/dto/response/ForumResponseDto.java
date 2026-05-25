package com.example.mapadointercambista.dto.response;

public class ForumResponseDto {

    private String id;
    private IntercambistaResponseDto intercambista;
    private String comentario;
    private String titulo;
    private String urlFotoDestino;
    private Integer likes;
    private Integer dislikes;
    private Integer quantidadeRespostas;
    private Integer totalRespostas;
    private Integer respostasCount;
    private Integer qtdRespostas;
    private String createdAt;

    public String getId() {
        return id;
    }

    public IntercambistaResponseDto getIntercambista() {
        return intercambista;
    }

    public String getComentario() {
        return comentario;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getUrlFotoDestino() {
        return urlFotoDestino;
    }

    public Integer getLikes() {
        return likes;
    }

    public Integer getDislikes() {
        return dislikes;
    }

    public Integer getQuantidadeRespostas() {
        if (quantidadeRespostas != null) {
            return quantidadeRespostas;
        }

        if (totalRespostas != null) {
            return totalRespostas;
        }

        if (respostasCount != null) {
            return respostasCount;
        }

        return qtdRespostas;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
