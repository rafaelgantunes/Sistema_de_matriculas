# 📐 Histórico de versões dos modelos UML

Este documento registra as versões dos modelos produzidos ao longo do LAB03 e as modificações
feitas para o funcionamento adequado do software, comparando o modelo inicial com o implementado.

| Versão | Pasta | Conteúdo | Momento |
|---|---|---|---|
| **v1** | [`diagramas/v1`](diagramas/v1) | Casos de uso e diagrama de classes de **análise** | Modelo de Análise (a partir da descrição do Product Owner) |
| **v2** | [`diagramas/v2`](diagramas/v2) | Casos de uso, diagrama de classes de **projeto**, arquitetura e sequências | Projeto Estrutural + Implementação do protótipo |
| **v3** | [`diagramas/v3`](diagramas/v3) | Casos de uso, classes, **diagrama de pacotes UML**, arquitetura e sequências revisados | Revisão do protótipo frente ao enunciado (versão atual) |

> Os diagramas de classes, arquitetura e sequência estão em [Mermaid](https://mermaid.js.org/) (`.mmd`) e
> foram exportados para `.svg`/`.png`. Os diagramas de casos de uso (notação UML com atores e elipses) são
> gerados por [`diagramas/gerar-casos-de-uso.mjs`](diagramas/gerar-casos-de-uso.mjs) (`node docs/diagramas/gerar-casos-de-uso.mjs`).
> O diagrama de pacotes é gerado por [`diagramas/gerar-pacotes.mjs`](diagramas/gerar-pacotes.mjs).
> Para registrar uma nova versão (ex.: após o feedback em aula), copie a pasta `v3` para `v4`, altere e
> acrescente uma linha nas tabelas deste documento.

---

## v2 → v3: Revisão frente ao enunciado

| # | Problema encontrado na v2 | Correção na v3 | Onde |
|---|---|---|---|
| 1 | As **alternativas** eram matrículas comuns: ocupavam vaga e eram cobradas. O enunciado fala em "4 disciplinas como **1ª opção** e mais 2 outras **alternativas**", ou seja, opções de reserva. | A alternativa nasce em **RESERVA** (não ocupa vaga nem é cobrada). No encerramento do período, cada alternativa substitui uma 1ª opção do aluno cuja disciplina foi cancelada, se a disciplina alternativa estiver ativa e com vaga; as demais ficam como **ALTERNATIVA_NAO_UTILIZADA**. | `StatusMatricula`, `TipoMatricula.statusInicial()`, `Matricula.efetivarAlternativa()/descartarAlternativa()`, `Oferta.alocarAlternativa()`, `CurriculoService.encerrarMatriculas()` |
| 2 | O curso tinha disciplinas, mas isso não influenciava a matrícula (o aluno podia se matricular em disciplina de outro curso). | O aluno só vê e só se matricula em disciplinas do **seu curso**. | `MatriculaService.listarOfertasDisponiveis()` e `matricular()` |
| 3 | O enunciado diz que a disciplina é ativada/cancelada "**no final do período de matrículas**", mas o encerramento dependia de a secretaria clicar no botão. | Novo componente **`EncerramentoAutomatico`** (`@Scheduled`): ao iniciar e a cada hora, encerra os currículos cuja data de fim já passou. A secretaria ainda pode encerrar manualmente. No caso de uso, o ator **Tempo** «sistema» dispara o UC09. | `EncerramentoAutomatico`, `Curriculo.periodoExpirado()` |
| 4 | Rota inexistente, método HTTP errado e conteúdo não-JSON retornavam **500** (erro interno). | Retornam **404**, **405** e **415** com mensagem em português. | `GlobalExceptionHandler` |
| 5 | Não havia como cadastrar novos usuários da secretaria (só o usuário da carga inicial). | Novo **UC16 Manter usuários da secretaria** (não permite excluir a si mesmo nem o último usuário). | `SecretarioService`, `SecretarioController`, aba "Usuários da secretaria" |
| 6 | O modelo de arquitetura era só um fluxograma (sem notação UML). | Novo **diagrama de pacotes UML** com as dependências reais entre os pacotes do back-end; o fluxograma ficou como visão geral. | `diagramas/v3/pacotes.svg` |

**Diagrama de classes (v2 → v3):** `StatusMatricula` ganhou `RESERVA` e `ALTERNATIVA_NAO_UTILIZADA`;
`TipoMatricula` ganhou `statusInicial()`; `Matricula` ganhou `VIGENTES`, `isVigente()`, `efetivarAlternativa()` e
`descartarAlternativa()`; `Oferta` ganhou `aceitaAlternativas()`, `possuiVagaParaAlternativa()` e `alocarAlternativa()`;
`Curriculo` ganhou `periodoExpirado(hoje)`.

**Casos de uso (v2 → v3):** UC02 passa a considerar o curso do aluno; UC03 explicita "4 de 1ª opção + 2 alternativas";
UC09 também é disparado pelo ator **Tempo**; novo UC16 Manter usuários da secretaria.

---

## v1 → v2: Casos de uso

| Mudança | Motivo |
|---|---|
| Ator **Usuário** generalizando Aluno, Professor e Secretaria em *Efetuar login* | Todos os usuários têm senha e precisam de login (requisito de autenticação). Remove associações duplicadas. |
| Novo **UC08 Abrir período de matrículas** e **UC09 Encerrar período de matrículas** | A regra "só fica ativa com 3 alunos **no final do período**" exige um evento explícito de encerramento, que consolida as disciplinas. |
| **UC09 «include» UC10** | Quando uma disciplina é cancelada no encerramento, os alunos não podem continuar sendo cobrados por ela. |
| **UC04 Cancelar matrícula «include» UC10** | O cancelamento também altera o valor a ser cobrado. |
| Novos **UC02 Consultar disciplinas ofertadas**, **UC05 Consultar matrículas e cobranças**, **UC15 Consultar cobranças** | Necessários para a usabilidade do protótipo (o aluno precisa ver as vagas antes de se matricular). |
| Novo **UC13 Manter cursos** | Cada curso tem nome, créditos e disciplinas; alguém precisa mantê-los (secretaria). |

## v1 → v2: Diagrama de classes

| # | v1 (análise) | v2 (projeto / código) | Motivo |
|---|---|---|---|
| 1 | `Disciplina` com `ativa` e `qtdAlunos` | `Disciplina` (catálogo) **+** `Oferta` (disciplina ofertada em um semestre, com professor, status e total de matriculados) | A mesma disciplina é ofertada em vários semestres; a contagem de alunos e o status (ativa/cancelada) pertencem ao semestre, não à disciplina. |
| 2 | `Curriculo` com datas soltas | `Curriculo` com `StatusCurriculo` e `PeriodoMatricula` (embutido) | Controla o ciclo **em elaboração → matrículas abertas → encerradas** e valida se a data atual está no período. |
| 3 | `boolean ativa` | `StatusOferta` = `ABERTA`, `LOTADA`, `ATIVA`, `CANCELADA` | Representa também a regra das **60 vagas** (lotada = inscrições encerradas). |
| 4 | `Matricula.obrigatoria: boolean` | `TipoMatricula` (`OBRIGATORIA` = 4, `OPTATIVA` = 2) com o limite por semestre | O limite fica junto do tipo; evita números mágicos no serviço. |
| 5 | Cancelar = apagar a matrícula | `StatusMatricula` = `ATIVA`, `CANCELADA`, `DISCIPLINA_CANCELADA` | Mantém o histórico do aluno e diferencia o cancelamento feito pelo aluno do cancelamento da disciplina. |
| 6 | Métodos de negócio em `Aluno`, `Professor`, `Secretaria` | Regras nas entidades (`Oferta.registrarMatricula()`, `Oferta.consolidar()`, `Curriculo.permiteMatricula()`...) e orquestração em *services* (`MatriculaService`, `CurriculoService`...) | Separação em camadas (Controller → Service → Repository), exigida pelo Spring Boot e pela arquitetura. |
| 7 | `SistemaCobrancas` concreto | Interface `SistemaCobrancas` + `SistemaCobrancasSimulado`, `Cobranca` e `ItemCobranca` | O sistema de cobranças é **externo**; a interface isola a integração e permite trocar a simulação por uma API real. |
| 8 | `Usuario.autenticar(login, senha)` | `Usuario.validarSenha(senha, PasswordEncoder)` + `AuthService` + `TokenService` (JWT) | Senhas guardadas como hash **BCrypt**; login gera um token JWT usado nas demais requisições. |
| 9 | `Secretaria` (classe) | `Secretario` (entidade) e `Perfil.SECRETARIA` | Distingue a pessoa (documento no MongoDB) do perfil de acesso. |
| 10 | Associações por referência a objetos | Referências por **id** (`cursoId`, `ofertaId`, `alunoId`...) | Modelo de documentos do MongoDB; cada entidade é uma coleção. |
| 11 | — | `Oferta.versao` (`@Version`) | Controle de concorrência otimista: duas matrículas simultâneas não ultrapassam 60 alunos. |
| 12 | — | `Curso.disciplinaIds`, `Aluno.cursoId` | "Cada curso é constituído por diversas disciplinas" e o aluno pertence a um curso. |
