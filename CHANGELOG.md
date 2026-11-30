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
<<<<<<< HEAD
=======

### Changed

- Injeção de dependências por construtor em services e controllers, com
  `RestTemplate` registrado como bean (S15).
- URL do OpenWeather configurável por `openweather.api.url` (S16).

### Fixed

- A aplicação sobe sem a variável `OPENWEATHER_API_KEY` definida (S16).
- Removido o dialeto PostgreSQL, que não correspondia ao banco H2 (S16).
>>>>>>> main

### Changed

- URL do OpenWeather configurável por `openweather.api.url` (S16).

### Fixed

- A aplicação sobe sem a variável `OPENWEATHER_API_KEY` definida (S16).
- Removido o dialeto PostgreSQL, que não correspondia ao banco H2 (S16).

## [0.0.1] - 2025-06-27

### Added

- Versão original da API AgriPecu (branch `original`), antes da refatoração.

[Unreleased]: https://github.com/cristhianbertan/cleancode-api-rest/compare/original...main
[0.0.1]: https://github.com/cristhianbertan/cleancode-api-rest/tree/original
