package com.example.mapadointercambista.model.user;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import com.example.mapadointercambista.BuildConfig;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SessionManager {

    private static final String PREF_NAME = "mapa_intercambista_session";
    private static final String KEY_USUARIOS = "usuarios";
    private static final String KEY_EMAIL_LOGADO = "email_logado";
    private static final String KEY_API_AGENCIA_FOTO_URI = "api_agencia_foto_uri";
    private static final String KEY_LOCAL_AGENCIA_FOTO_PREFIX = "local_agencia_foto_";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_TOKEN_EXPIRATION = "token_expiration";
    private static final String KEY_AUTH_MODE = "auth_mode";
    private static final String KEY_AGENCIAS = "agencias";
    private static final String KEY_API_NOME = "api_nome";
    private static final String KEY_API_USERNAME = "api_username";
    private static final String KEY_API_SOBRENOME = "api_sobrenome";
    private static final String KEY_API_IDADE = "api_idade";
    private static final String KEY_API_FOTO_URI = "api_foto_uri";
    private static final String AUTH_MODE_API = "api";
    private static final String AUTH_MODE_LOCAL = "local";
    private static final int PBKDF2_ITERATIONS = 120000;
    private static final int HASH_SIZE_BITS = 256;
    private static final int SALT_SIZE_BYTES = 16;
    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;
    private final Gson gson;
    private static final String KEY_ACCOUNT_TYPE = "account_type";
    private static final String ACCOUNT_TYPE_USER = "user";
    private static final String ACCOUNT_TYPE_AGENCIA = "agencia";
    private static final String KEY_API_AGENCIA_NOME_FANTASIA = "api_agencia_nome_fantasia";
    private static final String KEY_API_AGENCIA_RAZAO_SOCIAL = "api_agencia_razao_social";
    private static final String KEY_API_AGENCIA_CNPJ = "api_agencia_cnpj";
    private static final String KEY_API_AGENCIA_USERNAME = "api_agencia_username";

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
        gson = new Gson();
    }

    public boolean cadastrarUsuario(String nome, String email, String senha) {
        return cadastrarUsuario(nome, "", "", 0, email, senha);
    }

    public boolean cadastrarUsuario(String nome,
                                    String sobrenome,
                                    String username,
                                    int idade,
                                    String email,
                                    String senha) {
        List<Usuario> usuarios = carregarUsuarios();

        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equalsIgnoreCase(email)) {
                return false;
            }
        }

        String senhaHash = gerarHashSenha(senha);
        usuarios.add(new Usuario(
                valorSeguro(nome),
                valorSeguro(sobrenome),
                valorSeguro(username),
                Math.max(idade, 0),
                valorSeguro(email),
                senhaHash,
                ""
        ));
        salvarUsuarios(usuarios);
        return true;
    }

    public boolean usuarioExiste() {
        return !carregarUsuarios().isEmpty();
    }

    public boolean fazerLogin(String email, String senha) {
        List<Usuario> usuarios = carregarUsuarios();

        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equalsIgnoreCase(email)
                    && verificarSenha(senha, usuario.getSenhaHash())) {

                editor.putString(KEY_EMAIL_LOGADO, usuario.getEmail());
                editor.putString(KEY_AUTH_MODE, AUTH_MODE_LOCAL);
                editor.remove(KEY_TOKEN);
                editor.remove(KEY_TOKEN_EXPIRATION);
                limparCachePerfilApi();
                editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_USER);
                editor.apply();
                return true;
            }
        }

        return false;
    }

    public boolean cadastrarAgenciaLocal(String razaoSocial,
                                         String nomeFantasia,
                                         String cnpj,
                                         String username,
                                         String email,
                                         String senha) {
        String razaoSocialSegura = valorSeguro(razaoSocial);
        String nomeFantasiaSeguro = valorSeguro(nomeFantasia);
        String cnpjSeguro = valorSeguro(cnpj).replaceAll("\\D", "");
        String usernameSeguro = valorSeguro(username).toLowerCase(java.util.Locale.ROOT);
        String emailSeguro = valorSeguro(email).toLowerCase(java.util.Locale.ROOT);

        if (emailSeguro.isEmpty() || usernameSeguro.isEmpty() || cnpjSeguro.isEmpty()) {
            return false;
        }

        List<Agencia> agencias = carregarAgencias();

        for (Agencia agencia : agencias) {
            normalizarAgenciaLegada(agencia);

            boolean mesmoEmail = agencia.getEmail().equalsIgnoreCase(emailSeguro);
            boolean mesmoUsername = agencia.getUsername().equalsIgnoreCase(usernameSeguro);
            boolean mesmoCnpj = agencia.getCnpj().equals(cnpjSeguro);

            if (mesmoEmail || mesmoUsername || mesmoCnpj) {
                return false;
            }
        }

        String senhaHash = gerarHashSenha(senha);

        agencias.add(new Agencia(
                razaoSocialSegura,
                nomeFantasiaSeguro,
                cnpjSeguro,
                usernameSeguro,
                emailSeguro,
                senhaHash
        ));

        salvarAgencias(agencias);

        editor.putString(KEY_EMAIL_LOGADO, emailSeguro);
        editor.putString(KEY_AUTH_MODE, AUTH_MODE_LOCAL);
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_TOKEN_EXPIRATION);
        limparCachePerfilApi();
        limparCachePerfilAgenciaApi();
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_AGENCIA);
        editor.apply();

        return true;
    }

    public boolean fazerLoginAgenciaLocal(String email, String senha) {
        String emailSeguro = valorSeguro(email).toLowerCase(java.util.Locale.ROOT);

        if (emailSeguro.isEmpty()) {
            return false;
        }

        List<Agencia> agencias = carregarAgencias();

        for (Agencia agencia : agencias) {
            normalizarAgenciaLegada(agencia);

            if (agencia.getEmail().equalsIgnoreCase(emailSeguro)
                    && verificarSenha(senha, agencia.getSenhaHash())) {

                editor.putString(KEY_EMAIL_LOGADO, agencia.getEmail());
                editor.putString(KEY_AUTH_MODE, AUTH_MODE_LOCAL);
                editor.remove(KEY_TOKEN);
                editor.remove(KEY_TOKEN_EXPIRATION);
                limparCachePerfilApi();
                limparCachePerfilAgenciaApi();
                editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_AGENCIA);
                editor.apply();

                return true;
            }
        }

        return false;
    }

    public Agencia getAgenciaLogada() {
        String emailLogado = prefs.getString(KEY_EMAIL_LOGADO, null);

        if (emailLogado == null || emailLogado.trim().isEmpty()) {
            return null;
        }

        List<Agencia> agencias = carregarAgencias();

        for (Agencia agencia : agencias) {
            normalizarAgenciaLegada(agencia);

            if (agencia.getEmail().equalsIgnoreCase(emailLogado)) {
                return agencia;
            }
        }

        return null;
    }

    public void salvarTipoConta(String tipoConta) {
        editor.putString(KEY_ACCOUNT_TYPE, tipoConta);
        editor.apply();
    }

    public String getTipoConta() {
        return prefs.getString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_USER);
    }

    public boolean isContaAgencia() {
        return ACCOUNT_TYPE_AGENCIA.equals(getTipoConta());
    }

    public boolean isContaUsuario() {
        return ACCOUNT_TYPE_USER.equals(getTipoConta());
    }

    public void salvarPerfilAgenciaApi(String email,
                                       String username,
                                       String nomeFantasia,
                                       String razaoSocial,
                                       String cnpj) {
        editor.putString(KEY_EMAIL_LOGADO, valorSeguro(email));
        editor.putString(KEY_API_AGENCIA_USERNAME, valorSeguro(username).toLowerCase(java.util.Locale.ROOT));
        editor.putString(KEY_API_AGENCIA_NOME_FANTASIA, valorSeguro(nomeFantasia));
        editor.putString(KEY_API_AGENCIA_RAZAO_SOCIAL, valorSeguro(razaoSocial));
        editor.putString(KEY_API_AGENCIA_CNPJ, valorSeguro(cnpj));
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_AGENCIA);
        editor.apply();
    }

    public String getAgenciaUsername() {
        Agencia agencia = getAgenciaLogada();
        if (agencia != null && !agencia.getUsername().trim().isEmpty()) {
            return agencia.getUsername();
        }

        return prefs.getString(KEY_API_AGENCIA_USERNAME, "");
    }

    public String getAgenciaNomeFantasia() {
        Agencia agencia = getAgenciaLogada();
        if (agencia != null && !agencia.getNomeFantasia().trim().isEmpty()) {
            return agencia.getNomeFantasia();
        }

        return prefs.getString(KEY_API_AGENCIA_NOME_FANTASIA, "");
    }

    public String getAgenciaRazaoSocial() {
        Agencia agencia = getAgenciaLogada();
        if (agencia != null && !agencia.getRazaoSocial().trim().isEmpty()) {
            return agencia.getRazaoSocial();
        }

        return prefs.getString(KEY_API_AGENCIA_RAZAO_SOCIAL, "");
    }

    public String getAgenciaCnpj() {
        Agencia agencia = getAgenciaLogada();
        if (agencia != null && !agencia.getCnpj().trim().isEmpty()) {
            return agencia.getCnpj();
        }

        return prefs.getString(KEY_API_AGENCIA_CNPJ, "");
    }

    public void salvarLoginApiAgencia(String email, String token, long duracaoMillis) {
        long expirationTime = System.currentTimeMillis() + duracaoMillis;

        limparCachePerfilApi();

        editor.putString(KEY_EMAIL_LOGADO, valorSeguro(email).toLowerCase(java.util.Locale.ROOT));
        editor.putString(KEY_TOKEN, valorSeguro(token));
        editor.putLong(KEY_TOKEN_EXPIRATION, expirationTime);
        editor.putString(KEY_AUTH_MODE, AUTH_MODE_API);
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_AGENCIA);
        editor.apply();
    }

    public void salvarLoginApi(String email, String token, long duracaoMillis) {
        long expirationTime = System.currentTimeMillis() + duracaoMillis;

        limparCachePerfilAgenciaApi();

        editor.putString(KEY_EMAIL_LOGADO, valorSeguro(email).toLowerCase(java.util.Locale.ROOT));
        editor.putString(KEY_TOKEN, valorSeguro(token));
        editor.putLong(KEY_TOKEN_EXPIRATION, expirationTime);
        editor.putString(KEY_AUTH_MODE, AUTH_MODE_API);
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_USER);
        editor.apply();
    }

    public void salvarPerfilApi(String nome, String email, String username, String sobrenome, int idade) {
        if (isContaAgencia()) {
            return;
        }

        if (email != null && !email.trim().isEmpty()) {
            editor.putString(KEY_EMAIL_LOGADO, email.trim());
        }

        editor.putString(KEY_API_NOME, valorSeguro(nome));
        editor.putString(KEY_API_USERNAME, valorSeguro(username).toLowerCase(java.util.Locale.ROOT));
        editor.putString(KEY_API_SOBRENOME, valorSeguro(sobrenome));
        editor.putInt(KEY_API_IDADE, Math.max(idade, 0));
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_USER);
        editor.apply();
    }

    public String getEmailSessaoAtual() {
        String email = prefs.getString(KEY_EMAIL_LOGADO, "");
        return email != null ? email : "";
    }

    public boolean usernameAgenciaDisponivelLocalmente(String usernameDesejado) {
        String usernameSeguro = valorSeguro(usernameDesejado).toLowerCase(java.util.Locale.ROOT);

        if (usernameSeguro.isEmpty()) {
            return false;
        }

        Agencia agenciaLogada = getAgenciaLogada();
        String emailAgenciaLogada = agenciaLogada != null ? agenciaLogada.getEmail() : getEmailSessaoAtual();

        List<Agencia> agencias = carregarAgencias();

        for (Agencia agencia : agencias) {
            if (agencia == null) {
                continue;
            }

            normalizarAgenciaLegada(agencia);

            boolean mesmaAgencia = !emailAgenciaLogada.isEmpty()
                    && agencia.getEmail().equalsIgnoreCase(emailAgenciaLogada);

            if (!mesmaAgencia && agencia.getUsername().equalsIgnoreCase(usernameSeguro)) {
                return false;
            }
        }

        return true;
    }

    public boolean atualizarPerfilAgenciaLocal(String razaoSocial,
                                               String nomeFantasia,
                                               String novoUsername) {
        Agencia agenciaLogada = getAgenciaLogada();

        if (agenciaLogada == null) {
            return false;
        }

        String emailLogado = agenciaLogada.getEmail();
        String usernameSeguro = valorSeguro(novoUsername).toLowerCase(java.util.Locale.ROOT);

        if (emailLogado.isEmpty() || usernameSeguro.isEmpty()) {
            return false;
        }

        List<Agencia> agencias = carregarAgencias();

        for (Agencia agencia : agencias) {
            if (agencia == null) {
                continue;
            }

            normalizarAgenciaLegada(agencia);

            boolean mesmaAgencia = agencia.getEmail().equalsIgnoreCase(emailLogado);

            if (!mesmaAgencia && agencia.getUsername().equalsIgnoreCase(usernameSeguro)) {
                return false;
            }
        }

        boolean alterado = false;

        for (Agencia agencia : agencias) {
            if (agencia == null) {
                continue;
            }

            normalizarAgenciaLegada(agencia);

            if (agencia.getEmail().equalsIgnoreCase(emailLogado)) {
                agencia.setRazaoSocial(valorSeguro(razaoSocial));
                agencia.setNomeFantasia(valorSeguro(nomeFantasia));
                agencia.setUsername(usernameSeguro);
                alterado = true;
                break;
            }
        }

        if (!alterado) {
            return false;
        }

        salvarAgencias(agencias);

        editor.putString(KEY_EMAIL_LOGADO, emailLogado);
        editor.putString(KEY_AUTH_MODE, AUTH_MODE_LOCAL);
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_AGENCIA);
        editor.apply();

        return true;
    }

    public void atualizarPerfilAgenciaApiCache(String razaoSocial,
                                               String nomeFantasia,
                                               String novoUsername,
                                               String cnpj) {
        editor.putString(KEY_API_AGENCIA_RAZAO_SOCIAL, valorSeguro(razaoSocial));
        editor.putString(KEY_API_AGENCIA_NOME_FANTASIA, valorSeguro(nomeFantasia));
        editor.putString(KEY_API_AGENCIA_USERNAME, valorSeguro(novoUsername).toLowerCase(java.util.Locale.ROOT));
        editor.putString(KEY_API_AGENCIA_CNPJ, valorSeguro(cnpj));
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_AGENCIA);
        editor.apply();
    }

    public void salvarFotoAgencia(String fotoUri) {
        String fotoSegura = valorSeguro(fotoUri);
        String email = getEmailSessaoAtual();

        if (!email.isEmpty()) {
            editor.putString(KEY_LOCAL_AGENCIA_FOTO_PREFIX + email.toLowerCase(java.util.Locale.ROOT), fotoSegura);
        }

        editor.putString(KEY_API_AGENCIA_FOTO_URI, fotoSegura);
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_AGENCIA);
        editor.apply();
    }

    public String getFotoAgencia() {
        String email = getEmailSessaoAtual();

        if (!email.isEmpty()) {
            String fotoLocal = prefs.getString(KEY_LOCAL_AGENCIA_FOTO_PREFIX + email.toLowerCase(java.util.Locale.ROOT), "");
            if (fotoLocal != null && !fotoLocal.trim().isEmpty()) {
                return fotoLocal;
            }
        }

        String fotoApi = prefs.getString(KEY_API_AGENCIA_FOTO_URI, "");
        return fotoApi != null ? fotoApi : "";
    }

    public String getNomeAutorForum() {
        if (isContaAgencia()) {
            String nomeFantasia = getAgenciaNomeFantasia();
            if (nomeFantasia != null && !nomeFantasia.trim().isEmpty()) {
                return nomeFantasia.trim();
            }

            String razaoSocial = getAgenciaRazaoSocial();
            if (razaoSocial != null && !razaoSocial.trim().isEmpty()) {
                return razaoSocial.trim();
            }

            return "Agência";
        }

        return getNomeUsuario();
    }

    public String getUsernameAutorForum() {
        String username = isContaAgencia() ? getAgenciaUsername() : getUsernameUsuario();
        return username != null ? username.trim().toLowerCase(java.util.Locale.ROOT) : "";
    }

    public String getFotoAutorForum() {
        if (isContaAgencia()) {
            return normalizarUrlArquivoApi(getFotoAgencia());
        }

        return getFotoUsuario();
    }

    public boolean isAutorAgenciaForum() {
        return isContaAgencia();
    }

    public void entrarComGoogle(String nomeCompleto, String email, String fotoUri) {
        String nomeSeguro = valorSeguro(nomeCompleto);
        String emailSeguro = valorSeguro(email).toLowerCase(java.util.Locale.ROOT);
        String fotoSegura = valorSeguro(fotoUri);

        if (emailSeguro.isEmpty()) {
            return;
        }

        String primeiroNome = extrairPrimeiroNome(nomeSeguro);
        String sobrenome = extrairSobrenome(nomeSeguro);
        String usernameGerado = gerarUsernameBase(emailSeguro, primeiroNome);

        List<Usuario> usuarios = carregarUsuarios();
        Usuario usuarioExistente = null;

        for (Usuario usuario : usuarios) {
            normalizarUsuarioLegado(usuario);
            if (usuario.getEmail().equalsIgnoreCase(emailSeguro)) {
                usuarioExistente = usuario;
                break;
            }
        }

        if (usuarioExistente == null) {
            String senhaDummyHash = gerarHashSenha("google_auth_" + System.currentTimeMillis());

            usuarios.add(new Usuario(
                    primeiroNome,
                    sobrenome,
                    usernameGerado,
                    0,
                    emailSeguro,
                    senhaDummyHash,
                    fotoSegura
            ));
            salvarUsuarios(usuarios);
        } else {
            boolean alterado = false;

            if (usuarioExistente.getNome().trim().isEmpty() && !primeiroNome.isEmpty()) {
                usuarioExistente.setNome(primeiroNome);
                alterado = true;
            }

            if (usuarioExistente.getSobrenome().trim().isEmpty() && !sobrenome.isEmpty()) {
                usuarioExistente.setSobrenome(sobrenome);
                alterado = true;
            }

            if (usuarioExistente.getUsername().trim().isEmpty()) {
                usuarioExistente.setUsername(gerarUsernameDisponivelLocalmente(usernameGerado, usuarios, usuarioExistente.getEmail()));
                alterado = true;
            }

            if (!fotoSegura.isEmpty()) {
                usuarioExistente.setFotoUri(fotoSegura);
                alterado = true;
            }

            if (alterado) {
                salvarUsuarios(usuarios);
            }
        }

        editor.putString(KEY_EMAIL_LOGADO, emailSeguro);
        editor.putString(KEY_AUTH_MODE, AUTH_MODE_LOCAL);
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_TOKEN_EXPIRATION);
        limparCachePerfilApi();
        editor.putString(KEY_ACCOUNT_TYPE, ACCOUNT_TYPE_USER);
        editor.apply();
    }

    private String gerarUsernameBase(String email, String primeiroNome) {
        String base;

        if (primeiroNome != null && !primeiroNome.trim().isEmpty()) {
            base = primeiroNome.trim().toLowerCase(java.util.Locale.ROOT);
        } else if (email != null && email.contains("@")) {
            base = email.substring(0, email.indexOf("@")).toLowerCase(java.util.Locale.ROOT);
        } else {
            base = "usuario";
        }

        base = base.replaceAll("[^a-z0-9._]", "");
        if (base.length() < 3) {
            base = base + "user";
        }

        if (base.length() > 20) {
            base = base.substring(0, 20);
        }

        return base;
    }

    private String gerarUsernameDisponivelLocalmente(String base,
                                                     List<Usuario> usuarios,
                                                     String emailDoUsuarioAtual) {
        String usernameBase = valorSeguro(base).toLowerCase(java.util.Locale.ROOT);
        if (usernameBase.isEmpty()) {
            usernameBase = "usuario";
        }

        String candidato = usernameBase;
        int contador = 1;

        while (!usernameLivreNaLista(candidato, usuarios, emailDoUsuarioAtual)) {
            candidato = usernameBase + contador;
            contador++;
        }

        return candidato;
    }

    private boolean usernameLivreNaLista(String username,
                                         List<Usuario> usuarios,
                                         String emailDoUsuarioAtual) {
        for (Usuario usuario : usuarios) {
            if (usuario == null) {
                continue;
            }

            normalizarUsuarioLegado(usuario);

            boolean mesmoUsuario = emailDoUsuarioAtual != null
                    && usuario.getEmail().equalsIgnoreCase(emailDoUsuarioAtual);

            if (!mesmoUsuario && usuario.getUsername().equalsIgnoreCase(username)) {
                return false;
            }
        }
        return true;
    }

    private String extrairPrimeiroNome(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.trim().isEmpty()) {
            return "Usuário";
        }

        String[] partes = nomeCompleto.trim().split("\\s+");
        return partes.length > 0 ? partes[0] : "Usuário";
    }

    private String extrairSobrenome(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.trim().isEmpty()) {
            return "";
        }

        String[] partes = nomeCompleto.trim().split("\\s+", 2);
        return partes.length > 1 ? partes[1] : "";
    }

    public boolean estaLogado() {
        String modo = prefs.getString(KEY_AUTH_MODE, "");

        if (AUTH_MODE_API.equals(modo)) {
            String emailLogado = prefs.getString(KEY_EMAIL_LOGADO, null);
            return isTokenValido() && emailLogado != null && !emailLogado.trim().isEmpty();
        }

        if (AUTH_MODE_LOCAL.equals(modo)) {
            if (isContaAgencia()) {
                return getAgenciaLogada() != null;
            }

            return getUsuarioLogado() != null;
        }

        return false;
    }

    public boolean possuiEmailLogado() {
        String emailLogado = prefs.getString(KEY_EMAIL_LOGADO, null);
        return emailLogado != null && !emailLogado.trim().isEmpty();
    }

    public boolean isTokenValido() {
        long expiration = prefs.getLong(KEY_TOKEN_EXPIRATION, 0);
        return expiration > 0 && System.currentTimeMillis() < expiration;
    }

    public boolean sessaoApiExpirada() {
        String modo = prefs.getString(KEY_AUTH_MODE, "");
        return AUTH_MODE_API.equals(modo) && !isTokenValido();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public boolean isModoApi() {
        return AUTH_MODE_API.equals(prefs.getString(KEY_AUTH_MODE, ""));
    }

    public boolean isModoLocal() {
        return AUTH_MODE_LOCAL.equals(prefs.getString(KEY_AUTH_MODE, ""));
    }

    public void logout() {
        editor.remove(KEY_EMAIL_LOGADO);
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_TOKEN_EXPIRATION);
        editor.remove(KEY_AUTH_MODE);
        editor.remove(KEY_ACCOUNT_TYPE);

        limparCachePerfilApi();
        limparCachePerfilAgenciaApi();

        editor.commit();
    }

    public Usuario getUsuarioLogado() {
        String emailLogado = prefs.getString(KEY_EMAIL_LOGADO, null);

        if (emailLogado == null || emailLogado.isEmpty()) {
            return null;
        }

        List<Usuario> usuarios = carregarUsuarios();

        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equalsIgnoreCase(emailLogado)) {
                normalizarUsuarioLegado(usuario);
                return usuario;
            }
        }

        return null;
    }

    public String getNomeUsuario() {
        Usuario usuario = getUsuarioLogado();
        if (usuario != null) {
            String nomeCompleto = usuario.getNomeCompleto();
            if (!nomeCompleto.trim().isEmpty()) {
                return nomeCompleto;
            }
        }

        String nomeApi = prefs.getString(KEY_API_NOME, "");
        String sobrenomeApi = prefs.getString(KEY_API_SOBRENOME, "");

        String nomeCompletoApi = montarNomeCompleto(nomeApi, sobrenomeApi);
        if (!nomeCompletoApi.isEmpty()) {
            return nomeCompletoApi;
        }

        return "Usuário";
    }

    public String getPrimeiroNomeUsuario() {
        Usuario usuario = getUsuarioLogado();
        if (usuario != null && !usuario.getNome().trim().isEmpty()) {
            return usuario.getNome().trim();
        }

        String nomeApi = prefs.getString(KEY_API_NOME, "");
        if (nomeApi != null && !nomeApi.trim().isEmpty()) {
            return nomeApi.trim();
        }

        return "Usuário";
    }

    public String getEmailUsuario() {
        Usuario usuario = getUsuarioLogado();
        if (usuario != null && !usuario.getEmail().trim().isEmpty()) {
            return usuario.getEmail();
        }

        String emailApi = prefs.getString(KEY_EMAIL_LOGADO, "");
        return emailApi != null ? emailApi : "";
    }

    public String getUsernameUsuario() {
        Usuario usuario = getUsuarioLogado();
        if (usuario != null && !usuario.getUsername().trim().isEmpty()) {
            return usuario.getUsername();
        }

        String usernameApi = prefs.getString(KEY_API_USERNAME, "");
        return usernameApi != null ? usernameApi : "";
    }

    public String getSobrenomeUsuario() {
        Usuario usuario = getUsuarioLogado();
        if (usuario != null && !usuario.getSobrenome().trim().isEmpty()) {
            return usuario.getSobrenome();
        }

        String sobrenomeApi = prefs.getString(KEY_API_SOBRENOME, "");
        return sobrenomeApi != null ? sobrenomeApi : "";
    }

    public int getIdadeUsuario() {
        Usuario usuario = getUsuarioLogado();
        if (usuario != null && usuario.getIdade() > 0) {
            return usuario.getIdade();
        }

        return Math.max(prefs.getInt(KEY_API_IDADE, 0), 0);
    }

    public String getFotoUsuario() {
        Usuario usuario = getUsuarioLogado();
        if (usuario != null && !usuario.getFotoUri().trim().isEmpty()) {
            return usuario.getFotoUri();
        }

        String fotoApi = prefs.getString(KEY_API_FOTO_URI, "");
        return normalizarUrlArquivoApi(fotoApi);
    }

    public void salvarFotoUsuario(String fotoUri) {
        Usuario usuarioLogado = getUsuarioLogado();

        if (usuarioLogado != null) {
            List<Usuario> usuarios = carregarUsuarios();

            for (Usuario usuario : usuarios) {
                if (usuario.getEmail().equalsIgnoreCase(usuarioLogado.getEmail())) {
                    normalizarUsuarioLegado(usuario);
                    usuario.setFotoUri(valorSeguro(fotoUri));
                    break;
                }
            }

            salvarUsuarios(usuarios);
            return;
        }

        if (isModoApi()) {
            editor.putString(KEY_API_FOTO_URI, normalizarUrlArquivoApi(fotoUri));
            editor.apply();
        }
    }

    private String normalizarUrlArquivoApi(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "";
        }

        String urlSegura = url.trim();

        if (urlSegura.startsWith("content://")
                || urlSegura.startsWith("file://")
                || urlSegura.startsWith("https://")) {
            return urlSegura;
        }

        if (urlSegura.startsWith("http://")) {
            return "";
        }

        String baseUrl = BuildConfig.API_BASE_URL;

        if (baseUrl.endsWith("/") && urlSegura.startsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1) + urlSegura;
        }

        if (!baseUrl.endsWith("/") && !urlSegura.startsWith("/")) {
            return baseUrl + "/" + urlSegura;
        }

        return baseUrl + urlSegura;
    }

    public void salvarUsuarioLocalSeNaoExistir(String nome, String email, String senha) {
        salvarUsuarioLocalSeNaoExistir(nome, "", "", 0, email, senha);
    }

    public void salvarUsuarioLocalSeNaoExistir(String nome,
                                               String sobrenome,
                                               String username,
                                               int idade,
                                               String email,
                                               String senha) {
        List<Usuario> usuarios = carregarUsuarios();

        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equalsIgnoreCase(email)) {
                normalizarUsuarioLegado(usuario);

                boolean alterado = false;

                if (usuario.getNome().trim().isEmpty() && nome != null && !nome.trim().isEmpty()) {
                    usuario.setNome(nome.trim());
                    alterado = true;
                }

                if (usuario.getSobrenome().trim().isEmpty() && sobrenome != null && !sobrenome.trim().isEmpty()) {
                    usuario.setSobrenome(sobrenome.trim());
                    alterado = true;
                }

                if (usuario.getUsername().trim().isEmpty() && username != null && !username.trim().isEmpty()) {
                    usuario.setUsername(username.trim().toLowerCase(java.util.Locale.ROOT));
                    alterado = true;
                }

                if (usuario.getIdade() <= 0 && idade > 0) {
                    usuario.setIdade(idade);
                    alterado = true;
                }

                if (alterado) {
                    salvarUsuarios(usuarios);
                }
                return;
            }
        }

        String senhaHash = gerarHashSenha(senha);
        usuarios.add(new Usuario(
                valorSeguro(nome),
                valorSeguro(sobrenome),
                valorSeguro(username).toLowerCase(java.util.Locale.ROOT),
                Math.max(idade, 0),
                valorSeguro(email),
                senhaHash,
                ""
        ));
        salvarUsuarios(usuarios);
    }

    public long getTempoRestanteToken() {
        long expiration = prefs.getLong(KEY_TOKEN_EXPIRATION, 0);
        long restante = expiration - System.currentTimeMillis();
        return Math.max(restante, 0);
    }

    private List<Usuario> carregarUsuarios() {
        String json = prefs.getString(KEY_USUARIOS, null);

        if (json == null) {
            return new ArrayList<>();
        }

        Type type = new TypeToken<List<Usuario>>() {}.getType();
        List<Usuario> usuarios = gson.fromJson(json, type);

        if (usuarios == null) {
            return new ArrayList<>();
        }

        for (Usuario usuario : usuarios) {
            normalizarUsuarioLegado(usuario);
        }

        return usuarios;
    }

    private void salvarUsuarios(List<Usuario> usuarios) {
        editor.putString(KEY_USUARIOS, gson.toJson(usuarios));
        editor.apply();
    }

    private void limparCachePerfilApi() {
        editor.remove(KEY_API_NOME);
        editor.remove(KEY_API_USERNAME);
        editor.remove(KEY_API_SOBRENOME);
        editor.remove(KEY_API_IDADE);
        editor.remove(KEY_API_FOTO_URI);
    }

    private void normalizarUsuarioLegado(Usuario usuario) {
        if (usuario == null) {
            return;
        }

        if (usuario.getSobrenome() == null) {
            usuario.setSobrenome("");
        }

        if (usuario.getUsername() == null) {
            usuario.setUsername("");
        }

        if (usuario.getIdade() < 0) {
            usuario.setIdade(0);
        }

        if (usuario.getNome() == null) {
            usuario.setNome("");
        }

        if (usuario.getFotoUri() == null) {
            usuario.setFotoUri("");
        }
    }

    private String montarNomeCompleto(String nome, String sobrenome) {
        String nomeSeguro = valorSeguro(nome);
        String sobrenomeSeguro = valorSeguro(sobrenome);

        if (nomeSeguro.isEmpty() && sobrenomeSeguro.isEmpty()) {
            return "";
        }

        if (sobrenomeSeguro.isEmpty()) {
            return nomeSeguro;
        }

        if (nomeSeguro.isEmpty()) {
            return sobrenomeSeguro;
        }

        return nomeSeguro + " " + sobrenomeSeguro;
    }

    private String valorSeguro(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String gerarHashSenha(String senha) {
        try {
            byte[] salt = new byte[SALT_SIZE_BYTES];
            SecureRandom secureRandom = new SecureRandom();
            secureRandom.nextBytes(salt);

            KeySpec spec = new PBEKeySpec(
                    senha.toCharArray(),
                    salt,
                    PBKDF2_ITERATIONS,
                    HASH_SIZE_BITS
            );

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();

            String saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP);
            String hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP);

            return PBKDF2_ITERATIONS + ":" + saltBase64 + ":" + hashBase64;
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar hash da senha", e);
        }
    }

    public void atualizarUsernameUsuario(String usernameAtual, String novoUsername) {
        String atualSeguro = valorSeguro(usernameAtual).toLowerCase(java.util.Locale.ROOT);
        String novoSeguro = valorSeguro(novoUsername).toLowerCase(java.util.Locale.ROOT);

        if (novoSeguro.isEmpty()) {
            return;
        }

        Usuario usuarioLogado = getUsuarioLogado();
        List<Usuario> usuarios = carregarUsuarios();
        boolean alterado = false;

        for (Usuario usuario : usuarios) {
            normalizarUsuarioLegado(usuario);

            boolean mesmoUsuarioPorEmail = usuarioLogado != null
                    && usuario.getEmail().equalsIgnoreCase(usuarioLogado.getEmail());

            boolean mesmoUsuarioPorUsername = !atualSeguro.isEmpty()
                    && usuario.getUsername().equalsIgnoreCase(atualSeguro);

            if (mesmoUsuarioPorEmail || mesmoUsuarioPorUsername) {
                usuario.setUsername(novoSeguro);
                alterado = true;
                break;
            }
        }

        if (alterado) {
            salvarUsuarios(usuarios);
        }

        editor.putString(KEY_API_USERNAME, novoSeguro);
        editor.apply();
    }

    public boolean usernameDisponivelLocalmente(String usernameDesejado) {
        String usernameSeguro = valorSeguro(usernameDesejado).toLowerCase(java.util.Locale.ROOT);
        if (usernameSeguro.isEmpty()) {
            return false;
        }

        Usuario usuarioLogado = getUsuarioLogado();
        List<Usuario> usuarios = carregarUsuarios();

        for (Usuario usuario : usuarios) {
            normalizarUsuarioLegado(usuario);

            boolean mesmoUsuarioLogado = usuarioLogado != null
                    && usuario.getEmail().equalsIgnoreCase(usuarioLogado.getEmail());

            if (!mesmoUsuarioLogado && usuario.getUsername().equalsIgnoreCase(usernameSeguro)) {
                return false;
            }
        }

        return true;
    }

    private boolean verificarSenha(String senhaDigitada, String senhaHashArmazenada) {
        try {
            if (senhaHashArmazenada == null || senhaHashArmazenada.trim().isEmpty()) {
                return false;
            }

            String[] partes = senhaHashArmazenada.split(":");
            if (partes.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(partes[0]);
            byte[] salt = Base64.decode(partes[1], Base64.NO_WRAP);
            byte[] hashEsperado = Base64.decode(partes[2], Base64.NO_WRAP);

            KeySpec spec = new PBEKeySpec(
                    senhaDigitada.toCharArray(),
                    salt,
                    iterations,
                    hashEsperado.length * 8
            );

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashAtual = factory.generateSecret(spec).getEncoded();

            return comparacaoConstante(hashEsperado, hashAtual);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean comparacaoConstante(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }

        int resultado = 0;
        for (int i = 0; i < a.length; i++) {
            resultado |= a[i] ^ b[i];
        }
        return resultado == 0;
    }

    private List<Agencia> carregarAgencias() {
        String json = prefs.getString(KEY_AGENCIAS, null);

        if (json == null) {
            return new ArrayList<>();
        }

        Type type = new TypeToken<List<Agencia>>() {}.getType();
        List<Agencia> agencias = gson.fromJson(json, type);

        if (agencias == null) {
            return new ArrayList<>();
        }

        for (Agencia agencia : agencias) {
            normalizarAgenciaLegada(agencia);
        }

        return agencias;
    }

    private void salvarAgencias(List<Agencia> agencias) {
        editor.putString(KEY_AGENCIAS, gson.toJson(agencias));
        editor.apply();
    }

    private void normalizarAgenciaLegada(Agencia agencia) {
        if (agencia == null) {
            return;
        }

        if (agencia.getRazaoSocial() == null) {
            agencia.setRazaoSocial("");
        }

        if (agencia.getNomeFantasia() == null) {
            agencia.setNomeFantasia("");
        }

        if (agencia.getCnpj() == null) {
            agencia.setCnpj("");
        }

        if (agencia.getUsername() == null) {
            agencia.setUsername("");
        }

        if (agencia.getEmail() == null) {
            agencia.setEmail("");
        }
    }

    private void limparCachePerfilAgenciaApi() {
        editor.remove(KEY_API_AGENCIA_NOME_FANTASIA);
        editor.remove(KEY_API_AGENCIA_RAZAO_SOCIAL);
        editor.remove(KEY_API_AGENCIA_CNPJ);
        editor.remove(KEY_API_AGENCIA_USERNAME);
        editor.remove(KEY_API_AGENCIA_FOTO_URI);
    }
}
