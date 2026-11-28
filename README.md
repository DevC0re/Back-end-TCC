<div align="center">

# 🏥 MedUp — Back-end

**API REST para uma plataforma de informações e avaliações de unidades de saúde.**

Projeto de Trabalho de Conclusão de Curso (TCC) da equipe **DevCore**.

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-222222?logo=jsonwebtokens)
![Azure Blob](https://img.shields.io/badge/Imagens-Azure%20Blob-0078D4?logo=microsoftazure&logoColor=white)

</div>

## Sumário

1. [Sobre o projeto](#-sobre-o-projeto)
2. [Funcionalidades](#-funcionalidades)
3. [Tecnologias](#️-tecnologias)
4. [Arquitetura e estrutura de pastas](#-arquitetura-e-estrutura-de-pastas)
5. [Pré-requisitos](#️-pré-requisitos)
6. [Configuração (variáveis de ambiente)](#-configuração-variáveis-de-ambiente)
7. [Como executar](#-como-executar)
8. [Autenticação e autorização](#-autenticação-e-autorização)
9. [Referência da API](#-referência-da-api)
10. [Modelo de dados](#️-modelo-de-dados)
11. [Serviços externos](#️-serviços-externos)
12. [Testes](#-testes)
13. [Tratamento de erros](#-tratamento-de-erros)
14. [Solução de problemas](#-solução-de-problemas)
15. [Limitações conhecidas](#️-limitações-conhecidas)
16. [Documentos complementares](#-documentos-complementares)
17. [Equipe](#-equipe)

---

## 📖 Sobre o projeto

O **MedUp** facilita o acesso a informações sobre hospitais e outras unidades de saúde, reunindo dados e avaliações que ajudam as pessoas a tomar decisões mais informadas sobre atendimento médico.

Este repositório contém o **back-end**: uma API REST responsável por autenticação, persistência e gerenciamento dos dados consumidos pelo aplicativo mobile (Expo / React Native).

> **Importante:** avaliações e informações publicadas por usuários não devem ser interpretadas como confirmação oficial de disponibilidade ou de qualidade dos serviços de saúde.

## ✨ Funcionalidades

| Área | O que a API oferece |
| --- | --- |
| **Contas** | Cadastro com confirmação por e-mail, login com e-mail e senha, login com conta Google, consulta, edição de nome, exclusão |
| **Recuperação de senha** | Código de 6 dígitos por e-mail, token temporário de uso único, revogação das sessões antigas |
| **Foto de perfil** | Envio e remoção (JPEG/PNG até 5 MB) com armazenamento no Azure Blob Storage |
| **Hospitais** | Cadastro (ADMIN), listagem, consulta, exclusão (ADMIN) e endereço estruturado |
| **Especialidades** | Cadastro (ADMIN), listagem e consulta |
| **Avaliações por especialidade** | Nota de 1 a 5 por especialidade de cada hospital |
| **Comentários** | Avaliação geral e notas de atendimento, estrutura, limpeza e organização; até 3 fotos por comentário |
| **Convênios** | CRUD (escrita restrita a ADMIN) |
| **Preferências do usuário** | Hospitais favoritos e convênio padrão |
| **Endereços do usuário** | CRUD com endereço principal |
| **Segurança** | JWT com revogação por versão de sessão, papéis `USER` e `ADMIN`, limite de tentativas nos códigos |
| **Documentação interativa** | Swagger UI e especificação OpenAPI |

## 🛠️ Tecnologias

| Tecnologia | Versão | Uso |
| --- | --- | --- |
| Java | 25 | Linguagem (definida em `java.version` no `pom.xml`) |
| Spring Boot | 4.1.1 | Base da aplicação |
| Spring Web MVC | — | Endpoints REST |
| Spring Data JPA / Hibernate | — | Persistência |
| Spring Security | — | Autenticação e autorização |
| Spring Validation (Jakarta) | — | Validação das entradas |
| Spring Mail | — | Envio de códigos por e-mail (SMTP) |
| Spring Actuator | — | Endpoints de monitoramento (exigem autenticação) |
| MySQL + `mysql-connector-j` | 8 | Banco de dados relacional |
| JJWT | 0.11.5 | Geração e validação de JWT (HS256) |
| BCrypt | — | Hash de senhas |
| `google-api-client` | 2.7.2 | Validação do ID token do Google |
| `azure-storage-blob` | 12.30.0 | Armazenamento de imagens |
| Springdoc OpenAPI | 2.8.3 | Swagger UI e `/v3/api-docs` |
| Lombok | — | Redução de código repetitivo |
| Maven Wrapper | — | Build sem instalar o Maven |

## 📁 Arquitetura e estrutura de pastas

A aplicação segue a separação clássica em camadas:

```text
Cliente (app mobile) ──HTTP──▶ Controller ──▶ Service ──▶ Repository ──▶ MySQL
                                   │             │
                                   │             ├──▶ EmailService ──▶ SMTP
                                   │             ├──▶ ImageStorageService ──▶ Azure Blob
                                   │             └──▶ GoogleAuthService ──▶ Google (validação do ID token)
                                   └── DTOs de entrada/saída (validação com Jakarta Validation)
```

```text
.
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
├── README-INTEGRACAO.md          # histórico da primeira integração mobile + API
├── README-INTEGRACAO-V2.md       # imagens, recuperação de senha e login Google
└── src
    ├── main
    │   ├── java/com/devcore/medup
    │   │   ├── MedupApplication.java
    │   │   ├── config/           # SecurityConfig, JwtFilter, CorsConfig, OpenApiConfig
    │   │   ├── controllers/      # endpoints REST (um por recurso)
    │   │   ├── dtos/
    │   │   │   ├── request/      # objetos de entrada (com validações)
    │   │   │   └── reponse/      # objetos de saída (nome atual do pacote)
    │   │   ├── entities/         # entidades JPA
    │   │   ├── enums/            # Roles, AssessmentEnum, StatusEnum
    │   │   ├── repositories/     # interfaces Spring Data JPA
    │   │   └── services/         # regras de negócio e integrações
    │   └── resources
    │       ├── application.properties
    │       └── db/manual/medup-pendencias.sql   # migração manual de referência
    └── test/java/com/devcore/medup               # testes de unidade
```

### Principais classes

| Classe | Responsabilidade |
| --- | --- |
| `SecurityConfig` | Regras de acesso por rota, CORS, sessão stateless, filtro JWT |
| `JwtFilter` | Lê o `Authorization: Bearer`, valida o token e confere a versão da sessão no banco |
| `JwtService` | Gera e valida JWT (claims `sub`, `id`, `sv`) |
| `UserService` | Cadastro, perfil, nome, exclusão de contas |
| `EmailVerificationService` | Código de confirmação de e-mail (SHA-256, 10 min, 5 tentativas) |
| `PasswordResetService` | Recuperação de senha (HMAC-SHA256, 10 min, 5 tentativas) |
| `GoogleAuthService` | Valida o ID token do Google e cria/identifica a conta |
| `ImageStorageService` | Valida imagens, envia ao Azure Blob e gera URLs de leitura (SAS de 1 h) |
| `EnderecoService` | Endereços de usuários e de hospitais |
| `CommentsService` / `CommentPhotoService` | Comentários, autoria, exclusão e fotos |

## ⚙️ Pré-requisitos

- **JDK 25** (o `pom.xml` exige essa versão).
- **MySQL 8** acessível, local ou na nuvem.
- Conta **SMTP** (por exemplo, Gmail com senha de aplicativo) para os códigos por e-mail.
- Para fotos: uma **Azure Storage Account** com um container privado.
- Para login com Google: um **Client ID do tipo "Web"** no Google Cloud Console.
- **Git**. O Maven não precisa ser instalado (há Maven Wrapper).

## 🔧 Configuração (variáveis de ambiente)

O arquivo `src/main/resources/application.properties` lê tudo de variáveis de ambiente. **Nunca versione credenciais.**

| Variável | Obrigatória | Descrição | Padrão |
| --- | --- | --- | --- |
| `DB_URL` | Sim | URL JDBC do MySQL, por exemplo `jdbc:mysql://localhost:3306/medup` | Há um valor padrão apontando para um banco remoto; **defina sempre explicitamente** |
| `DB_USERNAME` | Sim | Usuário do banco | vazio |
| `DB_PASSWORD` | Sim | Senha do banco | vazio |
| `JWT_SECRET` | Sim | Segredo de assinatura do JWT. O JJWT 0.11.5 espera uma chave em **Base64** com 32 bytes ou mais (`openssl rand -base64 32`) | vazio |
| `JWT_TTL_SECONDS` | Não | Validade do JWT em segundos | `86400` (24 h) |
| `MAIL_HOST` | Não | Servidor SMTP | `smtp.gmail.com` |
| `MAIL_PORT` | Não | Porta SMTP (SSL) | `465` |
| `MAIL_USERNAME` | Sim | Remetente dos e-mails | vazio |
| `MAIL_PASSWORD` | Sim | Senha de aplicativo / credencial SMTP | vazio |
| `PASSWORD_RESET_SECRET` | Sim, para recuperação de senha | Segredo do HMAC dos códigos, **mínimo de 32 caracteres** e diferente do `JWT_SECRET` (`openssl rand -hex 32`) | vazio |
| `AZURE_STORAGE_CONNECTION_STRING` | Sim, para fotos | String de conexão da Storage Account (fica só no servidor) | vazio |
| `AZURE_STORAGE_CONTAINER` | Não | Nome do container privado | `medup-images` |
| `GOOGLE_WEB_CLIENT_ID` | Sim, para login Google | Client ID do tipo Web (`...apps.googleusercontent.com`) | vazio |

Além disso, `application.properties` define:

- `spring.jpa.hibernate.ddl-auto=update` e `spring.jpa.show-sql=true`;
- upload máximo de **5 MB** por arquivo e **6 MB** por requisição multipart.

Exemplo em **PowerShell (Windows)**:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/medup"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "sua_senha"
$env:JWT_SECRET = "gere-com-openssl-rand-base64-32"
$env:MAIL_USERNAME = "seu-email@gmail.com"
$env:MAIL_PASSWORD = "sua-senha-de-aplicativo"
$env:PASSWORD_RESET_SECRET = "gere-com-openssl-rand-hex-32"
$env:AZURE_STORAGE_CONNECTION_STRING = "<string de conexão>"
$env:GOOGLE_WEB_CLIENT_ID = "<id>.apps.googleusercontent.com"
```

Exemplo em **Linux/macOS**:

```bash
export DB_URL='jdbc:mysql://localhost:3306/medup'
export DB_USERNAME='root'
export DB_PASSWORD='sua_senha'
export JWT_SECRET="$(openssl rand -base64 32)"
export PASSWORD_RESET_SECRET="$(openssl rand -hex 32)"
export MAIL_USERNAME='seu-email@gmail.com'
export MAIL_PASSWORD='sua-senha-de-aplicativo'
```

> No IntelliJ, defina as mesmas variáveis em **Run > Edit Configurations > Environment variables**.

## 🚀 Como executar

```bash
# 1. Clonar
git clone https://github.com/DevC0re/Back-end-TCC.git
cd Back-end-TCC

# 2. Criar o banco (MySQL)
#    CREATE DATABASE medup CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 3. Definir as variáveis de ambiente (seção anterior) e iniciar
./mvnw spring-boot:run        # Linux/macOS
.\mvnw.cmd spring-boot:run    # Windows
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html` (use **Authorize** para informar o token)
- OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

Com `ddl-auto=update`, o Hibernate cria e ajusta as tabelas, mas **não popula hospitais, especialidades ou convênios**: esses dados são cadastrados por um usuário `ADMIN` pela API.

> **Primeiro administrador:** não há rota para criar `ADMIN`. Cadastre e confirme uma conta normal e altere a coluna `roles` para `ADMIN` diretamente no banco: `UPDATE user_entity SET roles = 'ADMIN' WHERE email = '...';`

Para gerar o artefato:

```bash
./mvnw clean package    # o JAR fica em target/
```

## 🔐 Autenticação e autorização

### Visão geral

- A API é **stateless**: cada requisição protegida envia `Authorization: Bearer <JWT>`.
- O token é um **JWT HS256** com as claims `sub` (e-mail), `id` (UUID do usuário), `sv` (versão da sessão), `iat` e `exp`.
- A cada requisição, o `JwtFilter` confere no banco se a conta existe, está **ativa** e se a claim `sv` é igual à `sessionVersion` do usuário. Ao redefinir a senha, a versão aumenta e **todos os tokens antigos deixam de valer**.
- As respostas de `POST /login` e `POST /api/auth/google` são **a string do token**, não um objeto JSON.

### Cadastro com confirmação por e-mail

```text
POST /usuario            → conta criada INATIVA e código de 6 dígitos enviado por e-mail
POST /api/auth/confirmar → com e-mail + código, a conta é ativada
POST /login              → e-mail + senha devolvem o JWT
```

Regras do código de confirmação:

- 6 dígitos, guardado como **hash SHA-256**, válido por **10 minutos** e de uso único;
- no máximo **5 tentativas incorretas** (depois, HTTP 429; é preciso pedir outro código);
- `POST /api/auth/reenviar` respeita **1 envio por minuto** e responde sempre igual, exista ou não o e-mail;
- o envio de e-mail é **síncrono**: se o SMTP falhar, o cadastro é desfeito (HTTP 503).

### Login com conta Google

```text
App (Google Sign-In) → ID token → POST /api/auth/google {"idToken": "..."} → JWT da MedUp
```

- O servidor valida **assinatura, emissor, público (audience = `GOOGLE_WEB_CLIENT_ID`), validade e `email_verified`**.
- A conta é identificada pelo campo `sub` do Google (coluna `google_id`).
- Se não existir, uma conta `USER` **já ativa** é criada, com senha aleatória (o login por senha só passa a existir se o usuário usar "Esqueci minha senha").
- Se já existir uma conta cadastrada com o mesmo e-mail por senha, a API responde **409** e **não vincula** automaticamente; o usuário deve entrar com e-mail e senha.
- No cliente, use o mesmo **Client ID Web** do servidor. Passo a passo do Google Cloud Console (Android): [README-INTEGRACAO-V2.md](README-INTEGRACAO-V2.md).

### Recuperação de senha

```text
POST /api/auth/esqueci-senha    {"email"}                      → envia código (resposta genérica)
POST /api/auth/validar-codigo   {"email","codigo"}             → {"resetToken": "..."}
POST /api/auth/redefinir-senha  {"resetToken","novaSenha"}     → senha trocada e sessões antigas revogadas
```

- Código de 6 dígitos (**HMAC-SHA256**), válido por 10 minutos, 5 tentativas, 1 pedido por minuto por conta.
- O `resetToken` é aleatório, de **uso único** e válido por 10 minutos.
- A resposta não revela se a conta existe.

### Papéis e regras de acesso

| Acesso | Rotas |
| --- | --- |
| **Público** | `POST /usuario`, `POST /login`, `POST /api/auth/{confirmar, reenviar, esqueci-senha, validar-codigo, redefinir-senha, google}`, Swagger e `/v3/api-docs` |
| **ADMIN** | `GET /usuario`, `GET /usuario/admin`, `POST /hospitais`, `POST /convenio`, `POST /especialidades`, `PUT /hospitais/**`, `PUT /convenio/**`, `DELETE /hospitais/**`, `DELETE /convenio/**` |
| **Autenticado** (`USER` ou `ADMIN`) | Todas as demais rotas, incluindo as de leitura (`GET /hospitais`, `GET /convenio`, etc.) |

Regras adicionais dentro dos serviços:

- `GET/PUT/DELETE /usuario/{id}`: apenas o **próprio usuário** ou um `ADMIN` (senão, 403).
- `DELETE /comments/{id}`: apenas o **autor** ou um `ADMIN`.
- Fotos de comentário: só o **autor** envia; **autor ou ADMIN** removem.
- `POST /comments`: o autor vem do JWT; se `usersId` for enviado, precisa ser o do próprio usuário (senão, 403).
- Endereços e preferências em `/usuario/me/**` sempre pertencem ao usuário do token.

## 📡 Referência da API

Legenda de acesso: 🌐 público · 🔒 autenticado · 👑 ADMIN. Os identificadores `{id}` são **UUID**. A documentação completa dos schemas está no Swagger.

### Autenticação (`/login`, `/api/auth`)

| Método | Rota | Acesso | Corpo | Resposta | Erros |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/login` | 🌐 | `{email, senha}` | `200` JWT (texto) | `401` credenciais inválidas ou conta inativa |
| `POST` | `/api/auth/confirmar` | 🌐 | `{email, codigo}` | `200` mensagem | `400` inválido, `410` expirado, `429` tentativas esgotadas |
| `POST` | `/api/auth/reenviar` | 🌐 | `{email}` | `200` mensagem genérica | — |
| `POST` | `/api/auth/esqueci-senha` | 🌐 | `{email}` | `200` mensagem genérica | `503` recuperação não configurada |
| `POST` | `/api/auth/validar-codigo` | 🌐 | `{email, codigo}` | `200` `{resetToken}` | `400` inválido ou expirado |
| `POST` | `/api/auth/redefinir-senha` | 🌐 | `{resetToken, novaSenha}` | `200` mensagem | `400` inválido ou expirado |
| `POST` | `/api/auth/google` | 🌐 | `{idToken}` | `200` JWT (texto) | `401` token inválido, `403` conta inativa, `409` e-mail já cadastrado, `503` Google não configurado |

### Usuários (`/usuario`)

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/usuario` | 🌐 | Cadastra usuário (`201`). `409` se o e-mail já existe |
| `GET` | `/usuario` | 👑 | Lista usuários |
| `GET` | `/usuario/admin` | 👑 | Verifica acesso administrativo |
| `GET` | `/usuario/{id}` | 🔒 | Perfil (próprio usuário ou ADMIN) |
| `PUT` | `/usuario/{id}` | 🔒 | Atualiza o **nome**; exige a senha atual no campo `password` (não redefine senha) |
| `DELETE` | `/usuario/{id}` | 🔒 | Exclui a conta (próprio usuário ou ADMIN) |
| `PATCH` | `/usuario/me/nome` | 🔒 | `{name}` altera apenas o nome (até 255 caracteres) |
| `PUT` | `/usuario/me/foto` | 🔒 | `multipart/form-data` com `file` (JPEG ou PNG, até 5 MB e 20 megapixels) |
| `DELETE` | `/usuario/me/foto` | 🔒 | Remove a foto |

`UserRequestDTO`: `name` (obrigatório), `email` (obrigatório, válido), `cpf` (opcional, validado), `password` (8 a 16 caracteres).
O perfil devolvido contém apenas `id`, `name`, `email`, `cpf`, `roles` e `photo` (URL com SAS válida por 1 hora).

### Preferências do usuário (`/usuario/me`)

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/usuario/me/preferencias` | `{favoritos: [uuid], convenioId: uuid\|null}` |
| `PUT` | `/usuario/me/favoritos/{id}` | Favorita um hospital (`404` se não existir) |
| `DELETE` | `/usuario/me/favoritos/{id}` | Remove o favorito |
| `PUT` | `/usuario/me/convenio/{id}` | Define o convênio padrão (substitui o anterior; `404` se não existir) |
| `DELETE` | `/usuario/me/convenio` | Remove o convênio padrão |

### Endereços do usuário (`/usuario/me/enderecos`)

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/usuario/me/enderecos` | Lista os endereços (o principal vem primeiro) |
| `POST` | `/usuario/me/enderecos` | Cria (`201`). O **primeiro** endereço vira principal automaticamente |
| `GET` | `/usuario/me/enderecos/{id}` | Consulta (`404` se não for do usuário) |
| `PUT` | `/usuario/me/enderecos/{id}` | Atualiza. Enviar `principal: false` para o endereço principal atual retorna `400` |
| `PATCH` | `/usuario/me/enderecos/{id}/principal` | Define como principal (os demais deixam de ser) |
| `DELETE` | `/usuario/me/enderecos/{id}` | Exclui (`204`). Se era o principal, o primeiro restante é promovido |

`EnderecoRequestDTO`: `cep` (`12345678` ou `12345-678`), `logradouro` (até 180), `numero` (até 20), `bairro` (até 100), `cidade` (até 100), `estado` (UF de 2 letras) são obrigatórios; `complemento` (até 150), `apelido` (até 60), `latitude` (-90 a 90), `longitude` (-180 a 180) e `principal` são opcionais.

```json
{
  "cep": "01310-100",
  "logradouro": "Avenida Paulista",
  "numero": "1000",
  "bairro": "Bela Vista",
  "cidade": "São Paulo",
  "estado": "SP",
  "apelido": "Casa"
}
```

### Hospitais (`/hospitais`)

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/hospitais` | 👑 | Cria (`201`); aceita o objeto `endereco` junto |
| `GET` | `/hospitais` | 🔒 | Lista hospitais (inclui `especialidadesAvaliadas`) |
| `GET` | `/hospitais/{id}` | 🔒 | Consulta |
| `DELETE` | `/hospitais/{id}` | 👑 | Exclui (`204`) e remove o hospital dos favoritos |
| `GET` | `/hospitais/{id}/endereco` | 🔒 | Endereço estruturado (`404` se não houver) |
| `PUT` | `/hospitais/{id}/endereco` | 👑 | Cria ou atualiza o endereço do hospital |

Campos do hospital: `name`, `address` (texto legado), `endereco`, `phone`, `cnpj` (validado ao gravar), `email` (validado ao gravar), `photo` (URL).

### Especialidades e avaliações por especialidade

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/especialidades` | 👑 | Cria (`nome` obrigatório e único) |
| `GET` | `/especialidades` | 🔒 | Lista |
| `GET` | `/especialidades/{id}` | 🔒 | Consulta |
| `POST` | `/avaliacoes-especialidades` | 🔒 | `{hospitalId, especialidadeId, nota (1 a 5), observacao?}` (`201`) |
| `GET` | `/avaliacoes-especialidades/hospital/{hospitalId}` | 🔒 | Lista as avaliações do hospital |

### Convênios (`/convenio`)

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/convenio` | 👑 | Cria (`name` obrigatório; `cnpj` único; `hospitaisAceitos` lista de textos) |
| `GET` | `/convenio` | 🔒 | Lista |
| `GET` | `/convenio/{id}` | 🔒 | Consulta |
| `PUT` | `/convenio/{id}` | 👑 | Atualiza |
| `DELETE` | `/convenio/{id}` | 👑 | Exclui (`204`) |

### Comentários e fotos (`/comments`)

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/comments` | 🔒 | Cria o comentário (`201`) |
| `GET` | `/comments` | 🔒 | Lista todos |
| `GET` | `/comments/{id}` | 🔒 | Consulta |
| `DELETE` | `/comments/{id}` | 🔒 | Exclui (autor ou ADMIN) e remove as fotos |
| `POST` | `/comments/{id}/photos` | 🔒 | `multipart` com `file`; `uploadId` opcional. Só o autor; até **3 fotos** |
| `GET` | `/comments/{id}/photos` | 🔒 | Lista as fotos (URLs com SAS de 1 h) |
| `DELETE` | `/comments/{id}/photos/{photoId}` | 🔒 | Remove (autor ou ADMIN) |

```json
{
  "hospitaisId": "UUID-DO-HOSPITAL",
  "assessment": "GOOD",
  "comments": "Bom atendimento",
  "atendimento": 4,
  "estrutura": 4,
  "limpeza": 5,
  "organizacao": 4
}
```

- `assessment` (obrigatório): `EXCELLENT`, `GOOD`, `AVERAGE`, `POOR` ou `VERY_POOR`.
- `comments` (obrigatório): até 1000 caracteres. As quatro notas (1 a 5) são opcionais.
- Data, autor e status vêm do servidor: o comentário já nasce `APPROVED`.
- `uploadId` (`[A-Za-z0-9_-]{1,80}`) torna o envio **idempotente**: repetir o mesmo `uploadId` não duplica a foto.

### Exemplos com `curl`

```bash
# Cadastro, confirmação e login
curl -X POST localhost:8080/usuario -H 'Content-Type: application/json' \
  -d '{"name":"Maria Silva","email":"maria@example.com","password":"senha-forte"}'
curl -X POST localhost:8080/api/auth/confirmar -H 'Content-Type: application/json' \
  -d '{"email":"maria@example.com","codigo":"123456"}'
TOKEN=$(curl -s -X POST localhost:8080/login -H 'Content-Type: application/json' \
  -d '{"email":"maria@example.com","senha":"senha-forte"}')

# Rota protegida
curl localhost:8080/usuario/me/preferencias -H "Authorization: Bearer $TOKEN"

# Foto de perfil
curl -X PUT localhost:8080/usuario/me/foto -H "Authorization: Bearer $TOKEN" -F 'file=@foto.png'

# Login com Google (ID token obtido no app)
curl -X POST localhost:8080/api/auth/google -H 'Content-Type: application/json' \
  -d '{"idToken":"<ID_TOKEN_DO_GOOGLE>"}'
```

## 🗄️ Modelo de dados

```mermaid
erDiagram
    USER_ENTITY ||--o{ ENDERECOS : "possui"
    HOSPITAIS ||--o| ENDERECOS : "tem"
    USER_ENTITY }o--o{ HOSPITAIS : "favoritos"
    USER_ENTITY }o--o| CONVENIO_ENTITY : "convênio padrão"
    CONVENIO_ENTITY }o--o{ HOSPITAIS : "convenio_has_hospital"
    USER_ENTITY ||--o{ COMMENTS : "autor"
    HOSPITAIS ||--o{ COMMENTS : "recebe"
    COMMENTS ||--o{ COMMENT_PHOTOS : "fotos"
    HOSPITAIS ||--o{ AVALIACOES_ESPECIALIDADES : "recebe"
    ESPECIALIDADES ||--o{ AVALIACOES_ESPECIALIDADES : "avaliada em"
    USER_ENTITY ||--o| TOKENS_VERIFICACAO : "código de e-mail"
    USER_ENTITY ||--o| PASSWORD_RESET_TOKEN : "recuperação de senha"
```

| Tabela | Entidade | Campos principais |
| --- | --- | --- |
| `user_entity` | `UserEntity` | `id`, `name`, `email` (único), `cpf` (único), `password` (BCrypt), `roles` (`USER`/`ADMIN`), `photo` (chave do blob), `google_id` (único), `session_version`, `active` |
| `hospitais` | `HospitaisEntity` | `id`, `name`, `address`, `phone`, `cnpj`, `email`, `photo` |
| `enderecos` | `EnderecoEntity` | `id`, `cep`, `logradouro`, `numero`, `bairro`, `cidade`, `estado`, `complemento`, `latitude`, `longitude`, `apelido`, `principal`, `usuario_id` **ou** `hospital_id` (único) |
| `especialidades` | `EspecialidadeEntity` | `id`, `nome` (único), `descricao` |
| `avaliacoes_especialidades` | `AvaliacaoEspecialidadeEntity` | `id`, `nota`, `observacao`, `data_avaliacao`, `hospital_id`, `especialidade_id` |
| `comments` | `Comments` | `comments_id`, `comments`, `atendimento`, `estrutura`, `limpeza`, `organizacao`, `status`, `assessment`, `date`, usuário e hospital |
| `comment_photos` | `CommentPhotoEntity` | `id`, `photo_url` (chave do blob), `upload_id`, `comment_id` |
| `convenio_entity` | `ConvenioEntity` | `id`, `name`, `cnpj` (único) |
| `convenio_entity_hospitais_aceitos` | coleção de `ConvenioEntity` | nomes de hospitais aceitos (lista de textos legada) |
| `convenio_has_hospital` | relação N:N | convênio ↔ hospital |
| `usuario_hospital_favorito` | relação N:N | usuário ↔ hospital favorito |
| `tokens_verificacao` | `TokenVerificacao` | hash do código, expiração, criação, tentativas inválidas, `usuario_id` (único) |
| `password_reset_token` | `PasswordResetToken` | `user_id` (PK), `code_hash`, `token_hash`, `expires_at`, `requested_at`, `attempts` |

Enums: `Roles` (`ADMIN`, `USER`), `AssessmentEnum` (`EXCELLENT`, `GOOD`, `AVERAGE`, `POOR`, `VERY_POOR`) e `StatusEnum` (`PENDING`, `APPROVED`, `REJECTED`).

**Migração manual:** `src/main/resources/db/manual/medup-pendencias.sql` cria `google_id`, `session_version`, `comment_photos` e `password_reset_token` para bancos que já existiam. Faça backup, confira `SHOW CREATE TABLE` e **não execute se o Hibernate já criou essas estruturas**.

## ☁️ Serviços externos

| Serviço | Para que serve | O que acontece se não estiver configurado |
| --- | --- | --- |
| **SMTP** | Códigos de confirmação e de recuperação | `503` no cadastro e na recuperação |
| **Azure Blob Storage** | Fotos de perfil (`profiles/`) e de comentários (`reviews/`) | `503` ao enviar foto |
| **Google Identity** | Validação do ID token | `503` em `/api/auth/google` |

Detalhes do armazenamento de imagens:

- o container deve ser **privado**; a leitura é feita por **URLs SAS de 1 hora** geradas pela API;
- só são aceitos **JPEG e PNG** (conferidos pelo conteúdo, não pela extensão), até **5 MB** e **20 megapixels**;
- as imagens antigas são apagadas **após o commit** (limpeza *best effort*; revise blobs órfãos de tempos em tempos);
- a string de conexão fica **apenas no servidor**, nunca no app.

## 🧪 Testes

```bash
./mvnw test        # Linux/macOS
.\mvnw.cmd test    # Windows
```

| Classe de teste | O que cobre |
| --- | --- |
| `MedupApplicationTests` | Carregamento do contexto Spring |
| `CommentsServiceTest` | Autor e ADMIN podem excluir, outro usuário não, autoria não pode ser falsificada |
| `PasswordResetServiceTest` | Código com hash e verificação única |
| `GoogleAuthServiceTest` | Não vincular conta por e-mail automaticamente |
| `CommentPhotoServiceTest` | Restrições de autoria e repetição de envio com `uploadId` |
| `ProfilePhotoServiceTest` | Troca e remoção de foto de perfil |

Os testes de unidade **não** substituem um teste ponta a ponta com banco, SMTP, Azure e Google reais.

### Teste de API ponta a ponta (script opcional)

O script `medup_api_tests.py` (Python 3 + `requests`) lê o `/v3/api-docs`, executa casos de sucesso, de erro e de segurança em todos os endpoints e gera um relatório visual `report.html`. Sugestão: guardá-lo em `scripts/`.

```bash
pip install requests
python scripts/medup_api_tests.py                 # pergunta como autenticar
python scripts/medup_api_tests.py --email E --password S
python scripts/medup_api_tests.py --token JWT
```

Ele cria e apaga dados reais (prefixo `ZZ Teste Auto`) e só aceita `localhost` sem a opção `--yes`.

## 🚦 Tratamento de erros

Não há um `@RestControllerAdvice` global; valem os comportamentos padrão do Spring:

| Situação | Resposta |
| --- | --- |
| Corpo inválido (Jakarta Validation) | `400` |
| JSON malformado, `id` que não é UUID, parte `file` ausente | `400` |
| Tipo de conteúdo incorreto (por exemplo, enviar JSON onde se espera `multipart`) | `415` |
| `ResponseStatusException` lançada pelos serviços | o status informado (`401`, `403`, `404`, `409`, `410`, `429`, `503`...) |
| Sem token, token inválido, expirado ou sessão revogada | `401` |
| Sem permissão (papel insuficiente) | `403` |
| `RuntimeException` de "não encontrado" (veja as limitações) | `500` |

## 🩺 Solução de problemas

| Sintoma | Causa provável | Como resolver |
| --- | --- | --- |
| `503` em `PUT /usuario/me/foto` ou em `POST /comments/{id}/photos` | `AZURE_STORAGE_CONNECTION_STRING` vazia ou container inexistente | Definir a variável e criar o container privado |
| `503 "Google não configurado."` | `GOOGLE_WEB_CLIENT_ID` vazio | Definir o Client ID do tipo Web |
| `503` em `esqueci-senha` | `PASSWORD_RESET_SECRET` vazio ou com menos de 32 caracteres | Gerar um segredo com `openssl rand -hex 32` |
| `503 "O serviço de e-mail não está configurado."` | `MAIL_USERNAME` vazio | Configurar o SMTP |
| `503` ao cadastrar | Falha de envio SMTP (a transação foi desfeita) | Conferir `MAIL_*`, senha de aplicativo e porta 465 com SSL |
| `401` logo após o login | `JWT_SECRET` diferente do usado para emitir o token, token expirado, ou senha redefinida depois da emissão | Fazer login novamente |
| `409` no login Google | Já existe conta com o mesmo e-mail cadastrada por senha | Entrar com e-mail e senha |
| `400` ao `PUT` de endereço com `principal: false` | Esse é o endereço principal atual | Use `PATCH .../{outroId}/principal` para trocar o principal |
| `500` ao consultar hospital/convênio/especialidade inexistente | Falta tratamento global de exceções | Veja as limitações abaixo |

## ⚠️ Limitações conhecidas

- **Erros 500 em vez de 404:** `HospitaisService`, `ConvenioService`, `EspecialidadeService` e `AvaliacaoEspecialidadeService` lançam `RuntimeException` quando o registro não existe, o que resulta em HTTP 500. A correção é trocar por `ResponseStatusException(HttpStatus.NOT_FOUND, ...)` ou criar um `@RestControllerAdvice`.
- **Exclusão de hospital:** não há cascata nem tratamento de erro; excluir um hospital que já tem comentários ou avaliações pode falhar por chave estrangeira.
- **Sem remoção ou edição** de especialidades e de avaliações por especialidade; qualquer usuário autenticado pode criar avaliações por especialidade.
- **Comentários publicados na hora:** o status nasce `APPROVED`; `PENDING` e `REJECTED` existem no enum, mas não há rota de moderação (a moderação é feita por exclusão).
- **Login Google:** não vincula automaticamente contas que já existem com o mesmo e-mail (retorna `409`).
- **Rotas de leitura exigem login:** inclusive `GET /hospitais`; mudar isso exige alterar o `SecurityConfig`.
- **CORS aberto:** `CorsConfig`/`SecurityConfig` permitem qualquer origem (`*`); restrinja em produção.
- **Sem paginação:** `GET /hospitais`, `GET /comments` e `GET /usuario` devolvem tudo.
- **Limite de requisições:** os limites existentes valem apenas para os códigos por e-mail; configure limite por IP no gateway/WAF.
- **SMTP síncrono:** a resposta de cadastro e de recuperação depende do tempo do servidor de e-mail.
- **`ddl-auto=update`:** conveniente em desenvolvimento; em produção, adote migrações controladas (Flyway/Liquibase).
- **Primeiro ADMIN** só pode ser definido direto no banco.
- O pacote de DTOs de resposta chama-se `reponse` (grafia atual mantida para não quebrar imports).
- Exige **Java 25**.

## 📚 Documentos complementares

- [README-INTEGRACAO.md](README-INTEGRACAO.md): histórico da primeira integração mobile + API.
- [README-INTEGRACAO-V2.md](README-INTEGRACAO-V2.md): fotos, recuperação de senha, login Google (configuração do Google Cloud e do app Android).
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`.

## 👥 Equipe

- **Wallas Martins Araujo.**
- **Gabriel Luciano Fernandes De Melo.**
- **Silas Prata Perreira.**

**DevCore — Projeto MedUp (TCC)**

Repositório: [DevC0re/Back-end-TCC](https://github.com/DevC0re/Back-end-TCC)

---

<div align="center">

**MedUp: informação para decisões mais conscientes sobre saúde.**

</div>
