# Tecnologias e técnicas utilizadas

## 1. Visão geral

O projeto é uma API REST para gerenciamento de chamados de suporte do IFRN. A aplicação permite registrar usuários, setores, categorias, chamados e interações, além de controlar o atendimento por perfil de usuário.

O sistema foi desenvolvido seguindo uma arquitetura em camadas, com persistência relacional, autenticação JWT, autorização por perfil e execução conteinerizada com Docker.

## 2. Linguagem, plataforma e build

| Tecnologia | Uso |
|---|---|
| Java 21 | Linguagem e plataforma de execução da aplicação. |
| Spring Boot 4.0.0 | Configuração, inicialização e execução da API. |
| Maven | Gerenciamento de dependências, compilação e empacotamento. |
| Spring Boot Maven Plugin | Geração do artefato executável da aplicação. |
| Maven Compiler Plugin | Configuração do processamento de anotações do MapStruct. |

## 3. Desenvolvimento da API

### Spring Web

O módulo `spring-boot-starter-web` fornece:

- Controllers REST;
- Roteamento por HTTP com `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping` e `@DeleteMapping`;
- Serialização e desserialização JSON;
- Respostas HTTP com códigos de status adequados.

Os principais recursos são:

- `/auth`: registro e login;
- `/setores`: administração de setores;
- `/categorias`: administração de categorias;
- `/usuarios`: administração e consulta de usuários;
- `/chamados`: abertura, consulta e atendimento de chamados.

### Arquitetura em camadas

O código está organizado nas seguintes camadas:

- `controller`: recebe requisições HTTP e devolve DTOs;
- `service`: concentra regras de negócio e coordena as operações;
- `repository`: acessa o banco por meio do Spring Data JPA;
- `model`: representa as entidades persistidas;
- `dto`: define contratos de entrada e saída;
- `security`: implementa autenticação e autorização;
- `exception`: padroniza o tratamento de erros.

### Injeção de dependências

As dependências são injetadas por construtor. Isso facilita testes, deixa as dependências explícitas e evita acoplamento com a criação manual de objetos.

## 4. Persistência de dados

### Spring Data JPA e Hibernate

O projeto usa `spring-boot-starter-data-jpa` para persistência com JPA e Hibernate.

As entidades principais são:

- `Setor`;
- `Categoria`;
- `Usuario`;
- `Chamado`;
- `Interacao`.

Os relacionamentos são mapeados com JPA usando `@ManyToOne` e `@OneToMany`. Os relacionamentos de entidades são carregados de forma lazy quando apropriado, evitando carregar dados relacionados sem necessidade.

### PostgreSQL

O banco utilizado é o PostgreSQL 16, executado em container Docker. As tabelas possuem:

- chaves primárias geradas pelo banco;
- chaves estrangeiras;
- restrições de unicidade para email e sigla;
- restrições para tipos, prioridades e status;
- relacionamentos entre setores, categorias, usuários, chamados e interações.

### Flyway

O Flyway controla a evolução do banco por migrações versionadas:

- `V1`: criação das tabelas;
- `V2`: dados iniciais;
- `V3`: cenários de teste;
- `V4`: suporte a senha e perfil ADMIN;
- `V5`: ativação e desativação de usuários.

O Hibernate usa `ddl-auto=validate`, portanto não altera automaticamente o schema. Alterações estruturais devem ser feitas por uma nova migration.

### Consultas filtradas e paginação

Os repositórios usam `JpaSpecificationExecutor` para montar filtros dinamicamente por:

- status;
- prioridade;
- setor;
- categoria;
- solicitante;
- técnico;
- período de abertura.

As listagens usam paginação com limite máximo de 50 registros por página e ordenação configurável.

## 5. DTOs e MapStruct

Controllers não recebem nem devolvem entidades JPA diretamente. Os contratos da API usam records DTO, como:

- `ChamadoRequest` e `ChamadoResponse`;
- `UsuarioRequest` e `UsuarioResponse`;
- `CategoriaRequest` e `CategoriaResponse`;
- `SetorRequest` e `SetorResponse`;
- `LoginRequest`, `RegistroRequest` e `TokenResponse`.

O MapStruct gera os mappers durante a compilação. Os mappers utilizam:

- `@Mapper(componentModel = "spring")`;
- conversão de listas;
- achatamento de relacionamentos, como `categoria.nome` para `categoriaNome`;
- ignorância de campos controlados pelo servidor;
- atualização parcial com `@MappingTarget`;
- estratégia `NullValuePropertyMappingStrategy.IGNORE` para que campos omitidos em PATCH não sejam substituídos por `null`.

A senha não faz parte de nenhum DTO de resposta.

## 6. Validação e tratamento de erros

O módulo `spring-boot-starter-validation` fornece validação com Bean Validation, incluindo:

- `@NotBlank`;
- `@NotNull`;
- `@Email`.

O `ApiExceptionHandler`, usando `@RestControllerAdvice`, trata erros globalmente e retorna um formato JSON padronizado:

```json
{
  "timestamp": "2026-12-14T12:00:00Z",
  "status": 403,
  "mensagem": "Acesso negado.",
  "caminho": "/chamados/2"
}
```

São tratados, entre outros:

- `400 Bad Request`: validação ou JSON inválido;
- `401 Unauthorized`: token ausente ou inválido;
- `403 Forbidden`: usuário autenticado sem permissão;
- `404 Not Found`: recurso inexistente;
- `409 Conflict`: conflito ou regra de negócio violada.

## 7. Segurança

### Spring Security

O `spring-boot-starter-security` é usado para autenticação e autorização.

O `Usuario` implementa `UserDetails`, e o `UserDetailsService` carrega o usuário pelo email.

### JWT

A biblioteca JJWT é usada para emissão e validação dos tokens. O token contém:

- email no `subject`;
- perfil do usuário;
- data de emissão;
- data de expiração.

O `JwtAuthenticationFilter` valida o token em cada requisição e cria o contexto de autenticação.

### BCrypt

As senhas são armazenadas com `BCryptPasswordEncoder`. A senha nunca é retornada pela API.

### Stateless e autorização

A aplicação utiliza:

- `SessionCreationPolicy.STATELESS`;
- CSRF desabilitado para a API stateless;
- autenticação por `Authorization: Bearer <token>`;
- regras por URL no `SecurityFilterChain`;
- `@PreAuthorize` no endpoint de assumir chamado.

Os perfis são:

| Perfil | Permissões principais |
|---|---|
| `ADMIN` | CRUD de setores e categorias, cadastro/edição de usuários, desativação de técnicos e listagem geral. |
| `SOLICITANTE` | Abrir chamados, consultar somente os próprios chamados e adicionar interações. |
| `TECNICO` | Consultar chamados do próprio setor, assumir, interagir e resolver chamados atribuídos. |

As regras de propriedade usam o usuário autenticado no JWT, não um ID enviado pelo cliente. Técnicos também são validados pelo setor da categoria antes de assumir um chamado.

### Senha e segredo JWT por ambiente

O `JWT_SECRET` e o `JWT_EXPIRATION_MS` são fornecidos pelo ambiente do Docker Compose. O arquivo `.env.example` documenta a configuração recomendada.

Quando `JWT_SECRET` não é informado, o entrypoint gera uma chave temporária para desenvolvimento. Em produção, deve ser fornecida uma chave fixa por variável de ambiente ou gerenciador de secrets.

## 8. Regras de negócio

As principais técnicas de domínio implementadas são:

- chamado inicia com status `ABERTO`;
- técnico assume chamado aberto e altera para `EM_ATENDIMENTO`;
- somente o técnico atribuído pode resolver;
- resolver registra a solução, a data de fechamento e altera para `RESOLVIDO`;
- solicitante pode cancelar chamado aberto;
- chamados resolvidos ou cancelados não aceitam novas interações;
- técnico deve pertencer ao setor responsável pela categoria;
- técnico pode ser desativado por ADMIN;
- usuário desativado não pode autenticar nem usar tokens existentes;
- setor ou categoria vinculados a chamados não podem ser excluídos.

## 9. Docker e execução

### Dockerfile multi-stage

O `Dockerfile` usa duas etapas:

1. imagem Maven com JDK para compilar e empacotar a aplicação;
2. imagem Eclipse Temurin JRE para executar somente o JAR final.

Essa técnica reduz o conteúdo necessário na imagem de execução.

### Docker Compose

O `docker-compose.yml` orquestra:

- um container PostgreSQL;
- um container da API;
- rede entre os serviços;
- volume persistente para o banco;
- variáveis de conexão e segurança;
- exposição da API na porta `8080`.

O `docker-entrypoint.sh` gera uma chave JWT temporária quando necessário e inicia o JAR.

## 10. Documentação e testes

### OpenAPI e Swagger

O arquivo `openapi.yaml` documenta:

- endpoints;
- parâmetros;
- corpos de requisição;
- respostas;
- schemas DTO;
- autenticação Bearer JWT;
- perfis e erros `401`, `403`, `404` e `409`.

O arquivo pode ser importado no Swagger Editor ou em uma instalação local do Swagger UI.

### Postman e Newman

O `postman-collection.json` automatiza o roteiro do Swagger com:

- captura de tokens;
- alternância entre ADMIN, SOLICITANTE e TÉCNICO;
- captura dinâmica de IDs;
- assertions de status e conteúdo;
- exibição do corpo JSON retornado no Postman Console/Newman;
- testes de propriedade do recurso;
- testes de `401` e `403`.

### REST Client

O arquivo `requisicoes.http` permite executar manualmente o mesmo fluxo pelo VS Code, incluindo login, uso do Bearer token, abertura, atualização, atendimento e resolução de chamados.

## 11. Ferramentas e técnicas de qualidade

- Separação de responsabilidades por camadas;
- injeção de dependências por construtor;
- validação de entrada antes da regra de negócio;
- tratamento global e padronizado de exceções;
- migrações versionadas e imutáveis;
- configuração por variáveis de ambiente;
- princípio de menor privilégio por perfil;
- validação de propriedade do recurso;
- paginação para evitar respostas excessivamente grandes;
- testes automatizados de fluxo com Newman;
- testes manuais e exploratórios pelo Swagger UI e REST Client;
- compilação e empacotamento reproduzíveis com Maven e Docker.

## 12. Comandos principais

```powershell
Copy-Item .env.example .env
docker compose up --build -d
docker compose logs -f api
```

Executar a coleção automatizada:

```powershell
newman run .\postman-collection.json --reporters cli
```

Executar a compilação local:

```powershell
mvn clean compile
```

## 13. Onde cada parte está implementada

Esta seção relaciona as explicações acima aos trechos concretos do código.

### Inicialização e configuração

* `src/main/java/br/edu/ifrn/chamados/SistemaChamadosApplication.java`: classe principal e `@SpringBootApplication`.
* `src/main/resources/application.properties`: conexão com PostgreSQL, `ddl-auto=validate`, Flyway e propriedades JWT.
* `src/main/java/br/edu/ifrn/chamados/config/WebConfig.java`: configuração de CORS.
* `src/main/java/br/edu/ifrn/chamados/config/AuthManagerConfig.java`: configuração do `AuthenticationManager` usado no login.
* `src/main/java/br/edu/ifrn/chamados/config/DataInitializer.java`: criação do administrador inicial e codificação de senhas legadas.

### Endpoints e fluxo HTTP

* `AuthController.login/registrar`: entrada de autenticação e registro.
* `CadastroController`: CRUD de setores, categorias e usuários; os métodos usam `@Valid`, `@RequestBody`, `@PathVariable`, `@RequestParam` e `Pageable`.
* `ChamadoController.abrir/listar/detalhe/atualizar/assumir/resolver/cancelar/interacao`: ciclo REST completo do chamado.
* `UsuarioChamadoController`: consulta dos chamados relacionados ao usuário autenticado.

### Regras de serviço

* `service/AuthService.java`: login, registro, prevenção de e-mail duplicado, BCrypt e emissão do token.
* `service/CadastroService.java`: filtros de cadastros, paginação máxima de 50, unicidade, setor obrigatório para técnico, desativação e bloqueio de exclusões vinculadas.
* `service/ChamadoService.java`: abertura, filtros dinâmicos, edição, assumir, resolver, cancelar, interações e consulta por usuário.

Trechos especialmente importantes de `ChamadoService`:

* `abrir`: exige `TipoUsuario.SOLICITANTE` e cria um `Chamado` com a categoria informada;
* `listar`: encadeia `Specification` apenas para os filtros presentes;
* `assumir`: verifica perfil, setor da categoria e status `ABERTO`;
* `resolver`: compara o ID do técnico autenticado com o técnico atribuído;
* `adicionarInteracao`: bloqueia estados finais e usuários que não participam do chamado.

### Modelagem e banco

* `model/Setor.java`, `Categoria.java`, `Usuario.java`, `Chamado.java` e `Interacao.java`: entidades JPA e relacionamentos.
* `model/StatusChamado.java`, `Prioridade.java` e `TipoUsuario.java`: enums usados no domínio e no banco como texto.
* `repository/*.java`: interfaces Spring Data; `ChamadoRepository` contém as consultas de existência usadas nas regras de exclusão.
* `src/main/resources/db/migration/*.sql`: criação e evolução do schema, dados iniciais e cenários.

### DTOs e mapeamento

* `dto/Dtos.java`: records de requisição, resposta e paginação.
* `dto/AuthDtos.java`: contratos de login, registro e token.
* `dto/*Mapper.java`: interfaces MapStruct; `ChamadoMapper` contém o update parcial e o achatamento de relações.
* Os controllers chamam os mappers antes de retornar: por exemplo, `ChamadoController.dto` converte `Chamado` em `ChamadoResponse`.

### Segurança

* `security/SecurityConfig.java`: encoder BCrypt, `UserDetailsService`, regras de URL, stateless e handlers 401/403.
* `security/JwtService.java`: criação, leitura, assinatura e expiração do JWT.
* `security/JwtAuthenticationFilter.java`: leitura do header Bearer e preenchimento do `SecurityContext`.
* `model/Usuario.java`: `UserDetails`, authorities por perfil e bloqueio de usuário inativo.
* `ChamadoController.assumir`: `@PreAuthorize("hasRole('TECNICO')")`.

### Erros e respostas

* `exception/Erros.java`: exceções de domínio (`NaoEncontrado`, `RegraNegocio`, `AcessoNegado` e `Conflito`).
* `exception/ApiExceptionHandler.java`: converte essas exceções, erros de validação e JSON inválido em respostas padronizadas.

### Containers e execução

* `Dockerfile`: compilação Maven em uma etapa e execução em uma imagem JRE menor.
* `docker-compose.yml`: PostgreSQL, API, volume, variáveis e portas.
* `docker-entrypoint.sh`: geração temporária do `JWT_SECRET` e execução do JAR.

### Observação importante sobre IDs

Embora alguns DTOs de entrada contenham campos como `solicitanteId`, `tecnicoId` ou `autorId` para manter um contrato explícito, os controllers substituem esses valores pelo usuário obtido de `@AuthenticationPrincipal`. Isso impede que um cliente autenticado aja em nome de outro usuário apenas alterando um ID no JSON.
