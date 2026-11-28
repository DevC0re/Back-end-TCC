> Histórico da primeira integração. As limitações de fotos, recuperação, login Google e edição de nome foram tratadas no código V2; consulte README-INTEGRACAO-V2.md para configurações e limites atuais.

# MedUp — integração mobile + API

Os dois ZIPs devem ser utilizados juntos. A API enviada originalmente não oferece as rotas de preferências adicionadas nesta versão. Não é necessário recriar o projeto nem mudar a navegação.

## 1. Back-end (Spring Boot + MySQL)

O `pom.xml` original exige **Java 25**. Use um JDK 25 no IntelliJ ou no terminal, mantendo a versão do Spring Boot do projeto. Configure as variáveis de ambiente antes de iniciar. Exemplo para Linux/macOS (substitua os valores de exemplo):

```bash
export DB_URL='jdbc:mysql://localhost:3306/medup_db'
export DB_USERNAME='seu_usuario'
export DB_PASSWORD='sua_senha'
export JWT_SECRET='sua_chave_base64_de_32_bytes_ou_mais'
export MAIL_USERNAME='seu_email@gmail.com'
export MAIL_PASSWORD='sua_senha_de_app'
# Gere uma nova chave JWT apenas se não houver uma chave existente:
# openssl rand -base64 32
./mvnw spring-boot:run
```

No Windows, defina as mesmas variáveis no IntelliJ (Run Configuration) ou PowerShell (`$env:DB_URL = "..."`) e execute `./mvnw.cmd spring-boot:run`. O banco precisa existir e o usuário precisa ter permissões de leitura, escrita e alteração de esquema. O cadastro de novos usuários exige SMTP válido para enviar o código de confirmação. Não compartilhe credenciais nem adicione segredos ao Git. Faça backup do banco antes de executar a versão atualizada: `spring.jpa.hibernate.ddl-auto=update` criará a tabela de favoritos e as quatro colunas de notas na tabela de comentários. Não há comando para apagar o banco. Em produção, prefira uma migração controlada.

Swagger local: http://localhost:8080/swagger-ui/index.html

## 2. Front-end (Expo + React Native)

Na pasta do mobile, copie `.env.example` para `.env` e edite a variável `EXPO_PUBLIC_API_URL` (sem sufixo de rota). Exemplos:

| Ambiente | URL |
|---|---|
| Emulador Android padrão | `http://10.0.2.2:8080` |
| Celular físico na mesma rede | `http://IP_DO_COMPUTADOR:8080` |
| Back-end publicado | `https://SEU_HOST` |

Para celular físico, libere a porta 8080 no firewall e confirme que o serviço está acessível na rede. Para APK de produção, use HTTPS e publique primeiro o novo back-end. Em caso de bloqueio HTTP no Android, use o ambiente de desenvolvimento ou HTTPS. A URL do servidor é pública; nunca coloque senhas ou chaves secretas em `EXPO_PUBLIC_*`.

```bash
npm ci
npx expo run:android
# Após alterar .env, reinicie o Metro:
npx expo start --clear
```

O projeto original exige as versões do Expo/React Native registradas no package.json e package-lock.json. Não foram atualizadas nesta entrega. A dependência `expo-file-system` já estava no lockfile e passou a ser direta, pois o código a utiliza.

## 3. Funcionalidades integradas

- Cadastro, confirmação de e-mail, login JWT, leitura/edição do perfil e CRUD de endereços: rotas existentes preservadas e configuradas para a API real. A alteração de nome continua exigindo senha pelo contrato original.
- Hospitais: listagem, detalhes, endereço, telefone, foto HTTPS quando informada (imagem padrão quando ausente), pesquisa, convênios aceitos. A busca por especialidade usa as especialidades que possuem avaliação vinculada; não é uma confirmação de disponibilidade oficial.
- Avaliações: publicação e leitura de comentários, nota geral de 1–5 convertida para o enum original, notas de atendimento, estrutura, limpeza e organização persistidas. Nome do autor e IDs retornados pelo servidor. Novos comentários são aprovados imediatamente (moderação por exclusão); comentários antigos não aprovados não aparecem no feed mobile. Não é permitido publicar em nome de outra pessoa.
- Favoritos: persistidos por usuário no MySQL, usando a nova tabela `usuario_hospital_favorito`.
- Convênios: catálogo real com UUID; seleção de um convênio padrão por usuário, aproveitando a relação `convenio_id` existente. Selecionar outro substitui o anterior. Hospitais aceitos são identificados por UUID relacional ou nome/UUID na lista legada.
- Exclusão de avaliação: autor exclui a própria; administrador exclui qualquer uma; outros usuários recebem 403. Escrita do catálogo de hospitais, convênios e especialidades reservada ao administrador.

## 4. Contrato HTTP

Todas as rotas abaixo exigem `Authorization: Bearer <JWT>` exceto cadastro, login e confirmação/reenvio.

| Método | Rota |
|---|---|
| POST | `/usuario`, `/login`, `/api/auth/confirmar`, `/api/auth/reenviar` |
| GET / PUT | `/usuario/{id}` |
| GET / POST | `/usuario/me/enderecos` |
| GET / PUT / DELETE | `/usuario/me/enderecos/{id}` |
| PATCH | `/usuario/me/enderecos/{id}/principal` |
| GET | `/hospitais`, `/hospitais/{id}`, `/convenio` |
| GET / POST | `/comments` |
| DELETE | `/comments/{id}` |
| GET | `/usuario/me/preferencias` |
| PUT / DELETE | `/usuario/me/favoritos/{id}` |
| PUT | `/usuario/me/convenio/{id}` |
| DELETE | `/usuario/me/convenio` |

Exemplo de POST `/comments` (substitua o UUID pelo hospital existente):

```json
{
  "hospitaisId": "00000000-0000-0000-0000-000000000001",
  "assessment": "GOOD",
  "comments": "Bom atendimento",
  "atendimento": 4,
  "estrutura": 4,
  "limpeza": 5,
  "organizacao": 4
}
```

O servidor obtém o autor pelo JWT, a data pelo relógio do servidor e o status pela regra de publicação. Preferências retornam `{"favoritos":["uuid-hospital"],"convenioId":"uuid-convenio"}` (convenioId pode ser nulo).

## 5. Verificação

Executado durante a entrega: transpilação sintática de 120 arquivos TS/TSX com TypeScript disponível no ambiente e teste de contratos com Axios simulado, aprovado. Isso não substitui o typecheck completo nem o teste real com a API.

Não foi possível instalar as dependências npm (cache incompleto), baixar a distribuição Maven ou executar a API com JDK 25 (o ambiente tinha JDK 21). Não foram feitas requisições à API de produção nem ao seu banco. Os testes Java de autorização foram adicionados, mas não executados. Em sua máquina, após configurar o ambiente:

```bash
# mobile
node tests/integration-contract.cjs
npx tsc --noEmit
# back-end
./mvnw -Dtest=CommentsServiceTest test
```

Roteiro manual: cadastrar e confirmar conta; entrar; listar hospitais; favoritar e reiniciar o app; selecionar convênio e entrar novamente; criar/editar/excluir endereço; publicar avaliação e verificar média; apagar comentário como autor; testar exclusão com outra conta comum (403) e administrador (sucesso); conferir dados no banco. Verifique também se seu servidor possui dados reais de hospitais e convênios.

## 6. Limitações mantidas

Não há rotas implementadas para recuperação de senha, login Google, upload de fotos de avaliação, sincronização de foto de perfil, disponibilidade de vacinas, horários de funcionamento ou classificação público/privado. A foto de perfil permanece local. A listagem de hospitais não calcula distância geográfica. Não foram criados dados fictícios para esses recursos. A aplicação não foi compilada nem executada em um dispositivo durante a entrega.
