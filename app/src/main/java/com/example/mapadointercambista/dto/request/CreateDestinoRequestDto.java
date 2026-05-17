package com.example.mapadointercambista.dto.request;

import java.math.BigDecimal;

public class CreateDestinoRequestDto {

    private String usernameAgencia;
    private String idPais;
    private BigDecimal preco;
    private String cidade;
    private String universidade;
    private String descricao;

    public CreateDestinoRequestDto(String usernameAgencia,
                                   String idPais,
                                   BigDecimal preco,
                                   String cidade,
                                   String universidade,
                                   String descricao) {
        this.usernameAgencia = usernameAgencia;
        this.idPais = idPais;
        this.preco = preco;
        this.cidade = cidade;
        this.universidade = universidade;
        this.descricao = descricao;
    }

    public String getUsernameAgencia() {
        return usernameAgencia;
    }

    public String getIdPais() {
        return idPais;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public String getCidade() {
        return cidade;
    }

    public String getUniversidade() {
        return universidade;
    }

    public String getDescricao() {
        return descricao;
    }
}