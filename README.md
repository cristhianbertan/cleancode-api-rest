# AgriPecu: clima e recomendações para agropecuária (API REST)

API REST que consulta o clima atual de uma cidade no
[OpenWeather](https://openweathermap.org/current) e devolve recomendações para
atividades de **agricultura** (colheita, plantio, aragem, pulverização) e
**pecuária** (pastoreio, manejo, reprodução, produção de leite). Cada consulta
fica registrada e pode ser vista depois como histórico.

Este repositório é o projeto final da disciplina de Clean Code: a branch
`original` guarda a versão antes da refatoração, e a `main` guarda a versão
refatorada. Veja o [CHANGELOG](CHANGELOG.md) e a pasta [`docs/`](docs/).

## Stack

Java 17, Spring Boot 3.4 (Web, Data JPA, Cache), H2 em memória, Caffeine,
Jackson e Maven (com o wrapper `mvnw`). Testes com JUnit 5, Mockito e MockMvc,
cobertura com JaCoCo e lint com Checkstyle e PMD.

## Como executar

Pré-requisitos: JDK 17+ e uma chave gratuita do OpenWeather.

```bash
export OPENWEATHER_API_KEY=sua_chave   # veja .env.example
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`, e o console do H2 fica em `/h2-console`.
Sem a chave, a aplicação inicia normalmente, mas as consultas de clima
respondem `Indisponível`.

## Testes, cobertura e lint

```bash
./mvnw verify
```

Esse comando roda os testes, gera o relatório do JaCoCo em
`target/site/jacoco/index.html`, falha se a cobertura de linhas ou de branches
ficar abaixo de 50%, roda o Checkstyle (bloqueante) e o PMD (só relatório).

## Hooks e commits

Os commits seguem [Conventional Commits](https://www.conventionalcommits.org/pt-br/),
validados pelo commitlint no hook `commit-msg` e no CI. Para ativar os hooks
versionados:

```bash
npm install                          # instala o commitlint
git config core.hooksPath .githooks  # commit-msg (commitlint) e pre-commit (Checkstyle)
```

A `main` recebe código só por pull request, com pelo menos 1 aprovação e o CI
verde (`.github/workflows/ci.yml`). Use o template de PR em
`.github/pull_request_template.md`.

## Estrutura

| Pacote (`br.com.agripecu`) | Responsabilidade |
|---|---|
| `controller` | Endpoints HTTP e `TratamentoErrosHandler` (erros para status HTTP) |
| `dto` | Contratos de entrada e saída da API (records) |
| `service` | Orquestração (`ClimaService`), avaliação (`AvaliadorClima`) e CRUDs |
| `service.recomendacao` | Uma `RegraRecomendacao` por atividade (Strategy) e o `RecomendacaoService` |
| `client` | `OpenWeatherClient` e `CondicaoClimatica` |
| `domain` | `TipoProducao`, `Atividade` e `FaixaTemperatura` |
| `model` / `repository` | Entidades JPA e repositórios Spring Data |
| `config` | Beans de cache (Caffeine, 60 s) e de HTTP (`RestTemplate`) |
| `exception` | `RecursoNaoEncontradoException` |

## Endpoints

| Método e rota | Descrição |
|---|---|
| `POST /clima` | Condições atuais e recomendação para `tipo` e `atividade` |
| `POST /avaliar` | Diz se o clima da cidade está favorável para o campo |
| `GET /historico` | Todas as consultas e avaliações registradas |
| `GET/POST /usuarios`, `GET/PUT/DELETE /usuarios/{id}` | CRUD de usuários (a senha nunca aparece na resposta) |
| `GET/POST /consultas`, `GET/PUT/DELETE /consultas/{id}` | CRUD de consultas (com cache) |
| `GET /consultas/cidade/{cidade}`, `GET /consultas/usuario/{id}` | Filtros de consultas (com cache) |
| `GET /sobre` | Autores do projeto original |

Recurso inexistente responde `404` com a mensagem no corpo.

### Exemplo: `POST /clima`

```json
{ "cidade": "Criciúma", "tipo": "agricultura", "atividade": "colheita" }
```

```json
{
  "cidade": "Criciúma",
  "condicoesAtuais": "nublado, 23.75°C",
  "recomendacao": "Clima ideal para colheita. Aproveite o tempo seco."
}
```

Valores aceitos em `atividade`: `colheita`, `plantio`, `aragem` (ou
`preparo do solo`) e `pulverizacao` para agricultura; `pasto` (ou `pastoreio`),
`manejo` (ou `confinamento`), `reproducao` (ou `parto`) e `leite` (ou
`producao de leite`) para pecuária.

### Exemplo: `POST /avaliar`

```json
{ "cidade": "Criciúma" }
```

```json
{
  "cidade": "Criciúma",
  "clima": "nublado, 24.31°C",
  "avaliacao": "Clima favorável para atividades no campo."
}
```

## Equipe da refatoração

Alexandre Sartor Teixeira, Carine Ghisi Cadorin, Cristhian Cardoso Bertan e
Guilherme Zapelini da Rosa Schwan. O projeto original é de Cristhian Bertan
e colegas de outra disciplina (veja `GET /sobre`).
