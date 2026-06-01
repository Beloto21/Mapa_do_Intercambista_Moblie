package com.example.mapadointercambista.model.pacote;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PacoteIntercambio implements Serializable {

    private static final String EMAIL_AVALIACAO_PADRAO_PREFIXO = "feedback.pacote.";
    private static final String EMAIL_AVALIACAO_LEGADA_PREFIXO = "intercambista";
    private String id;
    private String titulo;
    private String pais;
    private String cidade;
    private String destinoId;
    private String idioma;
    private String tipoPrograma;
    private String duracao;
    private String agenciaNome;
    private String agenciaFotoUri;
    private String imagemNome;
    private String imagemUri;
    private String precoFormatado;
    private String descricao;
    private float nota;
    private int avaliacoes;
    private boolean ativo;
    private String agenciaUsername;
    private String agenciaEmail;
    private int visualizacoes;
    private List<AvaliacaoPacote> listaAvaliacoes;

    public PacoteIntercambio(String id,
                             String titulo,
                             String pais,
                             String cidade,
                             String destinoId,
                             String idioma,
                             String tipoPrograma,
                             String duracao,
                             String agenciaNome,
                             String agenciaUsername,
                             String agenciaEmail,
                             String imagemNome,
                             String precoFormatado,
                             String descricao,
                             float nota,
                             int avaliacoes,
                             boolean ativo) {
        this(
                id,
                titulo,
                pais,
                cidade,
                destinoId,
                idioma,
                tipoPrograma,
                duracao,
                agenciaNome,
                agenciaUsername,
                agenciaEmail,
                imagemNome,
                precoFormatado,
                descricao,
                ativo,
                new ArrayList<>()
        );
    }

    public PacoteIntercambio(String id,
                             String titulo,
                             String pais,
                             String cidade,
                             String destinoId,
                             String idioma,
                             String tipoPrograma,
                             String duracao,
                             String agenciaNome,
                             String agenciaUsername,
                             String agenciaEmail,
                             String imagemNome,
                             String precoFormatado,
                             String descricao,
                             boolean ativo,
                             List<AvaliacaoPacote> listaAvaliacoes) {
        this.id = id;
        this.titulo = titulo;
        this.pais = pais;
        this.cidade = cidade;
        this.destinoId = destinoId;
        this.idioma = idioma;
        this.tipoPrograma = tipoPrograma;
        this.duracao = duracao;
        this.agenciaNome = agenciaNome;
        this.agenciaUsername = agenciaUsername;
        this.agenciaEmail = agenciaEmail;
        this.imagemNome = imagemNome;
        this.imagemUri = "";
        this.precoFormatado = precoFormatado;
        this.descricao = descricao;
        this.ativo = ativo;
        this.visualizacoes = 0;
        this.listaAvaliacoes = listaAvaliacoes != null ? listaAvaliacoes : new ArrayList<>();
        recalcularResumoAvaliacoes();
    }

    public boolean atualizarAvaliacoesPadraoSeNecessario() {
        if (listaAvaliacoes == null) {
            listaAvaliacoes = new ArrayList<>();
        }

        boolean removeuMock = listaAvaliacoes.removeIf(this::isAvaliacaoGeradaPeloApp);
        recalcularResumoAvaliacoes();
        return removeuMock;
    }

    private boolean isAvaliacaoGeradaPeloApp(AvaliacaoPacote avaliacao) {
        if (avaliacao == null || avaliacao.getAutorEmail() == null) {
            return false;
        }

        String email = avaliacao.getAutorEmail().trim().toLowerCase(java.util.Locale.ROOT);
        return email.startsWith(EMAIL_AVALIACAO_PADRAO_PREFIXO)
                || email.startsWith(EMAIL_AVALIACAO_LEGADA_PREFIXO);
    }

    public void recalcularResumoAvaliacoes() {
        if (listaAvaliacoes == null || listaAvaliacoes.isEmpty()) {
            nota = 0f;
            avaliacoes = 0;
            return;
        }

        float soma = 0f;

        for (AvaliacaoPacote avaliacao : listaAvaliacoes) {
            soma += avaliacao.getNotaEstrelas();
        }

        avaliacoes = listaAvaliacoes.size();
        nota = soma / avaliacoes;
    }

    public void adicionarAvaliacao(AvaliacaoPacote avaliacao) {
        if (listaAvaliacoes == null) {
            listaAvaliacoes = new ArrayList<>();
        }

        if (avaliacao != null) {
            listaAvaliacoes.add(0, avaliacao);
            recalcularResumoAvaliacoes();
        }
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getPais() {
        return pais;
    }

    public String getCidade() {
        return cidade;
    }

    public String getDestinoId() {
        return destinoId;
    }

    public String getIdioma() {
        return idioma;
    }
    public String getAgenciaFotoUri() {
        return agenciaFotoUri != null ? agenciaFotoUri : "";
    }

    public void setAgenciaFotoUri(String agenciaFotoUri) {
        this.agenciaFotoUri = agenciaFotoUri;
    }
    public String getTipoPrograma() {
        return tipoPrograma;
    }
    public int getVisualizacoes() {
        return visualizacoes;
    }

    public void setVisualizacoes(int visualizacoes) {
        this.visualizacoes = Math.max(visualizacoes, 0);
    }

    public void incrementarVisualizacao() {
        this.visualizacoes = Math.max(this.visualizacoes, 0) + 1;
    }
    public String getDuracao() {
        return duracao;
    }

    public String getAgenciaUsername() {
        return agenciaUsername;
    }

    public String getAgenciaEmail() {
        return agenciaEmail;
    }

    public String getAgenciaNome() {
        return agenciaNome;
    }

    public String getImagemNome() {
        return imagemNome;
    }

    public String getImagemUri() {
        return imagemUri != null ? imagemUri : "";
    }

    public String getPrecoFormatado() {
        return precoFormatado;
    }

    public String getDescricao() {
        return descricao;
    }

    public float getNota() {
        return nota;
    }

    public int getAvaliacoes() {
        return avaliacoes;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public List<AvaliacaoPacote> getListaAvaliacoes() {
        return listaAvaliacoes;
    }

    public void setListaAvaliacoes(List<AvaliacaoPacote> listaAvaliacoes) {
        this.listaAvaliacoes = listaAvaliacoes != null ? listaAvaliacoes : new ArrayList<>();
        recalcularResumoAvaliacoes();
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public void setDestinoId(String destinoId) {
        this.destinoId = destinoId;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }

    public void setTipoPrograma(String tipoPrograma) {
        this.tipoPrograma = tipoPrograma;
    }

    public void setDuracao(String duracao) {
        this.duracao = duracao;
    }

    public void setImagemNome(String imagemNome) {
        this.imagemNome = imagemNome;
    }

    public void setImagemUri(String imagemUri) {
        this.imagemUri = imagemUri;
    }

    public void setPrecoFormatado(String precoFormatado) {
        this.precoFormatado = precoFormatado;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setAgenciaUsername(String agenciaUsername) {
        this.agenciaUsername = agenciaUsername;
    }

    public void setAgenciaEmail(String agenciaEmail) {
        this.agenciaEmail = agenciaEmail;
    }

    public void setAgenciaNome(String agenciaNome) {
        this.agenciaNome = agenciaNome;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
