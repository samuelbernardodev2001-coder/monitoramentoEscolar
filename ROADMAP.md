# Monitoramento Escolar — Roadmap e Pendências

Documento de referência do que já está pronto e do que falta implementar.

---

## 1. O que JÁ está pronto

### Backend (Spring Boot)

Todos os módulos do domínio implementados com o padrão completo
(entity → DTO → repository → mapper → service → controller):

| Módulo | Status | Observações |
|---|---|---|
| AnoLetivo | ✅ Completo | CRUD em `/anos-letivos` |
| Curso + Série | ✅ Completo | `/cursos`, séries aninhadas em `/cursos/{id}/series` |
| Turno | ✅ Enum | MANHA / TARDE / NOITE |
| Turma | ✅ Completo | `/turmas` |
| Disciplina | ✅ Completo | `/disciplinas` |
| TurmaDisciplina | ✅ Completo | vínculo N:N `/turma-disciplinas` |
| Professor | ✅ Completo | `/professores` |
| ProfessorDisciplina | ✅ Completo | `/professor-disciplinas` |
| Aluno | ✅ Completo | `/alunos` (CPF único) |
| Matricula | ✅ Completo | `/matriculas` (StatusMatricula) |
| Frequencia | ✅ Completo | `/frequencias` (PRESENTE/FALTA/FALTA_JUSTIFICADA) |
| Avaliacao | ✅ Completo | `/avaliacoes` |
| Nota | ✅ Completo | `/notas` |
| Ocorrencia | ✅ Completo | `/ocorrencias` (ELOGIO/OBSERVACAO/ATENCAO/GRAVE) |
| Responsavel | ✅ Completo | `/responsaveis` |
| AlunoResponsavel | ✅ Completo | `/aluno-responsaveis` (com parentesco) |
| Relatorio | ✅ Completo | `/relatorios` (RASCUNHO/ENVIADO/LIDO) |
| SolicitacaoRelatorio | ✅ Completo | `/solicitacoes-relatorio` (PENDENTE→ATENDIDA) |

### Frontend (HTML/CSS/JS)

SPA em `src/main/resources/static/` servida pelo próprio Spring Boot:

- Tela de login visual (perfil Admin/Professor/Responsável)
- Sidebar + topbar + roteador por hash
- 9 views: Dashboard, Alunos, Frequência, Notas, Ocorrências,
  Relatórios, Solicitações, Responsáveis, Estrutura Escolar
- Modais, toasts, badges de status, busca, filtros
- Consome a API REST real

### Infra

- `mvn compile` passa sem erros
- MySQL configurado (`ddl-auto=update` cria as tabelas)
- README.md com documentação completa

---

## 2. O que FALTA — Backend

### 2.1 Spring Security + Autenticação (MAIOR PENDÊNCIA)

Hoje **todos os endpoints estão abertos** — qualquer um acessa tudo.

**Tarefas:**

- [ ] Adicionar `spring-boot-starter-security` no `pom.xml`
- [ ] Criar entidade `Usuario` (email único, senhaHash, role)
  - Roles: `ADMIN`, `PROFESSOR`, `RESPONSAVEL`
  - Vínculo opcional com `Professor` e/ou `Responsavel`
- [ ] `POST /auth/login` → retorna JWT
- [ ] `POST /auth/register` → cadastro público de responsável
- [ ] `SecurityConfig` — libera `/auth/**` e arquivos estáticos
- [ ] Filtro JWT validando token em cada request
- [ ] `@PreAuthorize` nos controllers por role:
  - PROFESSOR → frequencia, nota, ocorrencia, relatorio (criar)
  - RESPONSAVEL → solicitacao-relatorio, relatorio (só do filho)
  - ADMIN → tudo
- [ ] Seeder com usuários de teste (admin@, professor@, responsavel@)

### 2.2 Workflow de aprovação de matrícula

Fluxo desejado: responsável cadastra matrícula → escola aprova →
responsável passa a ver os dados do filho.

- [ ] Adicionar `PENDENTE` ao enum `StatusMatricula`
- [ ] Matrícula criada por responsável nasce `PENDENTE`
- [ ] Endpoint de aprovação (ADMIN/PROFESSOR): `PATCH /matriculas/{id}/aprovar`
- [ ] Matrícula só fica visível pro responsável quando `ATIVO`

### 2.3 Vínculo responsável-filho com convite

Hoje `AlunoResponsavel` é direto. Precisa de controle de acesso:

- [ ] Adicionar `status` (PENDENTE/ATIVO/REVOGADO) e `tipo`
  (TITULAR/CONVIDADO) em `AlunoResponsavel`
- [ ] **TITULAR** — quem matriculou o filho
- [ ] **CONVIDADO** — mãe/pai separado, precisa de aprovação
- [ ] Endpoint de convite: titular convida outro responsável
- [ ] Endpoint de aceite: convidado aceita → vira ATIVO
- [ ] Endpoint de revogação: titular revoga acesso
- [ ] Um responsável pode ter N filhos → vê todos os vínculos ativos

### 2.4 Escopo de dados por responsável

**Regra crítica:** responsável só acessa dados dos próprios filhos.

- [ ] `GET /alunos` → filtrar por vínculos ativos do responsável logado
- [ ] `GET /notas/matricula/{id}` → validar que a matrícula é de aluno vinculado
- [ ] `GET /frequencias/...` → mesma validação
- [ ] `GET /ocorrencias/...` → mesma validação
- [ ] `GET /relatorios/aluno/{id}` → mesma validação
- [ ] `GET /solicitacoes-relatorio/responsavel/{id}` → só o próprio id
- [ ] Implementar via `ResponsavelContext` ou método no service
  que injeta os `alunoIds` permitidos do usuário logado

### 2.5 Geração automática de relatório

Hoje `Relatorio.conteudo` é texto livre. Falta gerar automaticamente:

- [ ] Serviço que monta texto a partir de:
  - Notas do aluno (média por disciplina, comparativo com turma)
  - Frequência (percentual de presença, faltas)
  - Ocorrências (contagem por tipo, últimas ocorrências)
- [ ] Endpoint `POST /relatorios/gerar` que recebe `alunoId` + `tipo`
  e monta o conteúdo automaticamente
- [ ] Professor pode editar o rascunho antes de enviar

### 2.6 Notificações

- [ ] Email pro responsável quando relatório é enviado
- [ ] Email/WhatsApp quando solicitação é atendida
- [ ] Lembrete de matrícula pendente de aprovação

### 2.7 Bugs conhecidos

- [ ] `CursoResponseDTO` pode dar NPE se `series` for null
- [ ] `listarPaginado` de curso sem JOIN FETCH (LazyInitialization)
- [ ] Falta paginação nas listagens grandes (alunos, matriculas)

---

## 3. O que FALTA — Frontend

### 3.1 Autenticação real

- [ ] Trocar login fake por chamada real ao `POST /auth/login`
- [ ] Guardar JWT no localStorage e enviar no header `Authorization`
- [ ] Tratar 401 → redirecionar pro login
- [ ] Tela de registro de responsável (`/auth/register`)

### 3.2 Telas novas necessárias

- [ ] **Meus Filhos** (responsável) — lista dos alunos vinculados
- [ ] **Fila de Aprovação** (admin/professor) — matrículas pendentes
- [ ] **Convites** — enviar/aceitar/revogar acesso de responsáveis
- [ ] **Perfil** — dados do usuário logado, troca de senha
- [ ] **Boletim completo** — notas + frequência + ocorrências por aluno

### 3.3 Melhorias de UX

- [ ] Gráficos (Chart.js) — frequência por mês, notas por disciplina
- [ ] Filtros avançados — por período, turma, disciplina
- [ ] Exportar PDF/Excel dos relatórios
- [ ] Notificações in-app (sino no topbar)
- [ ] Responsividade mobile (sidebar off-canvas)

---

## 4. Ordem sugerida de implementação

```
ETAPA 1 — Fundação de segurança
  └── Spring Security + Usuario + JWT + roles
  └── Seeder com usuários de teste
  └── Frontend: login real + token no header

ETAPA 2 — Workflow de aprovação
  └── StatusMatricula.PENDENTE
  └── Aprovação de matrícula pela escola
  └── AlunoResponsavel com status/tipo
  └── Convite e aceite de acesso

ETAPA 3 — Escopo de dados
  └── Filtrar queries por responsável logado
  └── Validar acesso em todos os endpoints de aluno

ETAPA 4 — Inteligência
  └── Geração automática de relatório
  └── Notificações por email
  └── Gráficos e exportação
```

---

## 5. Decisões pendentes

| Pergunta | Opções |
|---|---|
| Autenticação | JWT (stateless) ou sessão? |
| Matrícula por responsável | Responsável cadastra aluno+matrícula ou só solicita? |
| Aprovação de matrícula | Quem aprova — admin, professor ou secretaria? |
| Convite de acesso | Por email, WhatsApp ou link? |
| Relatório automático | Gerado por sistema ou sempre revisado por professor? |
| Notificações | Email, WhatsApp, push ou só in-app? |

---

## 6. Como testar hoje (sem auth)

```bash
# 1. Criar banco
mysql -u root -p -e "CREATE DATABASE monitoramento;"

# 2. Configurar senha em application.properties
# 3. Rodar
mvn spring-boot:run

# 4. Abrir no navegador
http://localhost:8080

# 5. Login fake — qualquer email/senha funciona
# 6. Cadastrar dados na ordem:
#    ano-letivo → curso → série → turma → disciplina
#    → turma-disciplina → professor → professor-disciplina
#    → aluno → matrícula → frequência/nota/ocorrência
#    → responsável → aluno-responsavel → relatório/solicitação
```
