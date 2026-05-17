package com.example.mapadointercambista.dto.response;

import java.math.BigDecimal;

public class DestinoResponseDto {

    private String id;
    private String cidade;
    private String universidade;
    private BigDecimal preco;
    private String urlFoto;
    private int duracao;
    private String tipoPrograma;
    private String tipoDuracao;
    private AgenciaResponseDto agenciaResponse;
    private PaisResponseDto paisResponse;
    private String descricao;
    private String deleteAt;

    public String getId() {
        return id;
    }

    public String getCidade() {
        return cidade;
    }

    public String getUniversidade() {
        return universidade;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public String getUrlFoto() {
        return urlFoto;
    }

    public int getDuracao() {
        return Math.max(duracao, 0);
    }

    public String getTipoPrograma() {
        return tipoPrograma;
    }

    public String getTipoDuracao() {
        return tipoDuracao;
    }

    public AgenciaResponseDto getAgenciaResponse() {
        return agenciaResponse;
    }

    public PaisResponseDto getPaisResponse() {
        return paisResponse;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getDeleteAt() {
        return deleteAt;
    }

    public boolean isAtivo() {
        return deleteAt == null || deleteAt.trim().isEmpty();
    }
}