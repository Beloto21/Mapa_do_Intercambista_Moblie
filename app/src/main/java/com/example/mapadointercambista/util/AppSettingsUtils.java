package com.example.mapadointercambista.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.mapadointercambista.R;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class AppSettingsUtils {

    public static final String PREF_CONFIG = "configuracoes_app";
    public static final String KEY_IDIOMA = "idioma";
    public static final String KEY_NOTIFICACOES = "notificacoes";
    public static final String KEY_ACESSIBILIDADE = "acessibilidade";
    public static final String KEY_PERFIL_VISIVEL = "perfil_visivel";
    public static final String KEY_MOSTRAR_EMAIL = "mostrar_email";
    public static final String KEY_BLOQUEAR_SCREENSHOT = "bloquear_screenshot";

    private static final String ACESSIBILIDADE_TEXTO_AMPLIADO = "texto_ampliado";
    private static final String ACESSIBILIDADE_ALTO_CONTRASTE = "alto_contraste";
    private static final Map<String, String[]> TRADUCOES = criarTraducoes();

    private AppSettingsUtils() {
    }

    public static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_CONFIG, Context.MODE_PRIVATE);
    }

    public static void aplicarPreferencias(Activity activity) {
        if (activity == null) {
            return;
        }

        aplicarIdioma(activity);
        aplicarProtecaoDeTela(activity);
        aplicarAcessibilidade(activity);
        aplicarTraducoes(activity);
    }

    public static void aplicarIdioma(Context context) {
        if (context == null) {
            return;
        }

        String idioma = getPrefs(context).getString(KEY_IDIOMA, "pt-BR");
        if (idioma == null || idioma.trim().isEmpty()) {
            idioma = "pt-BR";
        }

        LocaleListCompat locales = LocaleListCompat.forLanguageTags(idioma);
        String atual = AppCompatDelegate.getApplicationLocales().toLanguageTags();

        if (!idioma.equalsIgnoreCase(atual)) {
            AppCompatDelegate.setApplicationLocales(locales);
        }
    }

    public static void aplicarProtecaoDeTela(Activity activity) {
        if (activity == null) {
            return;
        }

        boolean bloquearScreenshot = getPrefs(activity)
                .getBoolean(KEY_BLOQUEAR_SCREENSHOT, false);

        Window window = activity.getWindow();
        if (bloquearScreenshot) {
            window.setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
            );
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    public static void aplicarAcessibilidade(Activity activity) {
        if (activity == null) {
            return;
        }

        String acessibilidade = getPrefs(activity).getString(KEY_ACESSIBILIDADE, "padrao");
        float escalaTexto = ACESSIBILIDADE_TEXTO_AMPLIADO.equals(acessibilidade) ? 1.10f : 1f;

        View content = activity.findViewById(android.R.id.content);
        aplicarEscalaTexto(content, escalaTexto);

        if (ACESSIBILIDADE_ALTO_CONTRASTE.equals(acessibilidade)) {
            activity.getWindow().setStatusBarColor(Color.BLACK);
            activity.getWindow().setNavigationBarColor(Color.BLACK);
            aplicarContrasteTexto(content, true);
        } else {
            activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
            activity.getWindow().setNavigationBarColor(Color.TRANSPARENT);
            aplicarContrasteTexto(content, false);
        }
    }

    public static boolean deveMostrarEmail(Context context) {
        return context != null && getPrefs(context).getBoolean(KEY_MOSTRAR_EMAIL, false);
    }

    public static boolean perfilPublicoVisivel(Context context) {
        return context == null || getPrefs(context).getBoolean(KEY_PERFIL_VISIVEL, true);
    }

    public static boolean notificacoesAtivas(Context context) {
        if (context == null) {
            return false;
        }

        String notificacoes = getPrefs(context).getString(KEY_NOTIFICACOES, "todas");
        return !"nenhuma".equals(notificacoes);
    }

    public static boolean notificacoesImportantes(Context context) {
        if (context == null) {
            return false;
        }

        String notificacoes = getPrefs(context).getString(KEY_NOTIFICACOES, "todas");
        return "importantes".equals(notificacoes);
    }

    public static boolean reduzirMovimentos(Context context) {
        if (context == null) {
            return false;
        }

        String acessibilidade = getPrefs(context).getString(KEY_ACESSIBILIDADE, "padrao");
        return ACESSIBILIDADE_TEXTO_AMPLIADO.equals(acessibilidade)
                || ACESSIBILIDADE_ALTO_CONTRASTE.equals(acessibilidade);
    }

    public static String traduzir(Context context, String texto) {
        if (context == null || texto == null || texto.trim().isEmpty()) {
            return texto;
        }

        String idioma = getIdiomaAtual(context);
        if (!"en".equals(idioma) && !"es".equals(idioma)) {
            return texto;
        }

        String traducaoPadrao = traduzirPadroesDinamicos(idioma, texto);
        if (traducaoPadrao != null) {
            return traducaoPadrao;
        }

        String[] traducao = TRADUCOES.get(normalizarChave(texto));
        if (traducao == null) {
            return texto;
        }

        return "en".equals(idioma) ? traducao[0] : traducao[1];
    }

    public static String traduzirFormatado(Context context,
                                           String pt,
                                           String en,
                                           String es,
                                           Object... args) {
        String idioma = getIdiomaAtual(context);
        String formato = "en".equals(idioma) ? en : ("es".equals(idioma) ? es : pt);
        return String.format(Locale.getDefault(), formato, args);
    }

    public static String getIdiomaAtual(Context context) {
        if (context == null) {
            return "pt-BR";
        }

        String idioma = getPrefs(context).getString(KEY_IDIOMA, "pt-BR");
        return idioma != null && !idioma.trim().isEmpty() ? idioma.trim() : "pt-BR";
    }

    private static void aplicarTraducoes(Activity activity) {
        if (activity == null) {
            return;
        }

        View content = activity.findViewById(android.R.id.content);
        aplicarTraducoesNaView(activity, content);

        if (content != null) {
            content.post(() -> aplicarTraducoesNaView(activity, content));
            content.postDelayed(() -> aplicarTraducoesNaView(activity, content), 250);
        }
    }

    private static void aplicarTraducoesNaView(Context context, View view) {
        if (context == null || view == null) {
            return;
        }

        CharSequence description = view.getContentDescription();
        if (description != null && description.length() > 0) {
            view.setContentDescription(traduzir(context, description.toString()));
        }

        if (view instanceof TextView) {
            TextView textView = (TextView) view;

            if (!(textView instanceof EditText)) {
                CharSequence texto = textView.getText();
                if (texto != null && texto.length() > 0) {
                    textView.setText(traduzir(context, texto.toString()));
                }
            }

            CharSequence hint = textView.getHint();
            if (hint != null && hint.length() > 0) {
                textView.setHint(traduzir(context, hint.toString()));
            }
        }

        if (!(view instanceof ViewGroup)) {
            return;
        }

        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            aplicarTraducoesNaView(context, group.getChildAt(i));
        }
    }

    private static String traduzirPadroesDinamicos(String idioma, String texto) {
        String valor = texto.trim();

        if (valor.matches("\\d+ respostas?")) {
            String numero = valor.split(" ")[0];
            if ("en".equals(idioma)) {
                return numero + ("1".equals(numero) ? " reply" : " replies");
            }
            return numero + ("1".equals(numero) ? " respuesta" : " respuestas");
        }

        if (valor.matches("\\d+ pacotes encontrados?")) {
            String numero = valor.split(" ")[0];
            if ("en".equals(idioma)) {
                return numero + ("1".equals(numero) ? " package found" : " packages found");
            }
            return numero + ("1".equals(numero) ? " paquete encontrado" : " paquetes encontrados");
        }

        if (valor.matches("\\d+ avaliacoes?") || valor.matches("\\d+ avaliações?")) {
            String numero = valor.split(" ")[0];
            if ("en".equals(idioma)) {
                return numero + ("1".equals(numero) ? " review" : " reviews");
            }
            return numero + ("1".equals(numero) ? " evaluacion" : " evaluaciones");
        }

        return null;
    }

    private static Map<String, String[]> criarTraducoes() {
        Map<String, String[]> traducoes = new HashMap<>();

        adicionar(traducoes, "Voltar", "Back", "Volver");
        adicionar(traducoes, "Entrar", "Sign in", "Entrar");
        adicionar(traducoes, "Criar conta", "Create account", "Crear cuenta");
        adicionar(traducoes, "Criar conta gratis", "Create free account", "Crear cuenta gratis");
        adicionar(traducoes, "Cadastrar com Google", "Sign up with Google", "Registrarse con Google");
        adicionar(traducoes, "E-mail", "Email", "E-mail");
        adicionar(traducoes, "Senha", "Password", "Contrasena");
        adicionar(traducoes, "Nome", "First name", "Nombre");
        adicionar(traducoes, "Sobrenome", "Last name", "Apellido");
        adicionar(traducoes, "Idade", "Age", "Edad");
        adicionar(traducoes, "Username", "Username", "Usuario");
        adicionar(traducoes, "Digite seu nome", "Enter your first name", "Ingresa tu nombre");
        adicionar(traducoes, "Digite seu sobrenome", "Enter your last name", "Ingresa tu apellido");
        adicionar(traducoes, "Escolha seu username", "Choose your username", "Elige tu usuario");
        adicionar(traducoes, "Digite sua idade", "Enter your age", "Ingresa tu edad");
        adicionar(traducoes, "Digite seu e-mail", "Enter your email", "Ingresa tu e-mail");
        adicionar(traducoes, "Digite sua senha", "Enter your password", "Ingresa tu contrasena");
        adicionar(traducoes, "Confirme sua senha", "Confirm your password", "Confirma tu contrasena");
        adicionar(traducoes, "Crie sua conta", "Create your account", "Crea tu cuenta");
        adicionar(traducoes, "Preencha seus dados para comecar", "Fill in your details to begin", "Completa tus datos para empezar");
        adicionar(traducoes, "Cadastre sua agencia", "Register your agency", "Registra tu agencia");
        adicionar(traducoes, "Criar conta de agencia", "Create agency account", "Crear cuenta de agencia");
        adicionar(traducoes, "Entrar como agencia", "Sign in as agency", "Entrar como agencia");
        adicionar(traducoes, "Entrar na conta da agencia", "Sign in to the agency account", "Entrar en la cuenta de la agencia");
        adicionar(traducoes, "Use seu e-mail e senha para continuar", "Use your email and password to continue", "Usa tu e-mail y contrasena para continuar");
        adicionar(traducoes, "Razao social", "Legal name", "Razon social");
        adicionar(traducoes, "Nome fantasia", "Trade name", "Nombre comercial");
        adicionar(traducoes, "Digite a razao social", "Enter the legal name", "Ingresa la razon social");
        adicionar(traducoes, "Digite o nome fantasia", "Enter the trade name", "Ingresa el nombre comercial");
        adicionar(traducoes, "Digite o CNPJ", "Enter the CNPJ", "Ingresa el CNPJ");
        adicionar(traducoes, "Escolha o username da agencia", "Choose the agency username", "Elige el usuario de la agencia");
        adicionar(traducoes, "Digite o e-mail da agencia", "Enter the agency email", "Ingresa el e-mail de la agencia");

        adicionar(traducoes, "Seu proximo intercambio comeca aqui", "Your next exchange starts here", "Tu proximo intercambio empieza aqui");
        adicionar(traducoes, "Descubra programas, destinos e agencias confiaveis para viver sua proxima experiencia internacional.", "Discover programs, destinations, and trusted agencies for your next international experience.", "Descubre programas, destinos y agencias confiables para tu proxima experiencia internacional.");
        adicionar(traducoes, "Buscar destinos, idiomas ou temas do forum", "Search destinations, languages, or forum topics", "Buscar destinos, idiomas o temas del foro");
        adicionar(traducoes, "Seus favoritos", "Your favorites", "Tus favoritos");
        adicionar(traducoes, "Destinos salvos por voce", "Destinations saved by you", "Destinos guardados por ti");
        adicionar(traducoes, "Pacotes populares", "Popular packages", "Paquetes populares");
        adicionar(traducoes, "Veja experiencias e oportunidades oferecidas por agencias", "See experiences and opportunities offered by agencies", "Mira experiencias y oportunidades ofrecidas por agencias");
        adicionar(traducoes, "Forum", "Forum", "Foro");
        adicionar(traducoes, "Veja duvidas, relatos e experiencias reais", "See questions, stories, and real experiences", "Mira dudas, relatos y experiencias reales");
        adicionar(traducoes, "Carregando publicacoes...", "Loading posts...", "Cargando publicaciones...");
        adicionar(traducoes, "Ainda nao existem publicacoes no forum.", "There are no posts in the forum yet.", "Aun no hay publicaciones en el foro.");
        adicionar(traducoes, "Nenhuma publicacao encontrada.", "No post found.", "No se encontro ninguna publicacion.");
        adicionar(traducoes, "Ver todos >", "See all >", "Ver todos >");
        adicionar(traducoes, "Ver todos", "See all", "Ver todos");
        adicionar(traducoes, "Ver mais", "See more", "Ver mas");
        adicionar(traducoes, "Ver menos", "See less", "Ver menos");
        adicionar(traducoes, "Nenhum resultado encontrado", "No results found", "No se encontraron resultados");
        adicionar(traducoes, "Tente buscar por outro destino, curso ou tema do forum", "Try another destination, course, or forum topic", "Intenta buscar otro destino, curso o tema del foro");
        adicionar(traducoes, "Tente buscar por outro pacote, destino, agencia ou tema do forum", "Try another package, destination, agency, or forum topic", "Intenta buscar otro paquete, destino, agencia o tema del foro");
        adicionar(traducoes, "Nenhum favorito encontrado", "No favorite found", "No se encontro ningun favorito");
        adicionar(traducoes, "Abrir suporte", "Open support", "Abrir soporte");
        adicionar(traducoes, "Acessibilidade", "Accessibility", "Accesibilidad");
        adicionar(traducoes, "Ajuste leitura, contraste e intensidade das animacoes", "Adjust reading, contrast, and animation intensity", "Ajusta lectura, contraste e intensidad de las animaciones");
        adicionar(traducoes, "Padrao", "Default", "Predeterminado");
        adicionar(traducoes, "Texto maior e menos movimento", "Larger text and less motion", "Texto mas grande y menos movimiento");
        adicionar(traducoes, "Alto contraste e menos movimento", "High contrast and less motion", "Alto contraste y menos movimiento");
        adicionar(traducoes, "Notificacoes", "Notifications", "Notificaciones");
        adicionar(traducoes, "Todas", "All", "Todas");
        adicionar(traducoes, "Todas as notificacoes comerciais", "All business notifications", "Todas las notificaciones comerciales");
        adicionar(traducoes, "Somente importantes", "Important only", "Solo importantes");
        adicionar(traducoes, "Nenhuma", "None", "Ninguna");
        adicionar(traducoes, "Privacidade e protecao", "Privacy and protection", "Privacidad y proteccion");
        adicionar(traducoes, "Protecao de tela", "Screen protection", "Proteccion de pantalla");
        adicionar(traducoes, "Capturas permitidas", "Screenshots allowed", "Capturas permitidas");
        adicionar(traducoes, "Bloquear capturas", "Block screenshots", "Bloquear capturas");
        adicionar(traducoes, "Bloquear capturas e ocultar e-mail", "Block screenshots and hide email", "Bloquear capturas y ocultar e-mail");
        adicionar(traducoes, "Protecao maxima", "Maximum protection", "Proteccion maxima");

        adicionar(traducoes, "Pacotes de intercambio", "Exchange packages", "Paquetes de intercambio");
        adicionar(traducoes, "Encontre experiencias, cursos e oportunidades oferecidas por agencias", "Find experiences, courses, and opportunities offered by agencies", "Encuentra experiencias, cursos y oportunidades ofrecidas por agencias");
        adicionar(traducoes, "Quer explorar paises e avaliacoes? Ver destinos", "Want to explore countries and reviews? See destinations", "Quieres explorar paises y evaluaciones? Ver destinos");
        adicionar(traducoes, "Buscar pais, cidade, idioma, agencia ou curso", "Search country, city, language, agency, or course", "Buscar pais, ciudad, idioma, agencia o curso");
        adicionar(traducoes, "Abrir filtros", "Open filters", "Abrir filtros");
        adicionar(traducoes, "Pacotes disponiveis", "Available packages", "Paquetes disponibles");
        adicionar(traducoes, "Compare por destino, preco, duracao e avaliacoes", "Compare by destination, price, duration, and reviews", "Compara por destino, precio, duracion y evaluaciones");
        adicionar(traducoes, "Veja oportunidades relacionadas a este destino", "See opportunities related to this destination", "Mira oportunidades relacionadas con este destino");
        adicionar(traducoes, "Carregando pacotes...", "Loading packages...", "Cargando paquetes...");
        adicionar(traducoes, "Nenhum pacote encontrado", "No package found", "No se encontro ningun paquete");
        adicionar(traducoes, "Tente ajustar os filtros ou buscar por outro pais, idioma ou agencia", "Try changing filters or searching another country, language, or agency", "Intenta ajustar los filtros o buscar otro pais, idioma o agencia");
        adicionar(traducoes, "Tente ajustar os filtros ou buscar por outro pais, idioma, cidade ou agencia", "Try changing filters or searching another country, language, city, or agency", "Intenta ajustar los filtros o buscar otro pais, idioma, ciudad o agencia");
        adicionar(traducoes, "Filtrar pacotes", "Filter packages", "Filtrar paquetes");
        adicionar(traducoes, "Refine os resultados por pais, idioma, tipo de programa e ordenacao", "Refine results by country, language, program type, and order", "Refina resultados por pais, idioma, tipo de programa y orden");
        adicionar(traducoes, "Pais", "Country", "Pais");
        adicionar(traducoes, "Cidade", "City", "Ciudad");
        adicionar(traducoes, "Idioma", "Language", "Idioma");
        adicionar(traducoes, "Tipo de programa", "Program type", "Tipo de programa");
        adicionar(traducoes, "Ordenar por", "Sort by", "Ordenar por");
        adicionar(traducoes, "Ordenacao", "Sorting", "Ordenacion");
        adicionar(traducoes, "Limpar", "Clear", "Borrar");
        adicionar(traducoes, "Aplicar", "Apply", "Aplicar");
        adicionar(traducoes, "Filtros", "Filters", "Filtros");
        adicionar(traducoes, "Refine os destinos exibidos", "Refine displayed destinations", "Refina los destinos mostrados");
        adicionar(traducoes, "Continente", "Continent", "Continente");
        adicionar(traducoes, "Mostrar so favoritos", "Show favorites only", "Mostrar solo favoritos");

        adicionar(traducoes, "Perfil do usuario", "User profile", "Perfil del usuario");
        adicionar(traducoes, "Gerencie seu perfil, favoritos e preferencias", "Manage your profile, favorites, and preferences", "Gestiona tu perfil, favoritos y preferencias");
        adicionar(traducoes, "Seu perfil no Mapa do Intercambista", "Your profile on Mapa do Intercambista", "Tu perfil en Mapa do Intercambista");
        adicionar(traducoes, "Nome do usuario", "User name", "Nombre del usuario");
        adicionar(traducoes, "Alterar foto de perfil", "Change profile photo", "Cambiar foto de perfil");
        adicionar(traducoes, "Favoritos", "Favorites", "Favoritos");
        adicionar(traducoes, "Posts", "Posts", "Posts");
        adicionar(traducoes, "Avaliacoes", "Reviews", "Evaluaciones");
        adicionar(traducoes, "Suas conversas", "Your conversations", "Tus conversaciones");
        adicionar(traducoes, "Mensagens e interacoes em breve", "Messages and interactions coming soon", "Mensajes e interacciones proximamente");
        adicionar(traducoes, "Editar perfil", "Edit profile", "Editar perfil");
        adicionar(traducoes, "Atualize seus dados principais", "Update your main details", "Actualiza tus datos principales");
        adicionar(traducoes, "Explorar sem login", "Explore without signing in", "Explorar sin entrar");
        adicionar(traducoes, "Voce pode navegar pelo app normalmente. Para responder publicacoes, curtir, descurtir e favoritar destinos, entre em uma conta.", "You can browse the app normally. To reply to posts, like, dislike, and favorite destinations, sign in.", "Puedes navegar normalmente. Para responder publicaciones, dar like, dislike y guardar destinos, entra en una cuenta.");
        adicionar(traducoes, "Destinos favoritos", "Favorite destinations", "Destinos favoritos");
        adicionar(traducoes, "Seus destinos favoritos aparecerao aqui", "Your favorite destinations will appear here", "Tus destinos favoritos apareceran aqui");
        adicionar(traducoes, "Voce ainda nao salvou nenhum destino. Explore opcoes e monte sua jornada.", "You have not saved any destination yet. Explore options and build your journey.", "Todavia no guardaste ningun destino. Explora opciones y arma tu viaje.");
        adicionar(traducoes, "Pacotes favoritos", "Favorite packages", "Paquetes favoritos");
        adicionar(traducoes, "Voce ainda nao salvou nenhum pacote.", "You have not saved any package yet.", "Todavia no guardaste ningun paquete.");
        adicionar(traducoes, "Configuracoes", "Settings", "Configuracion");
        adicionar(traducoes, "Abrir configuracoes", "Open settings", "Abrir configuracion");
        adicionar(traducoes, "Preferencias, seguranca e suporte", "Preferences, security, and support", "Preferencias, seguridad y soporte");
        adicionar(traducoes, "Sair da conta", "Sign out", "Cerrar sesion");
        adicionar(traducoes, "Perfil da agencia", "Agency profile", "Perfil de la agencia");
        adicionar(traducoes, "Configuracoes da agencia", "Agency settings", "Configuracion de la agencia");
        adicionar(traducoes, "Gerencie os dados comerciais, pacotes e preferencias da agencia", "Manage agency business data, packages, and preferences", "Gestiona datos comerciales, paquetes y preferencias de la agencia");
        adicionar(traducoes, "Conta comercial no Mapa do Intercambista", "Business account on Mapa do Intercambista", "Cuenta comercial en Mapa do Intercambista");
        adicionar(traducoes, "Alterar foto da agencia", "Change agency photo", "Cambiar foto de la agencia");
        adicionar(traducoes, "Painel da agencia", "Agency dashboard", "Panel de la agencia");
        adicionar(traducoes, "Acompanhe seus pacotes e metricas", "Track your packages and metrics", "Sigue tus paquetes y metricas");
        adicionar(traducoes, "Editar agencia", "Edit agency", "Editar agencia");
        adicionar(traducoes, "Atualize nome fantasia, razao social e username", "Update trade name, legal name, and username", "Actualiza nombre comercial, razon social y usuario");
        adicionar(traducoes, "Visitante", "Visitor", "Visitante");
        adicionar(traducoes, "Entre para salvar favoritos, participar do forum e personalizar seu perfil", "Sign in to save favorites, join the forum, and personalize your profile", "Entra para guardar favoritos, participar en el foro y personalizar tu perfil");
        adicionar(traducoes, "Faca login para personalizar seu perfil", "Sign in to personalize your profile", "Inicia sesion para personalizar tu perfil");
        adicionar(traducoes, "Seu espaco no Mapa do Intercambista", "Your space on Mapa do Intercambista", "Tu espacio en Mapa do Intercambista");
        adicionar(traducoes, "Sem conta ativa", "No active account", "Sin cuenta activa");
        adicionar(traducoes, "Conta comercial ativa", "Active business account", "Cuenta comercial activa");
        adicionar(traducoes, "Conta ativa no aplicativo", "Active account in the app", "Cuenta activa en la app");
        adicionar(traducoes, "Seus destinos e pacotes favoritos aparecerao aqui", "Your favorite destinations and packages will appear here", "Tus destinos y paquetes favoritos apareceran aqui");
        adicionar(traducoes, "Voce ainda nao salvou nenhum destino ou pacote. Explore opcoes e monte sua jornada.", "You have not saved any destination or package yet. Explore options and build your journey.", "Todavia no guardaste ningun destino o paquete. Explora opciones y arma tu viaje.");
        adicionar(traducoes, "Nenhum destino salvo ainda.", "No destination saved yet.", "Ningun destino guardado todavia.");
        adicionar(traducoes, "Nenhum pacote salvo ainda.", "No package saved yet.", "Ningun paquete guardado todavia.");

        adicionar(traducoes, "Discussao", "Discussion", "Discusion");
        adicionar(traducoes, "Acompanhe respostas e participe da conversa", "Follow replies and join the conversation", "Sigue respuestas y participa en la conversacion");
        adicionar(traducoes, "Voce", "You", "Tu");
        adicionar(traducoes, "Agencia", "Agency", "Agencia");
        adicionar(traducoes, "Mais opcoes", "More options", "Mas opciones");
        adicionar(traducoes, "Escreva uma resposta para esta conversa", "Write a reply to this conversation", "Escribe una respuesta para esta conversacion");
        adicionar(traducoes, "Responder", "Reply", "Responder");
        adicionar(traducoes, "Respostas da comunidade", "Community replies", "Respuestas de la comunidad");
        adicionar(traducoes, "Ainda nao ha respostas. Seja o primeiro a participar.", "There are no replies yet. Be the first to join.", "Aun no hay respuestas. Se el primero en participar.");
        adicionar(traducoes, "Nova publicacao", "New post", "Nueva publicacion");
        adicionar(traducoes, "Titulo:", "Title:", "Titulo:");
        adicionar(traducoes, "Digite o titulo do post", "Enter the post title", "Escribe el titulo del post");
        adicionar(traducoes, "Compartilhe algo com a comunidade...", "Share something with the community...", "Comparte algo con la comunidad...");
        adicionar(traducoes, "Adicionar imagem", "Add image", "Agregar imagen");
        adicionar(traducoes, "Remover", "Remove", "Eliminar");
        adicionar(traducoes, "Publicar", "Publish", "Publicar");
        adicionar(traducoes, "Nova resposta", "New reply", "Nueva respuesta");
        adicionar(traducoes, "Escreva sua resposta...", "Write your reply...", "Escribe tu respuesta...");
        adicionar(traducoes, "Organizar publicacoes", "Organize posts", "Organizar publicaciones");
        adicionar(traducoes, "Escolha como deseja ordenar os posts da comunidade", "Choose how to sort community posts", "Elige como ordenar los posts de la comunidad");
        adicionar(traducoes, "Mais recentes", "Newest", "Mas recientes");
        adicionar(traducoes, "Mais curtidos", "Most liked", "Mas gustados");
        adicionar(traducoes, "Mais respondidos", "Most replied", "Mas respondidos");
        adicionar(traducoes, "Cancelar", "Cancel", "Cancelar");

        adicionar(traducoes, "Suporte", "Support", "Soporte");
        adicionar(traducoes, "Escolha como deseja receber ajuda", "Choose how you want to get help", "Elige como quieres recibir ayuda");
        adicionar(traducoes, "Falar por e-mail", "Contact by email", "Contactar por e-mail");
        adicionar(traducoes, "Perguntas frequentes", "Frequently asked questions", "Preguntas frecuentes");
        adicionar(traducoes, "Reportar problema", "Report a problem", "Reportar problema");
        adicionar(traducoes, "Termos de uso", "Terms of use", "Terminos de uso");
        adicionar(traducoes, "Condicoes gerais de uso do aplicativo", "General app terms of use", "Condiciones generales de uso de la app");
        adicionar(traducoes, "1. Aceitacao dos termos", "1. Acceptance of terms", "1. Aceptacion de los terminos");
        adicionar(traducoes, "2. Conta do usuario", "2. User account", "2. Cuenta del usuario");
        adicionar(traducoes, "3. Publicacoes e avaliacoes", "3. Posts and reviews", "3. Publicaciones y evaluaciones");
        adicionar(traducoes, "4. Privacidade e seguranca", "4. Privacy and security", "4. Privacidad y seguridad");
        adicionar(traducoes, "5. Alteracoes futuras", "5. Future changes", "5. Cambios futuros");

        adicionar(traducoes, "Perfil da agencia", "Agency profile", "Perfil de la agencia");
        adicionar(traducoes, "Agencia parceira", "Partner agency", "Agencia asociada");
        adicionar(traducoes, "E-mail nao informado", "Email not provided", "E-mail no informado");
        adicionar(traducoes, "Pacotes ativos", "Active packages", "Paquetes activos");
        adicionar(traducoes, "Avaliacao media", "Average rating", "Evaluacion media");
        adicionar(traducoes, "Pacotes da agencia", "Agency packages", "Paquetes de la agencia");
        adicionar(traducoes, "Carregando pacotes da agencia...", "Loading agency packages...", "Cargando paquetes de la agencia...");
        adicionar(traducoes, "Ver todos os pacotes", "See all packages", "Ver todos los paquetes");
        adicionar(traducoes, "Dashboard", "Dashboard", "Panel");
        adicionar(traducoes, "Acompanhe o desempenho dos seus pacotes", "Track your package performance", "Sigue el rendimiento de tus paquetes");
        adicionar(traducoes, "Visualizacoes", "Views", "Visualizaciones");
        adicionar(traducoes, "Visualizacoes por pacote", "Views by package", "Visualizaciones por paquete");
        adicionar(traducoes, "Status dos pacotes", "Package status", "Estado de los paquetes");
        adicionar(traducoes, "Engajamento por pacote", "Engagement by package", "Interaccion por paquete");
        adicionar(traducoes, "Top pacotes", "Top packages", "Top paquetes");
        adicionar(traducoes, "Criar novo pacote", "Create new package", "Crear nuevo paquete");
        adicionar(traducoes, "Informacoes principais", "Main information", "Informacion principal");
        adicionar(traducoes, "Titulo do pacote", "Package title", "Titulo del paquete");
        adicionar(traducoes, "Imagem do pacote", "Package image", "Imagen del paquete");
        adicionar(traducoes, "Escolher foto do pacote", "Choose package photo", "Elegir foto del paquete");
        adicionar(traducoes, "Remover foto selecionada", "Remove selected photo", "Eliminar foto seleccionada");
        adicionar(traducoes, "Duracao", "Duration", "Duracion");
        adicionar(traducoes, "Preco", "Price", "Precio");
        adicionar(traducoes, "Descricao", "Description", "Descripcion");
        adicionar(traducoes, "Criar pacote", "Create package", "Crear paquete");

        adicionar(traducoes, "Sua nota", "Your rating", "Tu nota");
        adicionar(traducoes, "Comentario", "Comment", "Comentario");
        adicionar(traducoes, "Usuario", "User", "Usuario");
        adicionar(traducoes, "Sem titulo", "Untitled", "Sin titulo");
        adicionar(traducoes, "Destino internacional", "International destination", "Destino internacional");
        adicionar(traducoes, "Remover dos favoritos", "Remove from favorites", "Eliminar de favoritos");
        adicionar(traducoes, "Adicionar aos favoritos", "Add to favorites", "Agregar a favoritos");
        adicionar(traducoes, "Remover pacote dos favoritos", "Remove package from favorites", "Eliminar paquete de favoritos");
        adicionar(traducoes, "Pacote de intercambio", "Exchange package", "Paquete de intercambio");
        adicionar(traducoes, "Duracao nao informada", "Duration not provided", "Duracion no informada");
        adicionar(traducoes, "Preco sob consulta", "Price on request", "Precio a consultar");
        adicionar(traducoes, "Digite sua resposta", "Enter your reply", "Escribe tu respuesta");
        adicionar(traducoes, "Responder comentario", "Reply to comment", "Responder comentario");
        adicionar(traducoes, "Conte como foi sua experiencia...", "Tell us about your experience...", "Cuenta como fue tu experiencia...");
        adicionar(traducoes, "Conte como foi sua experiencia com este pacote", "Tell us about your experience with this package", "Cuenta como fue tu experiencia con este paquete");
        adicionar(traducoes, "A partir de", "Starting at", "Desde");
        adicionar(traducoes, "A partir de:", "Starting at:", "Desde:");
        adicionar(traducoes, "Ativo", "Active", "Activo");
        adicionar(traducoes, "Indisponivel", "Unavailable", "No disponible");
        adicionar(traducoes, "Seu pacote", "Your package", "Tu paquete");
        adicionar(traducoes, "Disponivel para intercambistas", "Available for exchange students", "Disponible para intercambistas");
        adicionar(traducoes, "Pacote indisponivel", "Package unavailable", "Paquete no disponible");
        adicionar(traducoes, "Tenho interesse", "I am interested", "Me interesa");
        adicionar(traducoes, "Pacote salvo", "Package saved", "Paquete guardado");
        adicionar(traducoes, "Salvar pacote", "Save package", "Guardar paquete");
        adicionar(traducoes, "Imagem do destino", "Destination image", "Imagen del destino");
        adicionar(traducoes, "Imagem do pacote", "Package image", "Imagen del paquete");
        adicionar(traducoes, "Adicionar pacote aos favoritos", "Add package to favorites", "Agregar paquete a favoritos");
        adicionar(traducoes, "Logo do aplicativo", "App logo", "Logo de la app");
        adicionar(traducoes, "Foto de perfil", "Profile photo", "Foto de perfil");
        adicionar(traducoes, "Foto da agencia", "Agency photo", "Foto de la agencia");
        adicionar(traducoes, "Mapa do Intercambista", "Mapa do Intercambista", "Mapa do Intercambista");

        return traducoes;
    }

    private static void adicionar(Map<String, String[]> traducoes, String pt, String en, String es) {
        traducoes.put(normalizarChave(pt), new String[]{en, es});
    }

    private static String normalizarChave(String texto) {
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    private static void aplicarEscalaTexto(View view, float escala) {
        if (view == null) {
            return;
        }

        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            Object tag = textView.getTag(R.id.tag_original_text_size_px);
            float tamanhoOriginalPx;

            if (tag instanceof Float) {
                tamanhoOriginalPx = (Float) tag;
            } else {
                tamanhoOriginalPx = textView.getTextSize();
                textView.setTag(R.id.tag_original_text_size_px, tamanhoOriginalPx);
            }

            textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, tamanhoOriginalPx * escala);
        }

        if (!(view instanceof ViewGroup)) {
            return;
        }

        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            aplicarEscalaTexto(group.getChildAt(i), escala);
        }
    }

    private static void aplicarContrasteTexto(View view, boolean altoContraste) {
        if (view == null) {
            return;
        }

        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            Object tag = textView.getTag(R.id.tag_original_text_color);

            if (altoContraste) {
                if (!(tag instanceof Integer)) {
                    textView.setTag(R.id.tag_original_text_color, textView.getCurrentTextColor());
                }
                int corOriginal = tag instanceof Integer
                        ? (Integer) tag
                        : textView.getCurrentTextColor();
                textView.setTextColor(corClara(corOriginal) ? Color.WHITE : Color.BLACK);
            } else if (tag instanceof Integer) {
                textView.setTextColor((Integer) tag);
            }
        }

        if (!(view instanceof ViewGroup)) {
            return;
        }

        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            aplicarContrasteTexto(group.getChildAt(i), altoContraste);
        }
    }

    private static boolean corClara(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return (r * 299 + g * 587 + b * 114) / 1000 > 180;
    }
}
