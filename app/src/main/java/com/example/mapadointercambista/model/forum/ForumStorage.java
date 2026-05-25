package com.example.mapadointercambista.model.forum;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.mapadointercambista.util.ForumLimits;
import com.example.mapadointercambista.util.InputSecurityUtils;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ForumStorage {

    private static final String PREF_NAME = "forum_storage";
    private static final String KEY_POSTS = "posts";

    private static List<PostForum> cachePosts;

    private final SharedPreferences prefs;
    private final Gson gson;

    public ForumStorage(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public synchronized void salvarPosts(List<PostForum> posts) {
        List<PostForum> normalizados = normalizarPosts(posts);
        cachePosts = new ArrayList<>(normalizados);
        prefs.edit().putString(KEY_POSTS, gson.toJson(cachePosts)).apply();
    }

    private List<PostForum> criarPostsExemplo() {
        List<PostForum> posts = new ArrayList<>();

        long agora = System.currentTimeMillis();

        PostForum post1 = new PostForum(
                "Marina Alves",
                "marina.alves@email.com",
                "",
                "Vale a pena fazer intercâmbio no Canadá?",
                "Estou pesquisando opções para estudar e trabalhar no Canadá. Queria saber como foi a experiência de vocês com custo de vida, adaptação e qualidade das escolas.",
                agora - (2 * 60 * 60 * 1000L)
        );

        List<RespostaForum> respostas1 = new ArrayList<>();
        respostas1.add(new RespostaForum("Lucas Ferreira", "lucas.ferreira@email.com", "",
                "Vale bastante a pena. Toronto é mais cara, mas tem muita oportunidade e estrutura muito boa.",
                agora - (90 * 60 * 1000L), 0, true, false));
        respostas1.add(new RespostaForum("Ana Souza", "ana.souza@email.com", "",
                "Eu fui para Vancouver e gostei muito da segurança e da organização da cidade.",
                agora - (70 * 60 * 1000L), 0, true, false));
        respostas1.add(new RespostaForum("Pedro Lima", "pedro.lima@email.com", "",
                "Só recomendo planejar bem o orçamento porque moradia pesa bastante no início.",
                agora - (50 * 60 * 1000L), 0, true, false));
        post1.setRespostas(respostas1);

        PostForum post2 = new PostForum(
                "Fernanda Costa",
                "fernanda.costa@email.com",
                "",
                "Intercâmbio na Austrália compensa para inglês?",
                "Queria melhorar meu inglês e também ter uma experiência internacional. A Austrália parece interessante, mas ainda estou em dúvida.",
                agora - (5 * 60 * 60 * 1000L)
        );

        List<RespostaForum> respostas2 = new ArrayList<>();
        respostas2.add(new RespostaForum("Rafael Gomes", "rafael.gomes@email.com", "",
                "Compensa sim. Sydney é incrível e o contato diário com o idioma ajuda demais.",
                agora - (4 * 60 * 60 * 1000L), 0, true, false));
        respostas2.add(new RespostaForum("Juliana Martins", "juliana.martins@email.com", "",
                "Eu gostei muito, principalmente pela possibilidade de conciliar estudo e rotina mais leve.",
                agora - (3 * 60 * 60 * 1000L), 0, true, false));
        respostas2.add(new RespostaForum("Caio Henrique", "caio.henrique@email.com", "",
                "O único ponto é que o custo de vida pode ser alto dependendo da cidade.",
                agora - (2 * 60 * 60 * 1000L), 0, true, false));
        post2.setRespostas(respostas2);

        PostForum post3 = new PostForum(
                "Beatriz Rocha",
                "beatriz.rocha@email.com",
                "",
                "Qual país vocês indicam para o primeiro intercâmbio?",
                "Estou querendo fazer meu primeiro intercâmbio e queria uma opção com boa adaptação, segurança e custo razoável.",
                agora - (8 * 60 * 60 * 1000L)
        );

        List<RespostaForum> respostas3 = new ArrayList<>();
        respostas3.add(new RespostaForum("Gustavo Nunes", "gustavo.nunes@email.com", "",
                "Irlanda costuma ser uma porta de entrada muito boa para quem vai pela primeira vez.",
                agora - (7 * 60 * 60 * 1000L), 0, true, false));
        respostas3.add(new RespostaForum("Larissa Melo", "larissa.melo@email.com", "",
                "Canadá também é excelente, principalmente para quem busca organização e qualidade de vida.",
                agora - (6 * 60 * 60 * 1000L), 0, true, false));
        respostas3.add(new RespostaForum("Thiago Barros", "thiago.barros@email.com", "",
                "Eu olharia muito para o objetivo: idioma, trabalho, faculdade ou experiência cultural.",
                agora - (5 * 60 * 60 * 1000L), 0, true, false));
        post3.setRespostas(respostas3);

        posts.add(sanitizarPost(post1));
        posts.add(sanitizarPost(post2));
        posts.add(sanitizarPost(post3));

        return posts;
    }

    public synchronized List<PostForum> carregarPosts() {
        if (cachePosts != null) {
            return new ArrayList<>(cachePosts);
        }

        String json = prefs.getString(KEY_POSTS, null);
        if (json == null || json.trim().isEmpty()) {
            cachePosts = criarPostsExemplo();
            salvarPosts(cachePosts);
            return new ArrayList<>(cachePosts);
        }

        try {
            Type type = new TypeToken<List<PostForum>>() {}.getType();
            List<PostForum> posts = gson.fromJson(json, type);
            cachePosts = normalizarPosts(posts);
            return new ArrayList<>(cachePosts);
        } catch (JsonSyntaxException | IllegalStateException e) {
            cachePosts = new ArrayList<>();
            prefs.edit().remove(KEY_POSTS).apply();
            return new ArrayList<>();
        }
    }

    public synchronized void limparPosts() {
        cachePosts = new ArrayList<>();
        prefs.edit().remove(KEY_POSTS).apply();
    }

    public synchronized boolean adicionarPost(PostForum novoPost) {
        if (!isPostValido(novoPost)) {
            return false;
        }

        List<PostForum> posts = carregarPosts();
        posts.add(0, sanitizarPost(novoPost));
        salvarPosts(posts);
        return true;
    }

    public synchronized boolean editarPost(String postId, String novoTitulo, String novaMensagem, String novaImagemUri) {
        if (InputSecurityUtils.isNullOrBlank(postId)) {
            return false;
        }

        String titulo = InputSecurityUtils.sanitizeUserText(novoTitulo);
        String mensagem = InputSecurityUtils.sanitizeUserText(novaMensagem);
        String imagemUri = novaImagemUri != null ? novaImagemUri.trim() : "";

        if (InputSecurityUtils.isNullOrBlank(titulo)
                || InputSecurityUtils.isNullOrBlank(mensagem)
                || titulo.length() < ForumLimits.MIN_TITULO_POST
                || mensagem.length() < ForumLimits.MIN_TEXTO_POST
                || InputSecurityUtils.exceedsMaxLength(titulo, ForumLimits.MAX_TITULO_POST)
                || InputSecurityUtils.exceedsMaxLength(mensagem, ForumLimits.MAX_TEXTO_POST)
                || InputSecurityUtils.containsSuspiciousPattern(titulo)
                || InputSecurityUtils.containsSuspiciousPattern(mensagem)) {
            return false;
        }

        if (imagemUri.length() > ForumLimits.MAX_FOTO_URI) {
            imagemUri = imagemUri.substring(0, ForumLimits.MAX_FOTO_URI);
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                post.setTitulo(titulo);
                post.setMensagem(mensagem);
                post.setImagemUri(imagemUri);
                salvarPosts(posts);
                return true;
            }
        }

        return false;
    }

    public synchronized boolean excluirPost(String postId) {
        if (InputSecurityUtils.isNullOrBlank(postId)) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (int i = 0; i < posts.size(); i++) {
            if (postId.equals(posts.get(i).getId())) {
                posts.remove(i);
                salvarPosts(posts);
                return true;
            }
        }

        return false;
    }

    public synchronized boolean adicionarResposta(String postId, RespostaForum novaResposta) {
        if (InputSecurityUtils.isNullOrBlank(postId) || !isRespostaValida(novaResposta)) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<RespostaForum> respostas = post.getRespostas();
                if (respostas == null) {
                    respostas = new ArrayList<>();
                }

                if (respostas.size() >= ForumLimits.MAX_RESPOSTAS_POR_POST) {
                    return false;
                }

                respostas.add(sanitizarResposta(novaResposta));
                post.setRespostas(respostas);
                atualizarTotalRespostas(post);
                salvarPosts(posts);
                return true;
            }
        }

        return false;
    }

    public synchronized boolean adicionarRespostaFilha(String postId, String respostaPaiId, RespostaForum novaResposta) {
        if (InputSecurityUtils.isNullOrBlank(postId)
                || InputSecurityUtils.isNullOrBlank(respostaPaiId)
                || !isRespostaValida(novaResposta)) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<RespostaForum> respostas = post.getRespostas();

                if (respostas == null || respostas.isEmpty()) {
                    return false;
                }

                if (respostas.size() >= ForumLimits.MAX_RESPOSTAS_POR_POST) {
                    return false;
                }

                for (int i = 0; i < respostas.size(); i++) {
                    RespostaForum respostaAtual = respostas.get(i);

                    if (respostaPaiId.equals(respostaAtual.getId())) {
                        int novoNivel = respostaAtual.getNivel() + 1;
                        if (novoNivel > ForumLimits.MAX_NIVEL_RESPOSTA) {
                            return false;
                        }

                        RespostaForum base = sanitizarResposta(novaResposta);

                        RespostaForum respostaFilha = new RespostaForum(
                                base.getId(),
                                base.getAutorNome(),
                                base.getAutorEmail(),
                                base.getAutorUsername(),
                                base.getAutorFotoUri(),
                                base.isAutorAgencia(),
                                base.getMensagem(),
                                base.getCriadoEm(),
                                novoNivel,
                                true,
                                false,
                                base.getUsuariosLike(),
                                base.getUsuariosDislike()
                        );
                        respostaFilha.setLikesServidor(base.getLikes());
                        respostaFilha.setDislikesServidor(base.getDislikes());

                        respostaAtual.setTemRespostas(true);

                        int posicaoInsercao = i + 1;
                        while (posicaoInsercao < respostas.size()
                                && respostas.get(posicaoInsercao).getNivel() > respostaAtual.getNivel()) {
                            posicaoInsercao++;
                        }

                        respostas.add(posicaoInsercao, respostaFilha);
                        post.setRespostas(respostas);
                        atualizarTotalRespostas(post);
                        salvarPosts(posts);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public synchronized boolean editarResposta(String postId, String respostaId, String novaMensagem) {
        if (InputSecurityUtils.isNullOrBlank(postId) || InputSecurityUtils.isNullOrBlank(respostaId)) {
            return false;
        }

        String mensagem = InputSecurityUtils.sanitizeUserText(novaMensagem);

        if (InputSecurityUtils.isNullOrBlank(mensagem)
                || mensagem.length() < ForumLimits.MIN_RESPOSTA
                || InputSecurityUtils.exceedsMaxLength(mensagem, ForumLimits.MAX_RESPOSTA)
                || InputSecurityUtils.containsSuspiciousPattern(mensagem)) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<RespostaForum> respostas = post.getRespostas();

                if (respostas == null) {
                    return false;
                }

                for (RespostaForum resposta : respostas) {
                    if (respostaId.equals(resposta.getId())) {
                        resposta.setMensagem(mensagem);
                        salvarPosts(posts);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public synchronized boolean excluirResposta(String postId, String respostaId) {
        if (InputSecurityUtils.isNullOrBlank(postId) || InputSecurityUtils.isNullOrBlank(respostaId)) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<RespostaForum> respostas = post.getRespostas();

                if (respostas == null) {
                    return false;
                }

                for (int i = 0; i < respostas.size(); i++) {
                    RespostaForum resposta = respostas.get(i);

                    if (respostaId.equals(resposta.getId())) {
                        int nivelPai = resposta.getNivel();

                        respostas.remove(i);

                        while (i < respostas.size() && respostas.get(i).getNivel() > nivelPai) {
                            respostas.remove(i);
                        }

                        reajustarTemRespostas(respostas);
                        post.setRespostas(respostas);
                        atualizarTotalRespostas(post);
                        salvarPosts(posts);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public synchronized boolean toggleLikePost(String postId, String emailUsuario) {
        if (InputSecurityUtils.isNullOrBlank(postId) || InputSecurityUtils.isNullOrBlank(emailUsuario)) {
            return false;
        }

        String emailNormalizado = normalizarEmail(emailUsuario);
        if (emailNormalizado.isEmpty()) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<String> likes = garantirLista(post.getUsuariosLike());
                List<String> dislikes = garantirLista(post.getUsuariosDislike());
                int totalLikes = post.getLikes();
                int totalDislikes = post.getDislikes();
                boolean jaCurtiu = likes.contains(emailNormalizado);
                boolean jaDescurtiu = dislikes.contains(emailNormalizado);

                if (jaCurtiu) {
                    likes.remove(emailNormalizado);
                    totalLikes--;
                } else {
                    likes.add(emailNormalizado);
                    totalLikes++;

                    if (jaDescurtiu) {
                        dislikes.remove(emailNormalizado);
                        totalDislikes--;
                    }
                }

                post.setUsuariosLike(likes);
                post.setUsuariosDislike(dislikes);
                post.setLikesServidor(totalLikes);
                post.setDislikesServidor(totalDislikes);
                salvarPosts(posts);
                return true;
            }
        }

        return false;
    }

    public synchronized boolean toggleDislikePost(String postId, String emailUsuario) {
        if (InputSecurityUtils.isNullOrBlank(postId) || InputSecurityUtils.isNullOrBlank(emailUsuario)) {
            return false;
        }

        String emailNormalizado = normalizarEmail(emailUsuario);
        if (emailNormalizado.isEmpty()) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<String> likes = garantirLista(post.getUsuariosLike());
                List<String> dislikes = garantirLista(post.getUsuariosDislike());
                int totalLikes = post.getLikes();
                int totalDislikes = post.getDislikes();
                boolean jaCurtiu = likes.contains(emailNormalizado);
                boolean jaDescurtiu = dislikes.contains(emailNormalizado);

                if (jaDescurtiu) {
                    dislikes.remove(emailNormalizado);
                    totalDislikes--;
                } else {
                    dislikes.add(emailNormalizado);
                    totalDislikes++;

                    if (jaCurtiu) {
                        likes.remove(emailNormalizado);
                        totalLikes--;
                    }
                }

                post.setUsuariosLike(likes);
                post.setUsuariosDislike(dislikes);
                post.setLikesServidor(totalLikes);
                post.setDislikesServidor(totalDislikes);
                salvarPosts(posts);
                return true;
            }
        }

        return false;
    }

    public synchronized boolean toggleLikeResposta(String postId, String respostaId, String emailUsuario) {
        if (InputSecurityUtils.isNullOrBlank(postId)
                || InputSecurityUtils.isNullOrBlank(respostaId)
                || InputSecurityUtils.isNullOrBlank(emailUsuario)) {
            return false;
        }

        String emailNormalizado = normalizarEmail(emailUsuario);
        if (emailNormalizado.isEmpty()) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<RespostaForum> respostas = post.getRespostas();

                if (respostas == null) {
                    return false;
                }

                for (RespostaForum resposta : respostas) {
                    if (respostaId.equals(resposta.getId())) {
                        List<String> likes = garantirLista(resposta.getUsuariosLike());
                        List<String> dislikes = garantirLista(resposta.getUsuariosDislike());
                        int totalLikes = resposta.getLikes();
                        int totalDislikes = resposta.getDislikes();
                        boolean jaCurtiu = likes.contains(emailNormalizado);
                        boolean jaDescurtiu = dislikes.contains(emailNormalizado);

                        if (jaCurtiu) {
                            likes.remove(emailNormalizado);
                            totalLikes--;
                        } else {
                            likes.add(emailNormalizado);
                            totalLikes++;

                            if (jaDescurtiu) {
                                dislikes.remove(emailNormalizado);
                                totalDislikes--;
                            }
                        }

                        resposta.setUsuariosLike(likes);
                        resposta.setUsuariosDislike(dislikes);
                        resposta.setLikesServidor(totalLikes);
                        resposta.setDislikesServidor(totalDislikes);
                        salvarPosts(posts);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public synchronized boolean toggleDislikeResposta(String postId, String respostaId, String emailUsuario) {
        if (InputSecurityUtils.isNullOrBlank(postId)
                || InputSecurityUtils.isNullOrBlank(respostaId)
                || InputSecurityUtils.isNullOrBlank(emailUsuario)) {
            return false;
        }

        String emailNormalizado = normalizarEmail(emailUsuario);
        if (emailNormalizado.isEmpty()) {
            return false;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                List<RespostaForum> respostas = post.getRespostas();

                if (respostas == null) {
                    return false;
                }

                for (RespostaForum resposta : respostas) {
                    if (respostaId.equals(resposta.getId())) {
                        List<String> likes = garantirLista(resposta.getUsuariosLike());
                        List<String> dislikes = garantirLista(resposta.getUsuariosDislike());
                        int totalLikes = resposta.getLikes();
                        int totalDislikes = resposta.getDislikes();
                        boolean jaCurtiu = likes.contains(emailNormalizado);
                        boolean jaDescurtiu = dislikes.contains(emailNormalizado);

                        if (jaDescurtiu) {
                            dislikes.remove(emailNormalizado);
                            totalDislikes--;
                        } else {
                            dislikes.add(emailNormalizado);
                            totalDislikes++;

                            if (jaCurtiu) {
                                likes.remove(emailNormalizado);
                                totalLikes--;
                            }
                        }

                        resposta.setUsuariosLike(likes);
                        resposta.setUsuariosDislike(dislikes);
                        resposta.setLikesServidor(totalLikes);
                        resposta.setDislikesServidor(totalDislikes);
                        salvarPosts(posts);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public synchronized PostForum buscarPostPorId(String postId) {
        if (InputSecurityUtils.isNullOrBlank(postId)) {
            return null;
        }

        List<PostForum> posts = carregarPosts();

        for (PostForum post : posts) {
            if (postId.equals(post.getId())) {
                return post;
            }
        }

        return null;
    }

    public synchronized boolean atualizarAutorNosPosts(String email,
                                                       String username,
                                                       String nomeAtual,
                                                       String fotoAtual) {
        return atualizarAutorNosPosts(email, username, nomeAtual, fotoAtual, false);
    }

    public synchronized boolean atualizarAutorNosPosts(String email,
                                                       String username,
                                                       String nomeAtual,
                                                       String fotoAtual,
                                                       boolean autorAgencia) {
        String emailNormalizado = normalizarIdentificador(email);
        String usernameNormalizado = normalizarUsername(username);

        if (emailNormalizado.isEmpty() && usernameNormalizado.isEmpty()) {
            return false;
        }

        String nomeSeguro = limitar(
                InputSecurityUtils.sanitizeUserText(nomeAtual),
                ForumLimits.MAX_NOME_AUTOR
        );
        String usernameSeguro = limitar(normalizarUsername(username), 40);
        String fotoSegura = limitar(fotoAtual, ForumLimits.MAX_FOTO_URI);

        if (nomeSeguro.isEmpty() && usernameSeguro.isEmpty() && fotoSegura.isEmpty()) {
            return false;
        }

        List<PostForum> posts = carregarPosts();
        boolean alterou = false;

        for (PostForum post : posts) {
            if (post == null) {
                continue;
            }

            if (autorCorresponde(post.getAutorEmail(), post.getAutorUsername(), emailNormalizado, usernameNormalizado)) {
                alterou |= atualizarAutorPost(post, nomeSeguro, usernameSeguro, fotoSegura, autorAgencia);
            }

            List<RespostaForum> respostas = post.getRespostas();
            if (respostas == null) {
                continue;
            }

            for (RespostaForum resposta : respostas) {
                if (resposta != null
                        && autorCorresponde(resposta.getAutorEmail(), resposta.getAutorUsername(), emailNormalizado, usernameNormalizado)) {
                    alterou |= atualizarAutorResposta(resposta, nomeSeguro, usernameSeguro, fotoSegura, autorAgencia);
                }
            }
        }

        if (alterou) {
            salvarPosts(posts);
        }

        return alterou;
    }

    private void reajustarTemRespostas(List<RespostaForum> respostas) {
        for (int i = 0; i < respostas.size(); i++) {
            RespostaForum atual = respostas.get(i);
            if (atual == null) {
                continue;
            }

            boolean temFilha = false;

            for (int j = i + 1; j < respostas.size(); j++) {
                RespostaForum possivelFilha = respostas.get(j);
                if (possivelFilha == null) {
                    continue;
                }

                if (possivelFilha.getNivel() <= atual.getNivel()) {
                    break;
                }

                if (possivelFilha.getNivel() == atual.getNivel() + 1) {
                    temFilha = true;
                    break;
                }
            }

            atual.setTemRespostas(temFilha);
        }
    }

    private List<PostForum> normalizarPosts(List<PostForum> posts) {
        List<PostForum> listaNormalizada = new ArrayList<>();

        if (posts == null) {
            return listaNormalizada;
        }

        for (PostForum post : posts) {
            if (post == null) {
                continue;
            }

            post.setAutorNome(limitar(
                    InputSecurityUtils.sanitizeUserText(post.getAutorNome()),
                    ForumLimits.MAX_NOME_AUTOR
            ));

            post.setAutorEmail(limitar(
                    normalizarEmail(post.getAutorEmail()),
                    ForumLimits.MAX_EMAIL
            ));

            post.setAutorUsername(limitar(normalizarUsername(post.getAutorUsername()), 40));
            post.setAutorFotoUri(limitar(post.getAutorFotoUri(), ForumLimits.MAX_FOTO_URI));
            post.setImagemUri(limitar(post.getImagemUri(), ForumLimits.MAX_FOTO_URI));
            post.setTitulo(InputSecurityUtils.sanitizeUserText(post.getTitulo()));
            post.setMensagem(InputSecurityUtils.sanitizeUserText(post.getMensagem()));

            if (post.getRespostas() == null) {
                post.setRespostas(new ArrayList<>());
            }

            for (RespostaForum resposta : post.getRespostas()) {
                if (resposta != null) {
                    resposta.setAutorNome(limitar(
                            InputSecurityUtils.sanitizeUserText(resposta.getAutorNome()),
                            ForumLimits.MAX_NOME_AUTOR
                    ));

                    resposta.setAutorEmail(limitar(
                            normalizarEmail(resposta.getAutorEmail()),
                            ForumLimits.MAX_EMAIL
                    ));

                    resposta.setAutorUsername(limitar(normalizarUsername(resposta.getAutorUsername()), 40));

                    resposta.setAutorFotoUri(limitar(
                            resposta.getAutorFotoUri(),
                            ForumLimits.MAX_FOTO_URI
                    ));

                    resposta.setMensagem(InputSecurityUtils.sanitizeUserText(resposta.getMensagem()));
                    resposta.setNivel(Math.max(0, Math.min(resposta.getNivel(), ForumLimits.MAX_NIVEL_RESPOSTA)));
                }
            }

            reajustarTemRespostas(post.getRespostas());
            listaNormalizada.add(post);
        }

        return listaNormalizada;
    }

    private boolean isPostValido(PostForum post) {
        if (post == null) {
            return false;
        }

        String titulo = InputSecurityUtils.sanitizeUserText(post.getTitulo());
        String mensagem = InputSecurityUtils.sanitizeUserText(post.getMensagem());

        return !InputSecurityUtils.isNullOrBlank(titulo)
                && !InputSecurityUtils.isNullOrBlank(mensagem)
                && titulo.length() >= ForumLimits.MIN_TITULO_POST
                && mensagem.length() >= ForumLimits.MIN_TEXTO_POST
                && !InputSecurityUtils.exceedsMaxLength(titulo, ForumLimits.MAX_TITULO_POST)
                && !InputSecurityUtils.exceedsMaxLength(mensagem, ForumLimits.MAX_TEXTO_POST)
                && !InputSecurityUtils.containsSuspiciousPattern(titulo)
                && !InputSecurityUtils.containsSuspiciousPattern(mensagem);
    }

    private boolean isRespostaValida(RespostaForum resposta) {
        if (resposta == null) {
            return false;
        }

        String mensagem = InputSecurityUtils.sanitizeUserText(resposta.getMensagem());

        return !InputSecurityUtils.isNullOrBlank(mensagem)
                && mensagem.length() >= ForumLimits.MIN_RESPOSTA
                && !InputSecurityUtils.exceedsMaxLength(mensagem, ForumLimits.MAX_RESPOSTA)
                && !InputSecurityUtils.containsSuspiciousPattern(mensagem);
    }

    private PostForum sanitizarPost(PostForum post) {
        PostForum postSeguro = new PostForum(
                garantirId(post.getId()),
                limitar(post.getAutorNome(), ForumLimits.MAX_NOME_AUTOR),
                limitar(normalizarEmail(post.getAutorEmail()), ForumLimits.MAX_EMAIL),
                limitar(normalizarUsername(post.getAutorUsername()), 40),
                limitar(post.getAutorFotoUri(), ForumLimits.MAX_FOTO_URI),
                post.isAutorAgencia(),
                limitar(InputSecurityUtils.sanitizeUserText(post.getTitulo()), ForumLimits.MAX_TITULO_POST),
                limitar(InputSecurityUtils.sanitizeUserText(post.getMensagem()), ForumLimits.MAX_TEXTO_POST),
                limitar(post.getImagemUri(), ForumLimits.MAX_FOTO_URI),
                post.getCriadoEm(),
                garantirLista(post.getUsuariosLike()),
                garantirLista(post.getUsuariosDislike()),
                post.getRespostas() != null ? post.getRespostas() : new ArrayList<>()
        );

        postSeguro.setLikesServidor(post.getLikes());
        postSeguro.setDislikesServidor(post.getDislikes());
        postSeguro.setQuantidadeRespostasServidor(post.getQuantidadeRespostas());

        return postSeguro;
    }

    private String garantirId(String id) {
        if (InputSecurityUtils.isNullOrBlank(id)) {
            return java.util.UUID.randomUUID().toString();
        }
        return id.trim();
    }
    private RespostaForum sanitizarResposta(RespostaForum resposta) {
        int nivelSeguro = Math.max(0, Math.min(resposta.getNivel(), ForumLimits.MAX_NIVEL_RESPOSTA));

        RespostaForum respostaSegura = new RespostaForum(
                garantirId(resposta.getId()),
                limitar(resposta.getAutorNome(), ForumLimits.MAX_NOME_AUTOR),
                limitar(normalizarEmail(resposta.getAutorEmail()), ForumLimits.MAX_EMAIL),
                limitar(normalizarUsername(resposta.getAutorUsername()), 40),
                limitar(resposta.getAutorFotoUri(), ForumLimits.MAX_FOTO_URI),
                resposta.isAutorAgencia(),
                limitar(InputSecurityUtils.sanitizeUserText(resposta.getMensagem()), ForumLimits.MAX_RESPOSTA),
                resposta.getCriadoEm(),
                nivelSeguro,
                resposta.isVisivel(),
                resposta.isTemRespostas(),
                garantirLista(resposta.getUsuariosLike()),
                garantirLista(resposta.getUsuariosDislike())
        );

        respostaSegura.setLikesServidor(resposta.getLikes());
        respostaSegura.setDislikesServidor(resposta.getDislikes());

        return respostaSegura;
    }

    private List<String> garantirLista(List<String> lista) {
        List<String> resultado = new ArrayList<>();

        if (lista == null) {
            return resultado;
        }

        for (String item : lista) {
            String valor = normalizarEmail(item);
            if (!valor.isEmpty() && !resultado.contains(valor)) {
                resultado.add(valor);
            }
        }

        return resultado;
    }

    private String limitar(String valor, int max) {
        if (valor == null) {
            return "";
        }
        return valor.length() > max ? valor.substring(0, max) : valor;
    }

    private String normalizarEmail(String email) {
        return InputSecurityUtils.sanitizeUserText(email).trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String normalizarIdentificador(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor).trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String normalizarUsername(String valor) {
        String username = InputSecurityUtils.sanitizeUserText(valor).trim().toLowerCase(java.util.Locale.ROOT);
        if (username.startsWith("@")) {
            username = username.substring(1);
        }
        return username.replaceAll("[^a-z0-9._]", "");
    }

    private boolean autorCorresponde(String autorEmail,
                                     String autorUsername,
                                     String emailNormalizado,
                                     String usernameNormalizado) {
        String emailAutor = normalizarIdentificador(autorEmail);
        String usernameAutor = normalizarUsername(autorUsername);

        if (usernameAutor.isEmpty() && !emailAutor.contains("@")) {
            usernameAutor = normalizarUsername(emailAutor);
        }

        boolean mesmoEmail = !emailNormalizado.isEmpty() && emailAutor.equals(emailNormalizado);
        boolean mesmoUsername = !usernameNormalizado.isEmpty() && usernameAutor.equals(usernameNormalizado);

        return mesmoEmail || mesmoUsername;
    }

    private boolean atualizarAutorPost(PostForum post,
                                       String nomeAtual,
                                       String usernameAtual,
                                       String fotoAtual,
                                       boolean autorAgencia) {
        boolean alterou = false;

        if (!nomeAtual.isEmpty() && !nomeAtual.equals(post.getAutorNome())) {
            post.setAutorNome(nomeAtual);
            alterou = true;
        }

        if (!usernameAtual.isEmpty() && !usernameAtual.equals(post.getAutorUsername())) {
            post.setAutorUsername(usernameAtual);
            alterou = true;
        }

        if (!fotoAtual.equals(post.getAutorFotoUri())) {
            post.setAutorFotoUri(fotoAtual);
            alterou = true;
        }

        if (post.isAutorAgencia() != autorAgencia) {
            post.setAutorAgencia(autorAgencia);
            alterou = true;
        }

        return alterou;
    }

    private boolean atualizarAutorResposta(RespostaForum resposta,
                                           String nomeAtual,
                                           String usernameAtual,
                                           String fotoAtual,
                                           boolean autorAgencia) {
        boolean alterou = false;

        if (!nomeAtual.isEmpty() && !nomeAtual.equals(resposta.getAutorNome())) {
            resposta.setAutorNome(nomeAtual);
            alterou = true;
        }

        if (!usernameAtual.isEmpty() && !usernameAtual.equals(resposta.getAutorUsername())) {
            resposta.setAutorUsername(usernameAtual);
            alterou = true;
        }

        if (!fotoAtual.equals(resposta.getAutorFotoUri())) {
            resposta.setAutorFotoUri(fotoAtual);
            alterou = true;
        }

        if (resposta.isAutorAgencia() != autorAgencia) {
            resposta.setAutorAgencia(autorAgencia);
            alterou = true;
        }

        return alterou;
    }

    private void atualizarTotalRespostas(PostForum post) {
        int total = post != null && post.getRespostas() != null ? post.getRespostas().size() : 0;
        if (post != null) {
            post.setQuantidadeRespostasServidor(total);
        }
    }
}
