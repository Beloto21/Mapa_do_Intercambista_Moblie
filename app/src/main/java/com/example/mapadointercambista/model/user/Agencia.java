package com.example.mapadointercambista.model.user;

import java.io.Serializable;

public class Agencia implements Serializable {

    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String username;
    private String email;
    private String senhaHash;

    public Agencia(String razaoSocial,
                   String nomeFantasia,
                   String cnpj,
                   String username,
                   String email,
                   String senhaHash) {
        this.razaoSocial = razaoSocial;
        this.nomeFantasia = nomeFantasia;
        this.cnpj = cnpj;
        this.username = username;
        this.email = email;
        this.senhaHash = senhaHash;
    }

    public String getRazaoSocial() {
        return razaoSocial != null ? razaoSocial : "";
    }

    public String getNomeFantasia() {
        return nomeFantasia != null ? nomeFantasia : "";
    }

    public String getCnpj() {
        return cnpj != null ? cnpj : "";
    }

    public String getUsername() {
        return username != null ? username : "";
    }

    public String getEmail() {
        return email != null ? email : "";
    }

    public String getSenhaHash() {
        return senhaHash != null ? senhaHash : "";
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}