## Descrição

Os limites de temperatura soltos no `ClimaService` (10, 15, 18, 20, 25, 28, 30, 32, 35) viram constantes com nome de domínio, e as faixas viram o objeto de valor `FaixaTemperatura` (fechada ou semiaberta). `tipo` e `atividade` deixam de ser `String` livre comparada com literais: passam a ser convertidos para os enums `TipoProducao` e `Atividade`, com os sinônimos aceitos ("aragem" ou "preparo do solo", por exemplo) e `Locale.ROOT`.

## Refatoração

| Item | Valor |
|---|---|
| Smell(s) (ID do dossiê) | S03 (Magic Numbers), S04 (Primitive Obsession) |
| Técnica do catálogo (Fowler) | Replace Magic Literal, Introduce Value Object (`FaixaTemperatura`), Replace Primitive with Object (enums) |
| Grupo do catálogo | organização de dados |
| Mudança de comportamento? | sim, intencional: `tipo` ou `atividade` nulos agora devolvem "Sem recomendação específica..." ou "Atividade ... não reconhecida", em vez de erro interno. Os demais textos continuam idênticos (testes de caracterização sem alteração). |

## Checklist

- [x] ID do smell informado acima
- [x] Técnica aplicada informada acima
- [ ] Testes adicionados ou atualizados (`./mvnw test` verde): `FaixaTemperaturaTest`, `TipoProducaoTest`, `AtividadeTest` e 2 testes de entrada nula no `ClimaServiceTest`
- [ ] Lint sem novas violações (`./mvnw checkstyle:check`)
- [ ] Cobertura não diminuiu (relatório JaCoCo do CI)
- [x] `CHANGELOG.md` atualizado em `[Unreleased]`
- [x] Commits seguem Conventional Commits

## Uso de IA

Claude Opus 5.5 (Anthropic) gerou a proposta de alterações e de testes. O código foi revisado por Carine (autora) e Cristhian (revisor) antes do merge.

## Evidências

- CI: <link da execução do GitHub Actions>
- Os testes de caracterização do PR 02 passam sem nenhuma expectativa alterada.