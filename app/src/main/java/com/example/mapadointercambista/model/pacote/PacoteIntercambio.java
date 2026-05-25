package com.example.mapadointercambista.model.pacote;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PacoteIntercambio implements Serializable {

    private static final int QUANTIDADE_AVALIACOES_PADRAO = 3;
    private static final String EMAIL_AVALIACAO_PADRAO_PREFIXO = "feedback.pacote.";
    private static final String EMAIL_AVALIACAO_LEGADA_PREFIXO = "intercambista";
    private static final String MENSAGEM_AVALIACAO_LEGADA =
            "Ótimo pacote, atendimento claro e boa experiência.";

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
                criarAvaliacoesPadrao(id, titulo, pais, cidade, idioma, tipoPrograma, duracao, agenciaNome, nota, avaliacoes)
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

        if (!deveAtualizarAvaliacoesPadrao()) {
            recalcularResumoAvaliacoes();
            return false;
        }

        float notaBase = nota > 0 ? nota : 4.7f;
        int quantidadeBase = Math.max(avaliacoes, QUANTIDADE_AVALIACOES_PADRAO);
        listaAvaliacoes = criarAvaliacoesPadrao(
                id,
                titulo,
                pais,
                cidade,
                idioma,
                tipoPrograma,
                duracao,
                agenciaNome,
                notaBase,
                quantidadeBase
        );
        recalcularResumoAvaliacoes();
        return true;
    }

    private boolean deveAtualizarAvaliacoesPadrao() {
        if (listaAvaliacoes == null || listaAvaliacoes.isEmpty()) {
            return nota > 0 || avaliacoes > 0;
        }

        for (AvaliacaoPacote avaliacao : listaAvaliacoes) {
            if (!isAvaliacaoGeradaPeloApp(avaliacao)) {
                return false;
            }
        }

        return listaAvaliacoes.size() != QUANTIDADE_AVALIACOES_PADRAO
                || contemAvaliacaoLegada()
                || contemAvaliacaoDeOutroPacote();
    }

    private boolean contemAvaliacaoLegada() {
        for (AvaliacaoPacote avaliacao : listaAvaliacoes) {
            String email = avaliacao != null && avaliacao.getAutorEmail() != null
                    ? avaliacao.getAutorEmail().trim().toLowerCase(java.util.Locale.ROOT)
                    : "";
            String mensagem = avaliacao != null && avaliacao.getMensagem() != null
                    ? avaliacao.getMensagem().trim()
                    : "";

            if (email.startsWith(EMAIL_AVALIACAO_LEGADA_PREFIXO)
                    || MENSAGEM_AVALIACAO_LEGADA.equals(mensagem)) {
                return true;
            }
        }

        return false;
    }

    private boolean contemAvaliacaoDeOutroPacote() {
        String slugPacote = slugSeguro(id);

        for (AvaliacaoPacote avaliacao : listaAvaliacoes) {
            String email = avaliacao != null && avaliacao.getAutorEmail() != null
                    ? avaliacao.getAutorEmail().trim().toLowerCase(java.util.Locale.ROOT)
                    : "";

            if (email.startsWith(EMAIL_AVALIACAO_PADRAO_PREFIXO)
                    && !email.contains("." + slugPacote + "@")) {
                return true;
            }
        }

        return false;
    }

    private boolean isAvaliacaoGeradaPeloApp(AvaliacaoPacote avaliacao) {
        if (avaliacao == null || avaliacao.getAutorEmail() == null) {
            return false;
        }

        String email = avaliacao.getAutorEmail().trim().toLowerCase(java.util.Locale.ROOT);
        return email.startsWith(EMAIL_AVALIACAO_PADRAO_PREFIXO)
                || email.startsWith(EMAIL_AVALIACAO_LEGADA_PREFIXO);
    }

    private static List<AvaliacaoPacote> criarAvaliacoesPadrao(String id,
                                                               String titulo,
                                                               String pais,
                                                               String cidade,
                                                               String idioma,
                                                               String tipoPrograma,
                                                               String duracao,
                                                               String agenciaNome,
                                                               float nota,
                                                               int quantidade) {
        List<AvaliacaoPacote> lista = new ArrayList<>();

        if (quantidade <= 0 || nota <= 0) {
            return lista;
        }

        String[] autores = {
                "Marina Costa",
                "Lucas Almeida",
                "Beatriz Nunes",
                "Rafael Souza",
                "Camila Torres",
                "Joao Ribeiro",
                "Livia Martins",
                "Pedro Araujo"
        };

        String cidadeSegura = textoOuPadrao(cidade, "destino escolhido");
        String paisSeguro = textoOuPadrao(pais, "pais de destino");
        String idiomaSeguro = textoOuPadrao(idioma, "idioma");
        String tipoSeguro = textoOuPadrao(tipoPrograma, "programa");
        String duracaoSegura = textoOuPadrao(duracao, "periodo informado");
        String agenciaSegura = textoOuPadrao(agenciaNome, "agencia");
        String tituloSeguro = textoOuPadrao(titulo, "pacote");
        String slugPacote = slugSeguro(id);

        String[] mensagens = {
                "O pacote \"" + tituloSeguro + "\" foi bem organizado. O suporte da "
                        + agenciaSegura + " antes do embarque deixou tudo mais tranquilo.",
                "Gostei da combinacao de " + idiomaSeguro + " com a rotina em " + cidadeSegura
                        + ". A duracao de " + duracaoSegura + " ajudou a aproveitar melhor a experiencia.",
                "Para quem busca " + tipoSeguro + " em " + paisSeguro
                        + ", o pacote entrega uma experiencia clara, com orientacoes objetivas do inicio ao fim."
        };

        float[] notas = {
                limitarNota(nota),
                limitarNota(nota - 0.2f),
                limitarNota(nota + 0.2f)
        };

        int offsetAutor = hashPositivo(id) % autores.length;
        int quantidadeReal = Math.min(quantidade, QUANTIDADE_AVALIACOES_PADRAO);

        for (int i = 0; i < quantidadeReal; i++) {
            lista.add(new AvaliacaoPacote(
                    autores[(offsetAutor + i) % autores.length],
                    EMAIL_AVALIACAO_PADRAO_PREFIXO + (i + 1) + "." + slugPacote + "@mapa.local",
                    "",
                    mensagens[i],
                    notas[i],
                    System.currentTimeMillis() - ((long) (i + 1) * 9 * 60 * 60 * 1000)
            ));
        }

        return lista;
    }

    private static float limitarNota(float valor) {
        return Math.max(1f, Math.min(5f, valor));
    }

    private static int hashPositivo(String valor) {
        return valor != null ? valor.hashCode() & 0x7fffffff : 0;
    }

    private static String textoOuPadrao(String valor, String padrao) {
        return valor != null && !valor.trim().isEmpty() ? valor.trim() : padrao;
    }

    private static String slugSeguro(String valor) {
        String base = valor != null && !valor.trim().isEmpty() ? valor.trim() : "pacote";
        String slug = base.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        slug = slug.replaceAll("^_+|_+$", "");
        return slug.isEmpty() ? "pacote" : slug;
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
