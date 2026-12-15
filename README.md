# Controle de Gastos — Padaria

[![CI](https://github.com/gbzadaf/controle-gastos/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/gbzadaf/controle-gastos/actions/workflows/ci.yml)

API REST para controle de despesas de uma padaria, com autenticação JWT, migrations versionadas e deploy em nuvem.

As despesas são organizadas em três categorias: **MERCADORIAS** (farinha, fermento, embalagens), **CONTAS** (luz, água, aluguel) e **IMPREVISTOS** (máquina quebrada, conserto, multa).

## Demonstração online

| | |
|---|---|
| **Swagger (documentação interativa)** | https://controle-gastos-fa0p.onrender.com/swagger-ui/index.html |
| **Usuário de demonstração** | `demo` |
| **Senha de demonstração** | `demo123` |

> **Aviso:** a raiz do site (`/`) não tem página, use o link do Swagger acima. O deploy usa planos gratuitos (Render e Neon). Depois de um período sem acesso a aplicação "dorme", e a **primeira requisição pode levar cerca de um minuto**. Depois disso responde normalmente. Os dados são fictícios e podem ser apagados a qualquer momento.

### Como testar no Swagger

1. Abra o link do Swagger acima.
2. Em `POST /api/v1/auth/login`, clique em **Try it out** e envie `demo` / `demo123`.
3. Copie o `token` da resposta.
4. Clique em **Authorize** (cadeado no topo), cole o token e confirme.
5. Use os demais endpoints (criar, listar, filtrar, totais, excluir).

## Funcionalidades

- Cadastro de despesas com descrição, valor, categoria, data e fornecedor (opcional)
- Listagem ordenada da mais recente para a mais antiga, com filtro por categoria
- Busca por id
- Total geral gasto
- Total por categoria (sempre retorna as três categorias, com zero quando não há gastos)
- Exclusão de despesas
- Autenticação por JWT para proteger a API
- Documentação interativa com OpenAPI/Swagger

## Endpoints

Todos exigem o header `Authorization: Bearer <token>`, exceto o login.

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| `POST` | `/api/v1/auth/login` | Troca usuário e senha por um token JWT | 200, 400, 401 |
| `POST` | `/api/v1/despesas` | Cadastra uma despesa | 201, 400, 401 |
| `GET` | `/api/v1/despesas` | Lista despesas (aceita `?categoria=CONTAS`) | 200, 400, 401 |
| `GET` | `/api/v1/despesas/{id}` | Busca uma despesa por id | 200, 400, 401, 404 |
| `GET` | `/api/v1/despesas/total` | Retorna o total gasto | 200, 401 |
| `GET` | `/api/v1/despesas/total-por-categoria` | Retorna o total de cada categoria | 200, 401 |
| `DELETE` | `/api/v1/despesas/{id}` | Exclui uma despesa | 204, 400, 401, 404 |

### Exemplo de requisição

`POST /api/v1/despesas`

```json
{
  "descricao": "Saco de farinha 25kg",
  "valor": 142.90,
  "categoria": "MERCADORIAS",
  "data": "2026-12-01",
  "fornecedor": "Moinho Santa Clara"
}
```

### Regras de validação

- Descrição obrigatória, até 150 caracteres
- Valor obrigatório, maior que zero e com no máximo 2 casas decimais
- Categoria obrigatória (`MERCADORIAS`, `CONTAS` ou `IMPREVISTOS`)
- Data obrigatória e **não pode ser futura**
- Fornecedor opcional, até 100 caracteres

### Formato padronizado de erro

Todos os erros seguem o mesmo formato:

```json
{
  "status": 400,
  "erro": "Requisição inválida",
  "mensagem": "Dados inválidos",
  "detalhes": ["valor: O valor deve ser maior que zero"],
  "timestamp": "2026-12-01T12:00:00Z"
}
```

## Tecnologias

- **Java 21**
- **Spring Boot 4** (Web MVC, Data JPA, Validation)
- **Spring Security** com **JWT** (HS256)
- **PostgreSQL** em produção e **H2** em desenvolvimento
- **Flyway** para versionamento do banco
- **springdoc-openapi** (Swagger UI)
- **Lombok**
- **JUnit 5**, **Mockito** e **AssertJ** para testes
- **Docker** (build em múltiplos estágios), **Render** (aplicação) e **Neon** (banco) para o deploy
- **GitHub Actions** para integração contínua

## Arquitetura

Organização em camadas, cada uma com uma responsabilidade:

```
com.gabrielf.controle_gastos
├── config        configuração do OpenAPI
├── controller    camada HTTP (rotas, status, validação ativada)
├── dto           objetos de entrada e saída (records)
├── exception     exceções de negócio e tratamento global de erros
├── model         entidade Despesa e enum Categoria
├── repository    acesso ao banco (Spring Data JPA)
├── security      autenticação JWT e configuração do Spring Security
└── service       regras de negócio
```

### Principais decisões técnicas

- **`BigDecimal` para dinheiro**: `double` não representa certos decimais com exatidão. `BigDecimal` guarda o valor exato.
- **UUID como identificador**: evita ids sequenciais previsíveis na API. A geração ordenada por tempo ajuda o desempenho do índice.
- **DTOs separados da entidade**: o contrato da API não depende do modelo do banco, e o cliente não consegue enviar campos internos (como o `id`).
- **Validação na borda**: as regras ficam no DTO de entrada e são ativadas com `@Valid` no controller.
- **Flyway com `ddl-auto: validate`**: o schema é criado por migrations versionadas, e o Hibernate apenas confere se as entidades batem com as tabelas.
- **Profiles `dev` e `prod`**: H2 em memória no desenvolvimento, PostgreSQL no deploy. Credenciais e segredos vêm de variáveis de ambiente, nunca do código.
- **Autenticação para um único usuário**: o dono da padaria faz login com credenciais vindas de variáveis de ambiente. Não há tabela de usuários nem endpoint de cadastro, o que elimina a superfície de ataque do registro. A senha é comparada com BCrypt.
- **JWT stateless**: sem sessão no servidor e sem CSRF, já que o token vai no header `Authorization`.
- **Tratamento global de exceções**: um único `@RestControllerAdvice` converte exceções em respostas padronizadas. Detalhes internos ficam apenas no log.
- **Totais calculados no banco**: `SUM` e `GROUP BY` via JPQL, com `COALESCE` para não retornar `null` quando não há despesas.
- **Conexão direta com o Neon (sem pooler)**: o Flyway precisa de conexões de sessão, e o pool já é feito pelo HikariCP.

## Como rodar localmente

### Pré-requisitos

- JDK 21
- Git

Não é preciso instalar banco de dados: o profile `dev` usa H2 em memória.

### Passo a passo

```bash
git clone https://github.com/gbzadaf/controle-gastos.git
cd controle-gastos
./mvnw spring-boot:run
```

No Windows (PowerShell): `.\mvnw.cmd spring-boot:run`

A aplicação sobe em `http://localhost:8080`.

- Swagger: `http://localhost:8080/swagger-ui/index.html`
- Credenciais locais (profile `dev`): `admin` / `dev123`

### Executar os testes

```bash
./mvnw test
```

A suíte cobre repositório, serviços, controllers (com as regras reais de segurança) e um teste de integração que prova que o token emitido no login é aceito nas rotas protegidas.

Os testes também rodam automaticamente a cada push e pull request, via **GitHub Actions** (workflow em `.github/workflows/ci.yml`).

## Configuração de produção

O profile `prod` lê as configurações de variáveis de ambiente:

| Variável | Descrição |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DATABASE_URL` | URL JDBC do PostgreSQL (`jdbc:postgresql://host/banco?sslmode=require`) |
| `DATABASE_USER` | usuário do banco |
| `DATABASE_PASSWORD` | senha do banco |
| `APP_USER` | usuário de login da API |
| `APP_PASSWORD` | senha de login da API |
| `JWT_SECRET` | segredo para assinar os tokens (mínimo de 32 caracteres) |

A aplicação se recusa a iniciar se o `JWT_SECRET` tiver menos de 32 caracteres.

## Próximos passos

- Frontend (HTML, CSS e JavaScript) consumindo a API
- Refresh token
- Relatórios por período

## Autor

Desenvolvido por [@gbzadaf](https://github.com/gbzadaf).
