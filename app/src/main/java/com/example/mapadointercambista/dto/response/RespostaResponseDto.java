package com.example.mapadointercambista.dto.response;

public class RespostaResponseDto {

    private String id;
    private ForumResponseDto forum;
    private IntercambistaResponseDto intercambistaResponse;
    private String comentario;
    private Integer likes;
    private Integer dislikes;
    private String createdAt;

    public String getId() {
        return id;
    }

    public ForumResponseDto getForum() {
        return forum;
    }

    public IntercambistaResponseDto getIntercambistaResponse() {
        return intercambistaResponse;
    }

    public String getComentario() {
        return comentario;
    }

    public Integer getLikes() {
        return likes;
    }

    public Integer getDislikes() {
        return dislikes;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}