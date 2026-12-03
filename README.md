# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> LAB03 — Desenvolvimento e Integração de Aplicações Web (DIAW) · Engenharia de Software · PUC Minas.
> Sistema de matrículas de uma universidade: a secretaria gera o currículo de cada semestre, os alunos
> se matriculam em disciplinas e os professores consultam os alunos matriculados.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Este repositório contém a <b>modelagem</b> (casos de uso, histórias de usuário, diagrama de classes,
        diagrama de pacotes, arquitetura e sequência — em três versões) e o <b>protótipo funcional</b> do Sistema de
        Matrículas: back-end em <b>Spring Boot 4 / Java 25</b>, front-end em <b>React + Vite</b> e persistência no
        <b>MongoDB Atlas</b>, com <b>login obrigatório</b> (usuário e senha) para alunos, professores e secretaria.
        O sistema implementa as regras do Product Owner: 4 disciplinas como 1ª opção + 2 alternativas por aluno,
        período de matrículas, máximo de 60 e mínimo de 3 alunos por disciplina e notificação ao sistema de cobranças.
      </div>
    </td>
    <td>
      <div align="center"><span style="font-size: 64px">🎓</span></div>
    </td>
  </tr>
</table>

## 🚧 Status do Projeto

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.10-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT_+_BCrypt-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

✅ Protótipo funcional · ✅ Modelos UML v1, v2 e v3 · ✅ 24 testes unitários passando

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Modelagem (UML)](#-modelagem-uml)
  - [Diagrama de Casos de Uso](#diagrama-de-casos-de-uso)
  - [Diagrama de Classes](#diagrama-de-classes)
  - [Arquitetura e Diagrama de Pacotes](#-arquitetura)
  - [Diagramas de Sequência](#diagramas-de-sequência)
  - [Versões dos modelos](#versões-dos-modelos)
  - [Alinhamento modelo × código](#alinhamento-modelo--código)
- [Regras de Negócio](#-regras-de-negócio)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Instalação e Execução](#-instalação-e-execução)
- [Deploy](#-deploy)
- [API REST](#-api-rest)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
- 📄 **Enunciado:** LAB03 — Sistema de Matrículas (Canvas)
- 📐 **Modelos UML:** [`docs/diagramas`](docs/diagramas) · [histórico de versões](docs/historico-modelos.md)
- 🌐 **Demo online:** _(opcional — adicionar após o deploy)_

---

## 📝 Sobre o Projeto

Uma universidade pretende informatizar seu sistema de matrículas. A **secretaria** gera o currículo para
cada semestre e mantém as informações sobre disciplinas, professores, cursos e alunos. Cada **curso** tem um
nome, um número de créditos e é constituído por diversas disciplinas.

Durante o **período de matrículas**, o **aluno** acessa o sistema para se matricular em até **4 disciplinas
como 1ª opção (obrigatórias)** e **2 alternativas (optativas)**, ou para cancelar matrículas. As alternativas
funcionam como **reserva**: se uma disciplina de 1ª opção for cancelada, uma alternativa é usada no lugar dela.
Uma disciplina aceita no máximo **60 alunos** (ao atingir esse número, as inscrições são encerradas) e só
**fica ativa** no semestre seguinte se, ao final do período, tiver **pelo menos 3 alunos**; caso contrário,
é **cancelada**.

Após cada inscrição, o **Sistema de Cobranças** é notificado para que o aluno seja cobrado pelas disciplinas
do semestre. Os **professores** consultam os alunos matriculados em cada disciplina. Todos os usuários fazem
**login com senha**.

---

## ✨ Funcionalidades Principais

- 🔐 **Login obrigatório** para alunos, professores e secretaria (senha com hash BCrypt, sessão por token JWT, rotas protegidas por perfil).
- 📅 **Currículo semestral:** a secretaria cria o semestre, define o período de matrículas e inclui as disciplinas ofertadas com seus professores.
- 🚦 **Período de matrículas:** abertura pela secretaria; encerramento **manual ou automático** após a data de fim. No encerramento, disciplinas com ≥ 3 alunos ficam **ativas** e as demais são **canceladas**.
- 📝 **Matrícula do aluno:** apenas disciplinas do **seu curso**; 4 de 1ª opção (ocupam vaga na hora) + 2 alternativas (reserva), vagas em tempo real (x/60), cancelamento durante o período e histórico.
- 🔁 **Alternativas:** no encerramento, substituem automaticamente as 1ª opções canceladas, se houver vaga.
- 💳 **Sistema de Cobranças:** notificado a cada matrícula, cancelamento e no encerramento; cobra só as disciplinas que o aluno vai cursar.
- 👩‍🏫 **Professor:** lista suas disciplinas por semestre e os alunos matriculados em cada uma.
- 🗂️ **Cadastros (secretaria):** alunos, professores, cursos, disciplinas e usuários da secretaria.
- 🌱 **Dados de demonstração** carregados automaticamente na primeira execução.

---

## 📖 Histórias de Usuário

> Formato: *Como* **ator**, *quero* **ação**, *para* **benefício**. Cada história indica o caso de uso relacionado.

### Autenticação
**US01 — Login** (UC01)
Como **usuário do sistema (aluno, professor ou secretaria)**, quero **entrar com meu usuário e senha**, para **acessar apenas as funcionalidades do meu perfil**.
- [x] Usuário ou senha inválidos exibem "Usuário ou senha inválidos." e não dão acesso.
- [x] Após o login, cada perfil é levado à sua página (aluno, professor, secretaria).
- [x] Um usuário não acessa páginas nem endpoints de outro perfil (HTTP 403).
- [x] A senha nunca é armazenada em texto puro (BCrypt).

### Aluno
**US02 — Consultar disciplinas ofertadas** (UC02)
Como **aluno**, quero **ver as disciplinas do meu curso ofertadas no semestre, com professor, créditos, valor e vagas**, para **decidir em quais me matricular**.
- [x] Mostra apenas as ofertas do currículo com matrículas abertas e que pertencem ao curso do aluno.
- [x] Exibe a ocupação (x/60) e a situação (aberta/lotada).

**US03 — Matricular-se em disciplinas** (UC03)
Como **aluno**, quero **escolher até 4 disciplinas como 1ª opção e 2 como alternativas**, para **montar meu semestre e ter opções de reserva**.
- [x] Só é possível dentro do período de matrículas aberto pela secretaria.
- [x] Só é possível em disciplinas do curso do aluno.
- [x] O sistema impede a 5ª disciplina de 1ª opção e a 3ª alternativa.
- [x] O sistema impede matrícula duplicada na mesma disciplina.
- [x] A 1ª opção ocupa a vaga na hora; disciplina com 60 alunos fica **lotada** e não aceita novas 1ª opções.
- [x] A alternativa fica em **reserva** (não ocupa vaga nem é cobrada) e pode ser escolhida mesmo em disciplina lotada.
- [x] O Sistema de Cobranças é notificado após a matrícula.

**US04 — Cancelar matrícula** (UC04)
Como **aluno**, quero **cancelar uma matrícula feita anteriormente**, para **trocar de disciplina durante o período**.
- [x] Só é possível durante o período de matrículas.
- [x] Cancelar uma 1ª opção libera a vaga (uma disciplina lotada volta a aceitar inscrições).
- [x] A matrícula fica no histórico como "Cancelada" e a cobrança é atualizada.

**US05 — Consultar matrículas e cobranças** (UC05)
Como **aluno**, quero **ver minhas matrículas, o histórico e o valor cobrado no semestre**, para **acompanhar minha situação**.
- [x] Exibe contadores "1ª opção x/4" e "alternativas y/2" e a situação de cada matrícula (ativa/reserva).
- [x] Exibe a cobrança com o valor de cada disciplina e o total.
- [x] Após o encerramento, o histórico mostra disciplinas canceladas e alternativas utilizadas ou não.

### Professor
**US06 — Consultar alunos matriculados** (UC06)
Como **professor**, quero **ver os alunos matriculados em cada disciplina que leciono**, para **conhecer minhas turmas**.
- [x] Lista apenas as disciplinas do professor autenticado, agrupadas por semestre.
- [x] Mostra nome, número de matrícula, e-mail e tipo de matrícula dos alunos.
- [x] O professor não consegue consultar disciplinas de outros professores.

### Secretaria
**US07 — Gerar currículo do semestre** (UC07)
Como **secretaria**, quero **criar o currículo de um semestre e incluir as disciplinas ofertadas com seus professores**, para **disponibilizá-las aos alunos**.
- [x] O semestre é único (formato AAAA/1 ou AAAA/2) e tem um período de matrículas (início ≤ fim).
- [x] Uma disciplina não pode ser ofertada duas vezes no mesmo semestre.
- [x] Uma oferta só pode ser removida se não tiver alunos matriculados.

**US08 — Abrir período de matrículas** (UC08)
Como **secretaria**, quero **abrir as matrículas de um currículo**, para **que os alunos possam se inscrever**.
- [x] Só abre currículos em elaboração e com pelo menos uma disciplina.
- [x] Apenas um semestre pode estar com matrículas abertas por vez.

**US09 — Encerrar período de matrículas** (UC09, UC10)
Como **secretaria**, quero **que o período de matrículas seja encerrado ao final do prazo**, para **definir quais disciplinas vão ocorrer no semestre seguinte**.
- [x] O encerramento acontece automaticamente após a data de fim do período (ator Tempo) ou manualmente pela secretaria.
- [x] Disciplinas com pelo menos 3 alunos ficam **ativas**; as demais são **canceladas**.
- [x] As 1ª opções das disciplinas canceladas ficam como "Disciplina cancelada".
- [x] Cada alternativa substitui uma 1ª opção cancelada do aluno, se a disciplina alternativa estiver ativa e com vaga; as demais ficam como "Alternativa não utilizada".
- [x] O Sistema de Cobranças é notificado novamente para os alunos afetados.
- [x] É exibido um resumo (ativas, canceladas, alternativas utilizadas e não utilizadas).

**US10 — Manter alunos, professores, cursos e disciplinas** (UC11–UC14)
Como **secretaria**, quero **cadastrar, editar e excluir alunos, professores, cursos e disciplinas**, para **manter as informações da universidade**.
- [x] Login único no sistema; matrícula do aluno e código da disciplina únicos.
- [x] Senha com no mínimo 6 caracteres (na edição, em branco mantém a atual).
- [x] Curso com nome, número de créditos e as disciplinas que o constituem.
- [x] Exclusões que quebrariam o histórico são impedidas (ex.: aluno com matrículas, disciplina já ofertada).

**US11 — Consultar cobranças** (UC15)
Como **secretaria**, quero **ver as cobranças enviadas ao Sistema de Cobranças**, para **conferir o que será cobrado de cada aluno**.
- [x] Lista semestre, aluno, disciplinas, valor total e data da última atualização.

**US12 — Manter usuários da secretaria** (UC16)
Como **secretaria**, quero **cadastrar outros funcionários da secretaria**, para **que eles também acessem o sistema com login e senha**.
- [x] Cadastro, edição e exclusão de usuários da secretaria.
- [x] Um usuário não pode excluir a si mesmo, e a secretaria precisa ter pelo menos um usuário.

---

## 📐 Modelagem (UML)

### Diagrama de Casos de Uso

![Diagrama de casos de uso v3](docs/diagramas/v3/casos-de-uso.svg)

| Ator | Casos de uso |
|---|---|
| **Usuário** (generalização) | UC01 Efetuar login |
| **Aluno** | UC02 Consultar disciplinas ofertadas do seu curso · UC03 Matricular-se · UC04 Cancelar matrícula · UC05 Consultar matrículas e cobranças |
| **Professor** | UC06 Consultar alunos matriculados por disciplina |
| **Secretaria** | UC07 Gerar currículo · UC08 Abrir período · UC09 Encerrar período · UC11–UC14 Manter alunos/professores/cursos/disciplinas · UC15 Consultar cobranças · UC16 Manter usuários da secretaria |
| **Tempo** «sistema» | UC09 Encerrar período (automaticamente, após a data de fim) |
| **Sistema de Cobranças** «sistema» | UC10 Notificar Sistema de Cobranças (incluído por UC03, UC04 e UC09) |

### Diagrama de Classes

![Diagrama de classes v3](docs/diagramas/v3/classes.svg)

Fonte: [`docs/diagramas/v3/classes.mmd`](docs/diagramas/v3/classes.mmd)

## 🏗 Arquitetura

Arquitetura em camadas, cliente-servidor: SPA React consome uma API REST stateless em Spring Boot,
protegida por JWT; a persistência usa Spring Data MongoDB no MongoDB Atlas. A integração com o sistema
externo de cobranças é isolada pela interface `SistemaCobrancas` (porta) e implementada por
`SistemaCobrancasSimulado` (adaptador), que registra a cobrança na coleção `cobrancas`.

**Diagrama de pacotes (UML)** — dependências reais entre os pacotes do back-end:

![Diagrama de pacotes v3](docs/diagramas/v3/pacotes.svg)

**Visão geral dos componentes** (front-end, back-end, banco e sistema externo):

<p align="center"><img src="docs/diagramas/v3/arquitetura.svg" alt="Arquitetura" width="520"/></p>

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Segurança | `config`, `security` | Filtro JWT, CORS, BCrypt, emissão de tokens |
| Apresentação (API) | `controller`, `dto` | Endpoints REST, validação de entrada, autorização por perfil (`@PreAuthorize`) |
| Negócio | `service`, `model` | Regras (limites, vagas, curso, período, alternativas, consolidação) e orquestração; encerramento agendado |
| Persistência | `repository` | Repositórios Spring Data MongoDB |
| Integração | `integration` | Notificação ao Sistema de Cobranças |
| Erros | `exception` | Respostas JSON padronizadas (400, 401, 403, 404, 405, 409, 415, 422) |

### Diagramas de Sequência

| Realizar matrícula | Encerrar período de matrículas |
|---|---|
| ![Sequência matrícula](docs/diagramas/v3/sequencia-matricula.svg) | ![Sequência encerramento](docs/diagramas/v3/sequencia-encerramento.svg) |

### Versões dos modelos

| Versão | Casos de uso | Classes | Outros |
|---|---|---|---|
| **v1** — análise inicial | [svg](docs/diagramas/v1/casos-de-uso.svg) | [svg](docs/diagramas/v1/classes.svg) · [fonte](docs/diagramas/v1/classes.mmd) | — |
| **v2** — primeira implementação | [svg](docs/diagramas/v2/casos-de-uso.svg) | [svg](docs/diagramas/v2/classes.svg) · [fonte](docs/diagramas/v2/classes.mmd) | [arquitetura](docs/diagramas/v2/arquitetura.svg) · [sequência matrícula](docs/diagramas/v2/sequencia-matricula.svg) · [sequência encerramento](docs/diagramas/v2/sequencia-encerramento.svg) |
| **v3** — revisão (atual) | [svg](docs/diagramas/v3/casos-de-uso.svg) | [svg](docs/diagramas/v3/classes.svg) · [fonte](docs/diagramas/v3/classes.mmd) | [pacotes](docs/diagramas/v3/pacotes.svg) · [arquitetura](docs/diagramas/v3/arquitetura.svg) · [sequência matrícula](docs/diagramas/v3/sequencia-matricula.svg) · [sequência encerramento](docs/diagramas/v3/sequencia-encerramento.svg) |

📄 As modificações entre as versões (e o motivo de cada uma) estão em **[docs/historico-modelos.md](docs/historico-modelos.md)**.

### Alinhamento modelo × código

| Elemento do modelo | Código |
|---|---|
| `Usuario` «abstract», `Aluno`, `Professor`, `Secretario`, `Perfil` | [`model/`](backend/src/main/java/br/pucminas/matriculas/model) |
| `Curso`, `Disciplina` | [`Curso.java`](backend/src/main/java/br/pucminas/matriculas/model/Curso.java), [`Disciplina.java`](backend/src/main/java/br/pucminas/matriculas/model/Disciplina.java) |
| `Curriculo`, `PeriodoMatricula`, `StatusCurriculo` | [`Curriculo.java`](backend/src/main/java/br/pucminas/matriculas/model/Curriculo.java), [`PeriodoMatricula.java`](backend/src/main/java/br/pucminas/matriculas/model/PeriodoMatricula.java) |
| `Oferta` (60 / 3 alunos, alternativas), `StatusOferta` | [`Oferta.java`](backend/src/main/java/br/pucminas/matriculas/model/Oferta.java) |
| `Matricula`, `TipoMatricula` (4 / 2), `StatusMatricula` (reserva, alternativa não utilizada...) | [`Matricula.java`](backend/src/main/java/br/pucminas/matriculas/model/Matricula.java), [`TipoMatricula.java`](backend/src/main/java/br/pucminas/matriculas/model/TipoMatricula.java), [`StatusMatricula.java`](backend/src/main/java/br/pucminas/matriculas/model/StatusMatricula.java) |
| `Cobranca`, `ItemCobranca` | [`Cobranca.java`](backend/src/main/java/br/pucminas/matriculas/model/Cobranca.java), [`ItemCobranca.java`](backend/src/main/java/br/pucminas/matriculas/model/ItemCobranca.java) |
| `SistemaCobrancas` «interface», `SistemaCobrancasSimulado` | [`integration/`](backend/src/main/java/br/pucminas/matriculas/integration) |
| Pacotes do diagrama de pacotes | [`br/pucminas/matriculas/`](backend/src/main/java/br/pucminas/matriculas) (um diretório por pacote) |
| Ator Tempo → UC09 | [`EncerramentoAutomatico.java`](backend/src/main/java/br/pucminas/matriculas/service/EncerramentoAutomatico.java) |

---

## 📏 Regras de Negócio

| Regra (Product Owner) | Onde está implementada |
|---|---|
| Até **4 disciplinas de 1ª opção** e **2 alternativas** por semestre | `TipoMatricula.limitePorSemestre` + `MatriculaService.matricular()` |
| Alternativas são **reservas**: substituem 1ª opções canceladas | `TipoMatricula.statusInicial()` (RESERVA) + `CurriculoService.encerrarMatriculas()` |
| Curso constituído por disciplinas: o aluno se matricula nas do **seu curso** | `MatriculaService.listarOfertasDisponiveis()` e `matricular()` |
| Matrícula e cancelamento **somente no período** de matrículas | `Curriculo.permiteMatricula(hoje)` (status aberto **e** data dentro de `PeriodoMatricula`) |
| Máximo de **60 alunos**; ao atingir, inscrições encerradas | `Oferta.registrarMatricula()` → `LOTADA`; `@Version` evita estouro com acessos simultâneos |
| Disciplina **ativa** só com **≥ 3 alunos** **ao final do período**; senão **cancelada** | `Oferta.consolidar()` chamado em `CurriculoService.encerrarMatriculas()`, disparado pela secretaria ou por `EncerramentoAutomatico` após a data de fim |
| Após a inscrição, o **sistema de cobranças é notificado** | `MatriculaService.notificarSistemaCobrancas()` → `SistemaCobrancas.notificarInscricao()` |
| Professores consultam **alunos matriculados** em cada disciplina | `ProfessorService.listarAlunosDaOferta()` (verifica se a oferta é do professor) |
| **Todos os usuários** têm senha validada no login | `Usuario.validarSenha()` (BCrypt) + `AuthService` + `TokenService` (JWT) |

**Decisões de projeto** (não especificadas pelo PO):
- O cancelamento de uma 1ª opção em disciplina **lotada** reabre as inscrições, pois volta a haver vaga.
- As alternativas são processadas **por ordem de inscrição**; cada uma substitui no máximo uma 1ª opção cancelada do mesmo aluno.
- A cobrança considera apenas as matrículas **ativas** (1ª opções e alternativas efetivadas) e é recalculada a cada alteração; uma notificação substitui a anterior do mesmo aluno/semestre.
- O Sistema de Cobranças é **simulado** (registro na coleção `cobrancas` + log). Para integrar a um sistema real basta outra implementação de `SistemaCobrancas`.
- A secretaria pode encerrar o período antes da data de fim (por exemplo, numa prorrogação/antecipação); se não o fizer, o sistema encerra automaticamente.

---

## 🛠 Tecnologias Utilizadas

**Front-end**
- React 19, React Router 7
- Vite 8
- CSS próprio (sem framework), `fetch` nativo

**Back-end**
- Java 25 (JDK 25)
- Spring Boot 4.0.10 — Web MVC, Validation, Security, OAuth2 Resource Server (JWT), Data MongoDB, Scheduling
- Apache Maven (Maven Wrapper incluso)
- JUnit 5 + Mockito

**Banco de dados / Infra**
- MongoDB Atlas (produção) — MongoDB 8 via Docker opcional para desenvolvimento local

---

## 🔧 Instalação e Execução

### Pré-requisitos
- **JDK 25** (`java -version`)
- **Node.js 20+** e npm (`node -v`)
- Conta no **MongoDB Atlas** (camada gratuita M0 é suficiente) — ou Docker para um MongoDB local
- Não é necessário instalar o Maven: use o wrapper `mvnw` / `mvnw.cmd`

### 1. Configurar o MongoDB Atlas
1. Crie um cluster gratuito em <https://cloud.mongodb.com>.
2. Em **Database Access**, crie um usuário e senha para o banco.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Database → Connect → Drivers**, copie a *connection string* e acrescente o nome do banco
   (`/sistema_matriculas`) antes do `?`:
   ```
   mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/sistema_matriculas?retryWrites=true&w=majority
   ```

### 2. Variáveis de ambiente

**Back-end** — copie `backend/.env.example` para `backend/.env` (arquivo ignorado pelo Git) e preencha:

| Variável | Descrição | Padrão |
|---|---|---|
| `MONGODB_URI` | Connection string do MongoDB Atlas | `mongodb://localhost:27017/sistema_matriculas` |
| `MONGODB_DATABASE` | Nome do banco | `sistema_matriculas` |
| `JWT_SECRET` | Segredo para assinar tokens (≥ 32 caracteres) | valor de desenvolvimento |
| `CORS_ORIGINS` | Origens do front-end autorizadas | `http://localhost:5173` |
| `SEED_ENABLED` | Carregar dados de demonstração se o banco estiver vazio | `true` |
| `PORT` | Porta da API | `8080` |

**Front-end** — opcional (`frontend/.env.local`):

| Variável | Descrição | Padrão |
|---|---|---|
| `VITE_API_URL` | URL da API em produção | vazio (em dev, o Vite faz proxy de `/api` para `localhost:8080`) |

### 3. Executar o back-end
```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```
A API sobe em `http://localhost:8080`. Na primeira execução, com o banco vazio, os dados de demonstração são criados.

### 4. Executar o front-end
```bash
cd frontend
npm install
npm run dev
```
Acesse `http://localhost:5173`.

### 👤 Usuários de demonstração

| Perfil | Usuário | Senha | Observação |
|---|---|---|---|
| Secretaria | `secretaria` | `secretaria123` | |
| Professor | `prof.ana`, `prof.carlos`, `prof.mariana` | `prof123` | |
| Aluno (Eng. de Software) | `aluno` | `aluno123` | Lucas Martins — começa **sem** matrículas |
| Aluno (Eng. de Software) | `beatriz`, `rafael`, `julia`, `pedro`, `camila` | `aluno123` | Já matriculados (alguns com alternativas) |
| Aluno (Ciência da Computação) | `gabriel`, `larissa` | `aluno123` | Já matriculados (veem só disciplinas do seu curso) |

> 💡 Roteiro para a apresentação:
> 1. Entre como `aluno`: só aparecem disciplinas de Engenharia de Software. Matricule-se em **Banco de Dados**
>    (que tem só 2 alunos) e em mais 3 como 1ª opção; escolha 2 **alternativas** (ficam em "Reserva").
> 2. Entre como `prof.mariana` e veja os alunos de Banco de Dados.
> 3. Como `secretaria`, encerre o período: Banco de Dados fica **ativa** (3 alunos), as disciplinas com menos de
>    3 alunos são **canceladas** e as alternativas de Camila e Gabriel **substituem** as 1ª opções canceladas.
> 4. Veja as cobranças atualizadas e o histórico de `camila` ou `aluno`.

### (Opcional) MongoDB local com Docker
```bash
docker compose up -d     # MongoDB em localhost:27017; não defina MONGODB_URI
```

---

## 🚀 Deploy

```bash
# Back-end: gera o JAR executável
cd backend && ./mvnw clean package
java -jar target/sistema-matriculas-0.0.1-SNAPSHOT.jar   # com MONGODB_URI, JWT_SECRET e CORS_ORIGINS definidas

# Front-end: gera os arquivos estáticos em frontend/dist
cd frontend && VITE_API_URL=https://sua-api.exemplo.com npm run build
```

---

## 🔌 API REST

Todas as rotas (exceto o login) exigem `Authorization: Bearer <token>`.

| Método | Rota | Perfil | Descrição |
|---|---|---|---|
| POST | `/api/auth/login` | público | Login → token JWT + dados do usuário |
| GET | `/api/auth/me` | todos | Usuário autenticado |
| GET | `/api/curriculos/aberto` | todos | Currículo com matrículas abertas (204 se não houver) |
| GET | `/api/ofertas/disponiveis` | ALUNO | Disciplinas do curso do aluno ofertadas no período aberto |
| GET | `/api/matriculas/minhas` | ALUNO | Matrículas do aluno (histórico) |
| POST | `/api/matriculas` | ALUNO | Matricular `{ofertaId, tipo: OBRIGATORIA \| OPTATIVA}` |
| DELETE | `/api/matriculas/{id}` | ALUNO | Cancelar matrícula |
| GET | `/api/cobrancas/minhas` | ALUNO | Cobranças do aluno |
| GET | `/api/professores/me/ofertas` | PROFESSOR | Disciplinas do professor |
| GET | `/api/professores/me/ofertas/{id}/alunos` | PROFESSOR | Alunos matriculados |
| GET/POST/PUT/DELETE | `/api/curriculos[/{id}]` | SECRETARIA | Manter currículos |
| POST | `/api/curriculos/{id}/abrir-matriculas` | SECRETARIA | Abrir período |
| POST | `/api/curriculos/{id}/encerrar-matriculas` | SECRETARIA | Encerrar período (consolida ofertas e alternativas) |
| GET/POST | `/api/curriculos/{id}/ofertas` | SECRETARIA | Listar/incluir disciplinas no currículo |
| DELETE | `/api/ofertas/{id}` | SECRETARIA | Remover oferta sem alunos |
| GET | `/api/ofertas/{id}/alunos` | SECRETARIA | Alunos de uma oferta |
| GET/POST/PUT/DELETE | `/api/alunos`, `/api/professores`, `/api/secretarios` | SECRETARIA | Manter alunos, professores e usuários da secretaria |
| GET · POST/PUT/DELETE | `/api/cursos`, `/api/disciplinas` | todos · SECRETARIA | Consultar · manter cursos e disciplinas |
| GET | `/api/cobrancas` | SECRETARIA | Todas as cobranças |

Exemplo:
```bash
curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"login":"aluno","senha":"aluno123"}'
# {"token":"eyJ...","expiraEmSegundos":28800,"usuario":{"id":"...","nome":"Lucas Martins","login":"aluno","perfil":"ALUNO", ...}}
```

Erros seguem o formato `{"status": 422, "mensagem": "Esta disciplina não faz parte do curso Engenharia de Software.", "campos": null, "timestamp": "..."}`.

---

## 📂 Estrutura de Pastas

```
.
├── README.md · LICENSE
├── docker-compose.yml               # MongoDB local opcional
├── docs/
│   ├── historico-modelos.md         # mudanças entre as versões dos modelos
│   ├── imagens/                     # capturas de tela do protótipo
│   └── diagramas/
│       ├── gerar-casos-de-uso.mjs   # gera os diagramas de casos de uso (SVG)
│       ├── gerar-pacotes.mjs        # gera o diagrama de pacotes (SVG)
│       ├── v1/                      # modelo de análise inicial
│       ├── v2/                      # primeira implementação
│       └── v3/                      # revisão (versão atual)
├── backend/                         # Spring Boot 4 · Java 25 · Maven
│   ├── pom.xml · mvnw · .env.example
│   └── src/
│       ├── main/java/br/pucminas/matriculas/
│       │   ├── config/              # SecurityConfig, DataSeeder
│       │   ├── security/            # TokenService (JWT)
│       │   ├── controller/          # endpoints REST
│       │   ├── dto/                 # objetos de entrada/saída da API
│       │   ├── service/             # regras de negócio, orquestração e encerramento automático
│       │   ├── model/               # entidades e enums (documentos MongoDB)
│       │   ├── repository/          # Spring Data MongoDB
│       │   ├── integration/         # Sistema de Cobranças (porta + adaptador)
│       │   └── exception/           # exceções e handler global
│       ├── main/resources/application.properties
│       └── test/java/...            # testes unitários (JUnit 5 + Mockito)
└── frontend/                        # React + Vite
    ├── index.html · vite.config.js · .env.example
    └── src/
        ├── api.js                   # cliente HTTP com JWT
        ├── auth/AuthContext.jsx     # sessão do usuário
        ├── components/              # Layout e componentes de UI
        └── pages/                   # Login, Aluno, Professor, Secretaria (abas)
```

---

## 🎥 Demonstração

| Login | Aluno — 1ª opções, alternativas e cobrança |
|---|---|
| ![Login](docs/imagens/01-login.png) | ![Aluno](docs/imagens/02-aluno-matriculas.png) |

| Professor — alunos matriculados | Secretaria — currículo do semestre |
|---|---|
| ![Professor](docs/imagens/03-professor.png) | ![Secretaria](docs/imagens/04-secretaria-curriculo.png) |

| Secretaria — encerramento do período | Secretaria — cobranças |
|---|---|
| ![Encerramento](docs/imagens/05-secretaria-encerramento.png) | ![Cobranças](docs/imagens/07-secretaria-cobrancas.png) |

---

## 🧪 Testes

```bash
cd backend
./mvnw test
```

24 testes unitários (JUnit 5 + Mockito, sem necessidade de banco):
- `OfertaTest` — limite de 60 alunos, reabertura após cancelamento, consolidação ativa/cancelada (mínimo de 3), alocação de alternativas.
- `CurriculoTest` — matrícula só com período aberto e dentro das datas; expiração do período; transições de status.
- `MatriculaServiceTest` — limites de 4 + 2, disciplina fora do curso, alternativa em reserva (não ocupa vaga), duplicidade, disciplina lotada, fora do período, cancelamento de 1ª opção e de alternativa, notificação ao Sistema de Cobranças e proteção contra cancelar matrícula de outro aluno.
- `CurriculoServiceTest` — encerramento: disciplina cancelada, alternativa substituindo a 1ª opção, alternativa não utilizada.

O fluxo completo (login dos três perfis, filtro por curso, 1ª opções e alternativas, cancelamento, encerramento
manual e automático, cadastro de usuários, respostas 404/405/415 e bloqueio de acesso entre perfis) também foi
verificado ponta a ponta no navegador.

---

## 🔗 Documentações utilizadas
- [Spring Boot](https://docs.spring.io/spring-boot/index.html)
- [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- [Spring Security — OAuth2 Resource Server (JWT)](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
- [React](https://react.dev/) · [Vite](https://vite.dev/)
- [Mermaid](https://mermaid.js.org/) (diagramas)
- [Conventional Commits](https://www.conventionalcommits.org/pt-br/)

---

## 👥 Autores

| 👤 Nome | :octocat: GitHub |
|---|---|
| Rafael Gomes Antunes de Oliveira | [@rafaelgantunes](https://github.com/rafaelgantunes) |

---

## 🤝 Contribuição
1. Faça um fork do projeto.
2. Crie uma branch: `git checkout -b feat/minha-feature`.
3. Faça commits seguindo o [Conventional Commits](https://www.conventionalcommits.org/pt-br/).
4. Envie a branch e abra um Pull Request.

---

## 🙏 Agradecimentos
- Curso de Engenharia de Software — PUC Minas.
- Prof. João Paulo Carneiro Aramuni, pela disciplina e pelo template de README.

---

## 📄 Licença
Projeto acadêmico distribuído sob a licença MIT — veja o arquivo [LICENSE](LICENSE).
