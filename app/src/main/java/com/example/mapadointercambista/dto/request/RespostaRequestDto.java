package com.example.mapadointercambista.dto.request;

public class RespostaRequestDto {

    private final String username;
    private final String comentario;

    public RespostaRequestDto(String username, String comentario) {
        this.username = username;
        this.comentario = comentario;
    }

    public String getUsername() {
        return username;
    }

    public String getComentario() {
        return comentario;
    }
}