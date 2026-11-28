# MedUp — Integração v2: imagens, recuperação e Google

## O que foi implementado
- Fotos de perfil: PUT/DELETE `/usuario/me/foto`, perfil retorna `photo` com SAS de leitura de 1h. A conta guarda a chave do blob. Fotos locais antigas precisam ser selecionadas novamente.
- Avaliações: POST/GET `/comments/{id}/photos`, DELETE `/comments/{id}/photos/{photoId}`. Até três JPEG/PNG de 5 MB e 20 megapixels; autor envia, autor/admin removem. Cada upload possui `uploadId` opcional para repetir uma tentativa sem criar foto duplicada. O aplicativo mantém o ID da avaliação e as fotos pendentes durante a sessão da tela. Não há fila persistente após fechar o app; se o POST inicial da avaliação for confirmado no servidor mas a resposta se perder, ainda há risco de avaliação duplicada.
- Recuperação: POST `/api/auth/esqueci-senha`, `/api/auth/validar-codigo`, `/api/auth/redefinir-senha`. Código de seis dígitos, HMAC, validade 10 minutos, 5 tentativas por código, intervalo mínimo de 60s por conta, token aleatório temporário de uso único. A redefinição revoga JWT antigos; JWT novos expiram em 24h por padrão. JWT de versões anteriores não são aceitos. Em produção, configurar limite adicional por IP e e-mail no gateway/WAF; o SMTP síncrono pode produzir diferenças de tempo na resposta.
- Google: POST `/api/auth/google` recebe ID token, valida assinatura, emissor, público, validade e e-mail verificado; identifica por `sub`. Cria conta USER ativa. Conta convencional com e-mail igual não é vinculada automaticamente. PATCH `/usuario/me/nome` atualiza apenas o nome. PUT legado não redefine senha; use recuperação para isso.
- Rotas anteriores, favoritos, convênio, cadastro, confirmação e endereços foram preservados. O DTO de usuário devolve apenas id/name/email/cpf/roles/photo, não password.

## 1. Configuração do back-end (Java 25)
No IntelliJ, Run > Edit Configurations > Environment variables ou no ambiente da Azure App Service, defina:

```env
DB_URL=jdbc:mysql://HOST:3306/medup_db
DB_USERNAME=SEU_USUARIO
DB_PASSWORD=SUAS_CREDENCIAIS
JWT_SECRET=SEGREDO_BASE64_EXISTENTE
MAIL_HOST=smtp.gmail.com
MAIL_PORT=465
MAIL_USERNAME=SEU_EMAIL
MAIL_PASSWORD=SENHA_DE_APP
AZURE_STORAGE_CONNECTION_STRING=STRING_DE_CONEXAO_DO_STORAGE
AZURE_STORAGE_CONTAINER=medup-images
PASSWORD_RESET_SECRET=SEGREDO_ALEATORIO_COM_PELO_MENOS_32_CARACTERES
GOOGLE_WEB_CLIENT_ID=SEU_CLIENT_ID_WEB.apps.googleusercontent.com
JWT_TTL_SECONDS=86400
```
Não versionar credenciais. `openssl rand -hex 32` pode gerar um segredo novo para recuperação; use um segredo distinto do JWT. O JWT existente espera uma chave Base64 compatível com HS256. Preserve o valor configurado no servidor (ou rotacione conscientemente).

Azure Blob: crie uma Storage Account e um container privado `medup-images`; desabilite acesso anônimo. Esta implementação usa string de conexão com chave da conta, guardada apenas no servidor, pois gera SAS de leitura temporária. Não coloque a string no app. As URLs SAS são credenciais de leitura até expirarem; não as registre nem compartilhe. A limpeza de blobs após commit é best effort: revise logs e blobs órfãos; não há job persistente de retry. A infraestrutura não foi criada nesta entrega.

Banco: faça backup. Revise `src/main/resources/db/manual/medup-pendencias.sql` com `SHOW CREATE TABLE user_entity` e `SHOW CREATE TABLE comments` (o SQL assume UUID BINARY(16), MySQL 8 e nomes padrão do Hibernate). Execute apenas se as tabelas e colunas ainda não existirem, antes de iniciar a API. O projeto mantém `ddl-auto=update`; não execute a migração manual em duplicidade. Nenhum banco real foi acessado.

```bash
./mvnw test
./mvnw spring-boot:run
```

## 2. Google Cloud Console (Android)
1. Crie ou escolha projeto OAuth; configure a tela de consentimento e usuários de teste, se aplicável.
2. Crie cliente Android com pacote `com.anonymous.medUp` e SHA-1 da chave de assinatura. Após gerar Android via Expo, obtenha o SHA-1 com `cd android && ./gradlew signingReport`. Registre também SHA-1 do APK de distribuição.
3. Crie cliente OAuth do tipo aplicativo Web. Configure o mesmo Client ID Web no back e no front. Não use client secret no app.
4. Recompile o app nativo; não use Expo Go para Google Sign-In. Esta entrega é voltada ao Android; iOS/web não foram configurados ou testados.

## 3. Configuração do front-end
Copie `.env.example` para `.env` e preencha:

```env
EXPO_PUBLIC_API_URL=http://10.0.2.2:8080
EXPO_PUBLIC_GOOGLE_WEB_CLIENT_ID=SEU_CLIENT_ID_WEB.apps.googleusercontent.com
```
Emulador Android: `10.0.2.2`; celular físico: `http://IP_LAN_DO_PC:8080` com a mesma rede/firewall liberado (HTTP somente em desenvolvimento e pode exigir configuração Android); produção: URL HTTPS do **back-end atualizado**, não uma implantação antiga. Reinicie Metro após mudar `.env`.

```bash
npm ci
node tests/integration-contract.cjs
npx tsc --noEmit
npx expo run:android
```

## 4. Contratos HTTP
Rotas de fotos e edição de nome exigem JWT. As quatro rotas novas em `/api/auth` são públicas.

| Método | Rota | Corpo |
|---|---|---|
| PUT | `/usuario/me/foto` | multipart `file` |
| DELETE | `/usuario/me/foto` | — |
| POST | `/comments/{id}/photos` | multipart `file`, `uploadId` opcional |
| GET | `/comments/{id}/photos` | — |
| DELETE | `/comments/{id}/photos/{photoId}` | — |
| POST | `/api/auth/esqueci-senha` | `{email}` |
| POST | `/api/auth/validar-codigo` | `{email,codigo}` → `{resetToken}` |
| POST | `/api/auth/redefinir-senha` | `{resetToken,novaSenha}` |
| POST | `/api/auth/google` | `{idToken}` → JWT texto |
| PATCH | `/usuario/me/nome` | `{name}` → perfil |

## 5. Validação e limitações
- Executado: transpilação sintática de 125 arquivos TS/TSX e teste de contrato com Axios/Google simulados, todos aprovados. O teste cobre rotas de fotos, corpo multipart, recuperação, Google e funcionalidades anteriores.
- Adicionados quatro testes Java de unidade (não executados) e ajustado o teste de exclusão de comentários. Não constituem cobertura completa dos cenários do relatório.
- Build Maven bloqueado: ambiente com JDK 21, pom exige JDK 25; download do Maven wrapper falhou. Não foi executado typecheck completo com dependências npm nem build nativo, SMTP, OAuth, Azure ou API real. Não afirmar que o APK está pronto ou que os serviços externos já funcionam.
- Teste manual necessário: cadastro/login, troca de foto entre aparelhos, foto inválida, três fotos e quarta rejeitada, falha parcial/retry, exclusão autor/admin, reset com código expirado/errado/reutilizado, JWT antigo rejeitado, Google com conta nova/antiga e colisão, edição de nome sem senha, APK release. Evite fotos de prontuários e de pacientes identificáveis.
