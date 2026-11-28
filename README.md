# Monitoramento Escolar

Sistema de monitoramento escolar — backend REST em **Spring Boot** que permite a professores e responsáveis acompanhar o desempenho dos alunos: frequência, notas, comportamento (ocorrências) e relatórios.

## Visão geral

O sistema tem dois lados:

- **Lado escolar** — cadastro da estrutura (anos letivos, cursos, séries, turmas, disciplinas, professores, alunos, matrículas) e registro de dados acadêmicos (frequência, avaliações/notas, ocorrências disciplinares).
- **Lado do responsável** — cadastro de responsáveis, vínculo com alunos e solicitação/recebimento de relatórios.

## Stack

| Tecnologia | Uso |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 4.1.2 | Framework |
| Spring Data JPA + Hibernate | Persistência (MySQL) |
| Spring Validation | Validação de DTOs (`@NotNull`, `@NotBlank`...) |
| Lombok | Boilerplate (`@Getter`, `@Setter`, `@Builder`...) |
| MySQL | Banco de dados |
| Maven | Build |

## Arquitetura

Cada módulo segue o mesmo padrão de camadas:

```
model/      -> Entidade JPA (@Entity, @Table, relacionamentos)
dto/        -> RequestDTO (entrada, com validações) e ResponseDTO (saída)
repository/ -> JpaRepository com derived queries
mapper/     -> @Component que converte DTO <-> Entity
service/    -> Interface + impl (@Service, @Transactional) com regra de negócio
controller/ -> @RestController com endpoints REST
```

**Regras do padrão:**

- Controller injeta a **interface** do service (nunca a impl).
- Service devolve sempre **DTO**, nunca entidade.
- Conversão DTO acontece **dentro** de `@Transactional` (evita `LazyInitializationException`).
- Unicidade de negócio validada no service via `existsBy...` do repository.
- Comentários detalhados em todos os arquivos explicando o "porquê".

## Módulos implementados

### Estrutura escolar (`instituto.estrutura`)

| Módulo | Pacote | O que faz |
|---|---|---|
| AnoLetivo | `anoletivo` | Anos letivos (ex: 2026) |
| Curso | `curso` | Cursos e suas séries |
| Turno | `turno` | Enum MANHA/TARDE/NOITE |

### Núcleo (`instituto`)

| Módulo | Pacote | O que faz |
|---|---|---|
| Turma | `turma` | Turmas ligadas a série + ano letivo + turno |
| Disciplina | `disciplina` | Disciplinas + vínculo TurmaDisciplina (N:N) |
| Professor | `professor` | Professores + vínculo ProfessorDisciplina |
| Aluno | `aluno` | Cadastro de alunos (CPF único) |
| Matricula | `matricula` | Matrícula aluno↔turma↔ano letivo (status) |
| Frequencia | `frequencia` | Presença/falta por dia (PRESENTE/FALTA/JUSTIFICADA) |
| Avaliacao | `avaliacao` | Avaliações + notas por matrícula |
| Ocorrencia | `ocorrencia` | Comportamento: ELOGIO/OBSERVACAO/ATENCAO/GRAVE |
| Responsavel | `responsavel` | Responsáveis + vínculo AlunoResponsavel (parentesco) |
| Relatorio | `relatorio` | Relatórios (DESEMPENHO/FREQUENCIA/COMPORTAMENTO/GERAL) + solicitações |

## Endpoints (principais)

Todos os controllers seguem o padrão CRUD. Exemplos:

```
POST   /alunos                     -> cria aluno
GET    /alunos/{id}                -> busca aluno
GET    /alunos/cpf/{cpf}           -> busca por CPF

POST   /matriculas                 -> cria matrícula
GET    /matriculas/aluno/{id}      -> matrículas do aluno
GET    /matriculas/turma/{id}      -> alunos da turma

POST   /frequencias                -> registra frequência
GET    /frequencias/matricula/{id} -> histórico do aluno
GET    /frequencias/turma/{id}/data/{data} -> chamada da turma

POST   /avaliacoes                 -> cria avaliação
POST   /notas                      -> lança nota
GET    /notas/matricula/{id}       -> notas do aluno

POST   /ocorrencias                -> registra ocorrência
GET    /ocorrencias/matricula/{id} -> ocorrências do aluno
GET    /ocorrencias/turma/{id}     -> ocorrências da turma

POST   /responsaveis               -> cria responsável
POST   /aluno-responsaveis         -> vincula responsável ao aluno
GET    /aluno-responsaveis/aluno/{id} -> responsáveis do aluno

POST   /relatorios                 -> cria relatório
GET    /relatorios/aluno/{id}      -> relatórios do aluno
GET    /relatorios/status/ENVIADO  -> relatórios enviados

POST   /solicitacoes-relatorio     -> responsável pede relatório
PATCH  /solicitacoes-relatorio/{id}/status/{status} -> atualiza status
```

> Lista completa: ver os `@RequestMapping` de cada controller em `instituto/`.

## Como rodar

### Pré-requisitos

- **Java 21** instalado
- **Maven** (ou use o wrapper `./mvnw` se existir)
- **MySQL** rodando localmente

### Passo a passo

1. **Clone/baixe o projeto**

2. **Crie o banco no MySQL**

   ```sql
   CREATE DATABASE monitoramento;
   ```

3. **Configure a conexão** em `src/main/resources/application.properties`:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/monitoramento?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=SUA_SENHA
   ```

   > O Hibernate está com `ddl-auto=update` — as tabelas são criadas
   > automaticamente na primeira execução. **Não precisa rodar SQL manual.**

4. **Compile e rode**

   ```bash
   mvn clean compile      # compila
   mvn spring-boot:run    # sobe o servidor na porta 8080
   ```

5. **Teste os endpoints** com Postman/Insomnia/curl:

   ```bash
   # Exemplo: criar um curso
   curl -X POST http://localhost:8080/cursos \
     -H "Content-Type: application/json" \
     -d '{"nome": "Ensino Fundamental", "descricao": "Anos iniciais"}'
   ```

   Ordem sugerida de cadastro para testar o fluxo completo:

   ```
   ano-letivo → curso → série → turma → disciplina
       → turma-disciplina → professor → professor-disciplina
       → aluno → matrícula → frequência/avaliação/nota/ocorrência
       → responsável → aluno-responsavel → relatório/solicitação
   ```

## Estrutura do projeto

```
src/main/java/com/monitoramento/escolar/projeto/
├── exceptions/          -> exceções customizadas + handler global
├── instituto/
│   ├── estrutura/
│   │   ├── anoletivo/    -> AnoLetivo (model, dto, repository, mapper, service, controller)
│   │   ├── curso/        -> Curso + Serie
│   │   └── turno/        -> enum Turno
│   ├── turma/            -> Turma
│   ├── disciplina/       -> Disciplina + TurmaDisciplina
│   ├── professor/        -> Professor + ProfessorDisciplina
│   ├── aluno/            -> Aluno
│   ├── matricula/        -> Matricula + StatusMatricula
│   ├── frequencia/       -> Frequencia + StatusFrequencia
│   ├── avaliacao/        -> Avaliacao + Nota + TipoAvaliacao
│   ├── ocorrencia/       -> Ocorrencia + TipoOcorrencia
│   ├── responsavel/      -> Responsavel + AlunoResponsavel
│   └── relatorio/        -> Relatorio + SolicitacaoRelatorio + enums
└── MonitoramentoApplication.java
```

## Pendências / próximos passos

- [ ] **Spring Security** — autenticação + roles (`PROFESSOR`, `RESPONSAVEL`, `ADMIN`)
- [ ] **Geração automática de relatório** — hoje o `conteudo` é texto livre; pode ser gerado a partir de notas/faltas/ocorrências
- [ ] **Notificação ao responsável** — email/WhatsApp quando relatório é enviado
- [ ] Testes unitários e de integração
- [ ] Paginação nas listagens grandes

## Convenções

- **DTOs são `record`** — imutáveis, com validação Jakarta
- **Enums persistidos como STRING** — `@Enumerated(EnumType.STRING)`
- **Relacionamentos `FetchType.LAZY`** — sempre
- **Exceções de negócio** — `RecursoNaoEncontradoException` (404), `RegraNegocioException` (400)
- **Sem lógica no controller** — só HTTP ↔ DTO ↔ service
