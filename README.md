# 🌍 Mapa do Intercambista

O **Mapa do Intercambista** é um aplicativo mobile Android desenvolvido para conectar **intercambistas** e **agências de intercâmbio** em uma única plataforma.

A proposta do projeto é facilitar a busca por pacotes de intercâmbio, permitir que agências divulguem suas oportunidades, reunir avaliações reais de destinos e criar uma comunidade onde usuários possam compartilhar dúvidas, relatos e experiências.

O projeto está sendo desenvolvido em **Java**, utilizando **Android Studio**, com foco em experiência do usuário, organização de código, segurança, desempenho e escalabilidade.

---

## 📱 Sobre o Aplicativo

O aplicativo possui funcionalidades voltadas tanto para intercambistas quanto para agências de intercâmbio.

Atualmente, o sistema trabalha com três perfis principais:

- **Visitante:** pode navegar pelo aplicativo e visualizar conteúdos públicos.
- **Intercambista:** pode interagir com pacotes, destinos, avaliações, favoritos e fórum.
- **Agência:** pode gerenciar pacotes, acompanhar métricas e administrar suas oportunidades.

---

## 🚀 Funcionalidades

### 🏠 Home

- Tela inicial com banners e atalhos principais.
- Busca integrada.
- Exibição de pacotes populares.
- Prévia de publicações do fórum.
- Acesso ao chatbot/suporte.
- Navegação inferior entre as principais áreas do app.

---

### 🌎 Pacotes de Intercâmbio

- Listagem de pacotes de intercâmbio.
- Busca por informações relevantes, como destino, idioma, cidade, agência ou tipo de programa.
- Filtros para facilitar a navegação.
- Tela de detalhe do pacote.
- Exibição de preço, duração, idioma, tipo de programa, agência responsável e avaliações.
- Registro de interesse em pacotes por usuários logados.
- Avaliação de pacotes por intercambistas.
- Relacionamento entre pacotes e destinos.

---

### 🗺️ Destinos

- Tela de exploração de destinos.
- Busca e filtros por país, idioma, continente e outros critérios.
- Tela de detalhe do destino.
- Informações como país, idioma, moeda e descrição.
- Sistema de avaliações de destinos.
- Favoritos para usuários logados.
- Exibição de pacotes relacionados a cada destino.

---

### 🏢 Área da Agência

- Cadastro e login de agência.
- Home exclusiva para agências.
- Painel com informações sobre os pacotes da agência.
- Criação de novos pacotes.
- Edição de pacotes existentes.
- Ativação e desativação de pacotes.
- Exclusão de pacotes.
- Tela de gerenciamento com busca e filtros.
- Dashboard com indicadores de desempenho.
- Controle para que agências gerenciem apenas seus próprios pacotes.

---

### 💬 Fórum

- Publicações em formato de comunidade.
- Criação de posts por usuários logados.
- Respostas em publicações.
- Interações com curtidas e descurtidas.
- Ordenação de conteúdos.
- Visualização pública para visitantes.
- Restrições de interação para usuários não autenticados.

---

### 👤 Conta e Perfil

- Cadastro e login de intercambistas.
- Cadastro e login de agências.
- Separação entre conta de usuário comum e conta de agência.
- Tela de conta com informações do perfil.
- Logout.
- Configurações, suporte e termos de uso.

---

### 🤖 Chatbot

- Tela de chatbot/suporte dentro do aplicativo.
- Interface de conversa.
- Preparado para integração futura com serviços externos de chatbot.

---

## 🔐 Segurança e Boas Práticas

O projeto aplica boas práticas de segurança e validação, incluindo:

- Controle de sessão por tipo de conta.
- Separação entre visitante, intercambista e agência.
- Autenticação via token nas integrações com API.
- Tratamento de expiração de sessão.
- Validação de formulários.
- Limites de caracteres em campos de entrada.
- Sanitização de entradas do usuário.
- Regras de permissão para ações de agência.
- Restrições para visitantes em ações que exigem autenticação.
- Preparação para uso de HTTPS em ambiente de produção.
- Redução de exposição de dados sensíveis em logs e configurações.

> Observação: recursos de autenticação, persistência e segurança devem ser revisados e reforçados continuamente antes de qualquer uso em ambiente de produção.

---

## 🎨 UX/UI e Design

O aplicativo foi desenvolvido com foco em uma experiência moderna e intuitiva:

- Interface mobile-first.
- Identidade visual própria.
- Cards arredondados.
- Menu inferior para navegação principal.
- Telas separadas por contexto de uso.
- Feedback visual em botões e interações.
- Estados vazios personalizados.
- Carregamentos visuais com skeleton/shimmer.
- Fluxos específicos para intercambistas, visitantes e agências.
- Ajustes contínuos para melhorar acessibilidade, usabilidade e experiência em dispositivos reais.

---

## 🛠️ Tecnologias Utilizadas

- **Java**
- **Android Studio**
- **Android SDK**
- **Material Components**
- **RecyclerView**
- **ViewPager2**
- **CardView**
- **ConstraintLayout**
- **Retrofit**
- **OkHttp**
- **Gson**
- **SharedPreferences**
- **Glide**
- **ShimmerFrameLayout**

---

## 🌐 Integração com API

O aplicativo possui integração inicial com backend para autenticação e gerenciamento de contas.

A URL da API é configurada de acordo com o ambiente de execução, separando desenvolvimento e produção.

Atualmente, a integração contempla recursos como:

- Login de usuário.
- Cadastro de intercambista.
- Cadastro de agência.
- Login de agência.
- Consulta de perfis.
- Atualização de dados de conta.
- Exclusão de conta de agência.

Novas integrações estão previstas para pacotes, avaliações, métricas, notificações e demais funcionalidades dinâmicas.

---

## 📁 Estrutura Geral do Projeto

O projeto está organizado em camadas e pacotes para facilitar manutenção e evolução.

Estrutura simplificada:

```text
app/
 └── src/
      └── main/
           ├── java/
           │    └── com.example.mapadointercambista/
           │         ├── activity/
           │         ├── adapter/
           │         ├── dto/
           │         ├── model/
           │         ├── navigation/
           │         ├── network/
           │         ├── ui/
           │         └── util/
           │
           ├── res/
           │    ├── drawable/
           │    ├── layout/
           │    ├── menu/
           │    ├── mipmap/
           │    ├── values/
           │    └── xml/
           │
           └── AndroidManifest.xml
````

---

## 📌 Principais Telas

### Usuário / Intercambista

* Splash
* Escolha de acesso
* Login
* Cadastro
* Home
* Pacotes
* Detalhe do pacote
* Destinos
* Detalhe do destino
* Fórum
* Publicação e respostas
* Perfil / Conta
* Configurações
* Suporte
* Termos de uso
* Chatbot

### Agência

* Login de agência
* Cadastro de agência
* Home da agência
* Gerenciar pacotes
* Criar pacote
* Editar pacote
* Dashboard da agência

---

## 🧠 Regras de Negócio

### Visitantes

Visitantes podem:

* visualizar a Home;
* visualizar pacotes;
* visualizar destinos;
* visualizar fórum;
* acessar detalhes públicos.

Visitantes não podem:

* publicar no fórum;
* responder publicações;
* curtir ou descurtir conteúdos;
* favoritar destinos;
* avaliar pacotes ou destinos;
* demonstrar interesse em pacotes.

---

### Intercambistas

Intercambistas podem:

* acessar funcionalidades públicas;
* favoritar destinos;
* avaliar destinos;
* avaliar pacotes;
* demonstrar interesse em pacotes;
* publicar no fórum;
* responder publicações;
* curtir e descurtir conteúdos.

---

### Agências

Agências podem:

* acessar uma área exclusiva;
* criar pacotes;
* editar seus próprios pacotes;
* ativar ou desativar seus próprios pacotes;
* excluir seus próprios pacotes;
* visualizar métricas no dashboard;
* acompanhar avaliações e visualizações.

Agências não podem:

* avaliar pacotes como intercambistas;
* demonstrar interesse em seus próprios pacotes;
* editar pacotes pertencentes a outras agências.

---

## 🧪 Armazenamento Local

Durante o desenvolvimento, algumas funcionalidades utilizam persistência local para permitir testes e demonstrações sem depender de todos os endpoints finais da API.

O armazenamento local é utilizado para recursos como:

* sessão;
* dados de demonstração;
* favoritos;
* fórum;
* destinos;
* pacotes;
* avaliações;
* métricas locais.

Essa abordagem permite validar fluxos do aplicativo enquanto a integração completa com backend ainda está em evolução.

---

## 🧭 Navegação

A navegação principal utiliza menu inferior com quatro áreas:

```text
Home | Fórum | Pacotes | Perfil
```

O fluxo inicial considera o tipo de conta autenticada:

* visitante ou intercambista → Home principal;
* agência autenticada → Home da agência.

---

## 🧩 Funcionalidades Planejadas

Funcionalidades previstas ou em evolução:

* Integração completa dos pacotes com API.
* Upload de imagens para pacotes.
* Perfil público de agência.
* Chat entre intercambista e agência.
* Notificações.
* Recuperação de senha.
* Dashboard com gráficos visuais.
* Métricas vindas diretamente do backend.
* Integração definitiva com chatbot externo.
* Melhorias no comportamento do teclado virtual.
* Filtros avançados de pacotes.
* Recomendações personalizadas.
* Área de documentação e tutoriais.
* Integração com mapas.
* Publicação da API em ambiente seguro com HTTPS.

---

## 📦 Como Executar o Projeto

### Pré-requisitos

* Android Studio instalado.
* JDK compatível com o projeto.
* Emulador Android ou dispositivo físico.
* Gradle configurado pelo Android Studio.
* Backend configurado, caso deseje testar funcionalidades integradas à API.

### Passos

1. Clone o repositório:

```bash
git clone URL_DO_REPOSITORIO
```

2. Abra o projeto no Android Studio.

3. Aguarde a sincronização do Gradle.

4. Configure o ambiente de execução conforme necessário.

5. Execute o app em um emulador ou dispositivo físico.

---

## 🔗 Versão Web

Existe também uma versão web/protótipo do projeto:

[https://github.com/PabloIsSpring/Mapa-Do-Intercambista-One](https://github.com/PabloIsSpring/Mapa-Do-Intercambista-One)

---

## 👨‍💻 Desenvolvedores

Projeto desenvolvido por:

* Leonardo Toshiyuki
* Matheus Massavi
* Marcos Eufrásio
* Nicolas Beloto
* Pablo Emanuel
* William Oliveira

---

## 📌 Status do Projeto

🚧 **Em desenvolvimento**

O projeto está em evolução contínua, com novas funcionalidades sendo implementadas, testadas e refinadas em etapas.

---

## 🎓 Finalidade

Este projeto está sendo desenvolvido para fins **educacionais e acadêmicos**, com o objetivo de aplicar conceitos de desenvolvimento mobile, integração com API, experiência do usuário, segurança e arquitetura de software.

---

## 📄 Licença

Este projeto está sendo desenvolvido para fins educacionais e acadêmicos.

```
```
