# Changelog

Todas as mudanças relevantes deste projeto são documentadas neste arquivo.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/)
e o projeto adota o [Versionamento Semântico](https://semver.org/lang/pt-BR/).

## [Unreleased]

### Added

- Infraestrutura de qualidade: commitlint, hooks git versionados (`.githooks/`),
  Checkstyle, PMD, JaCoCo, workflow de CI e template de pull request.
- Testes de caracterização do `ClimaService` (todas as faixas de temperatura),
  testes unitários dos services e testes `@WebMvcTest` dos controllers.

### Changed

- Checkstyle passa a ser bloqueante no CI e no pre-commit, e o JaCoCo
  exige pelo menos 50% de cobertura de linhas e de branches.
- README reescrito com instruções de execução, testes, hooks e estrutura.
- Injeção de dependências por construtor em services e controllers, com
  `RestTemplate` registrado como bean (S15).
- Chamada e parse do OpenWeather extraídos para `OpenWeatherClient`, que
  devolve um `CondicaoClimatica` e sinaliza falhas com
  `ClimaIndisponivelException`; o `catch (Exception)` genérico foi removido
  (S08, S09, S10).
- Limites de temperatura nomeados como constantes e faixas representadas
  por `FaixaTemperatura` (S03).
- `tipo` e `atividade` convertidos para os enums `TipoProducao` e
  `Atividade`, com os sinônimos aceitos (S04).
- Regras de recomendação reescritas com o padrão Strategy: uma
  `RegraRecomendacao` por atividade, escolhida pelo `RecomendacaoService`.
  Os switches aninhados (CCN 18) foram removidos (S01, S02, S05).
- Avaliação de clima extraída para `AvaliadorClima` (S08).
- **Contrato da API**: `/usuarios` e `/consultas` respondem com DTOs.
  A senha do usuário não aparece mais nas respostas e a consulta traz
  `usuarioId` no lugar do objeto `usuario` (S13).
- Services sinalizam recurso inexistente com `RecursoNaoEncontradoException`,
  convertida em 404 por um `@RestControllerAdvice`. O 404 de usuário agora
  traz a mensagem no corpo (S07).
- DTOs de clima convertidos em `record` e movidos para o pacote `dto` (S11, S13).
- `ConsultaClima` criada por métodos de fábrica (`deRecomendacao`,
  `deAvaliacao`) em vez de construtores ambíguos (S06).
- `/historico` lê direto do `ConsultaClimaService` e responde no mesmo
  formato de `/consultas` (S14).
- Pacote base renomeado de `com.AgriPecu.AgriPecu` para `br.com.agripecu`.
- URL do OpenWeather configurável por `openweather.api.url` (S16).

### Removed

- Classe sem uso `HistoricoClima`, setters nunca chamados, `@EnableCaching`
  duplicado e comentários redundantes (S11, S12).

### Fixed

- `updateConsulta` e `deleteConsulta` invalidam todo o cache, e as listagens
  deixam de devolver dados antigos por até 60 s.
- A avaliação de clima passa a reconhecer "Chuva"/"Tempestade" com
  maiúsculas, como a regra de colheita já fazia.
- `tipo` ou `atividade` ausentes na requisição de `/clima` agora devolvem
  a mensagem de "não reconhecido" em vez de um erro interno.
- A aplicação sobe sem a variável `OPENWEATHER_API_KEY` definida (S16).
- Removido o dialeto PostgreSQL, que não correspondia ao banco H2 (S16).

## [0.0.1] - 2025-06-27

### Added

- Versão original da API AgriPecu (branch `original`), antes da refatoração.

[Unreleased]: https://github.com/cristhianbertan/cleancode-api-rest/compare/original...main
[0.0.1]: https://github.com/cristhianbertan/cleancode-api-rest/tree/original
