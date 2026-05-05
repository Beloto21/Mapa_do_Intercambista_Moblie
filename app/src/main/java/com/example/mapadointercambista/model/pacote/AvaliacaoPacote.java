package com.example.mapadointercambista.model.pacote;

import java.io.Serializable;

public class AvaliacaoPacote implements Serializable {

    private String autorNome;
    private String autorEmail;
    private String autorFotoUri;
    private String mensagem;
    private float notaEstrelas;
    private long criadoEm;

    public AvaliacaoPacote(String autorNome,
                           String autorEmail,
                           String autorFotoUri,
                           String mensagem,
                           float notaEstrelas,
                           long criadoEm) {
        this.autorNome = autorNome;
        this.autorEmail = autorEmail;
        this.autorFotoUri = autorFotoUri;
        this.mensagem = mensagem;
        this.notaEstrelas = notaEstrelas;
        this.criadoEm = criadoEm;
    }

    public String getAutorNome() {
        return autorNome;
    }

    public String getAutorEmail() {
        return autorEmail;
    }

    public String getAutorFotoUri() {
        return autorFotoUri;
    }

    public String getMensagem() {
        return mensagem;
    }

    public float getNotaEstrelas() {
        return notaEstrelas;
    }

    public long getCriadoEm() {
        return criadoEm;
    }
}