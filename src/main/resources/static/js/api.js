/* ============================================================
   API — wrapper de fetch pra todos os endpoints do backend
   Base URL relativa: funciona em qualquer porta/host
   ============================================================ */

const API = {
    baseUrl: '', // vazio = mesma origem (Spring Boot serve o static)

    /**
     * Método genérico de requisição.
     * @param {string} method - GET, POST, PUT, PATCH, DELETE
     * @param {string} path   - ex: '/alunos' ou '/alunos/1'
     * @param {object|null} body - corpo JSON (opcional)
     */
    async request(method, path, body = null) {
        const options = {
            method,
            headers: { 'Content-Type': 'application/json' }
        };
        if (body !== null) options.body = JSON.stringify(body);

        const response = await fetch(this.baseUrl + path, options);

        // 204 No Content -> sem body
        if (response.status === 204) return null;

        const data = await response.json().catch(() => null);

        if (!response.ok) {
            const msg = data?.message || data?.erro || `Erro ${response.status}`;
            throw new Error(msg);
        }
        return data;
    },

    get(path)        { return this.request('GET', path); },
    post(path, body) { return this.request('POST', path, body); },
    put(path, body)  { return this.request('PUT', path, body); },
    patch(path)      { return this.request('PATCH', path); },
    delete(path)     { return this.request('DELETE', path); },

    /* ============ ALUNOS ============ */
    alunos: {
        listar: () => API.get('/alunos'),
        buscar: (id) => API.get(`/alunos/${id}`),
        criar: (dto) => API.post('/alunos', dto),
        atualizar: (id, dto) => API.put(`/alunos/${id}`, dto),
        excluir: (id) => API.delete(`/alunos/${id}`)
    },

    /* ============ MATRICULAS ============ */
    matriculas: {
        listar: () => API.get('/matriculas'),
        criar: (dto) => API.post('/matriculas', dto),
        porAluno: (id) => API.get(`/matriculas/aluno/${id}`),
        porTurma: (id) => API.get(`/matriculas/turma/${id}`)
    },

    /* ============ FREQUENCIA ============ */
    frequencia: {
        criar: (dto) => API.post('/frequencias', dto),
        porMatricula: (id) => API.get(`/frequencias/matricula/${id}`),
        porTurmaData: (turmaId, data) => API.get(`/frequencias/turma/${turmaId}/data/${data}`)
    },

    /* ============ AVALIACOES ============ */
    avaliacoes: {
        criar: (dto) => API.post('/avaliacoes', dto),
        porTurmaDisciplina: (id) => API.get(`/avaliacoes/turma-disciplina/${id}`),
        porDisciplina: (id) => API.get(`/avaliacoes/disciplina/${id}`)
    },

    /* ============ NOTAS ============ */
    notas: {
        criar: (dto) => API.post('/notas', dto),
        porMatricula: (id) => API.get(`/notas/matricula/${id}`),
        porAvaliacao: (id) => API.get(`/notas/avaliacao/${id}`)
    },

    /* ============ OCORRENCIAS ============ */
    ocorrencias: {
        criar: (dto) => API.post('/ocorrencias', dto),
        porMatricula: (id) => API.get(`/ocorrencias/matricula/${id}`),
        porTurma: (id) => API.get(`/ocorrencias/turma/${id}`),
        porTipo: (tipo) => API.get(`/ocorrencias/tipo/${tipo}`)
    },

    /* ============ RESPONSAVEIS ============ */
    responsaveis: {
        listar: () => API.get('/responsaveis'),
        criar: (dto) => API.post('/responsaveis', dto),
        excluir: (id) => API.delete(`/responsaveis/${id}`)
    },

    /* ============ ALUNO-RESPONSAVEL ============ */
    alunoResponsaveis: {
        criar: (dto) => API.post('/aluno-responsaveis', dto),
        porAluno: (id) => API.get(`/aluno-responsaveis/aluno/${id}`),
        porResponsavel: (id) => API.get(`/aluno-responsaveis/responsavel/${id}`)
    },

    /* ============ RELATORIOS ============ */
    relatorios: {
        listar: () => API.get('/relatorios'),
        porAluno: (id) => API.get(`/relatorios/aluno/${id}`),
        porStatus: (status) => API.get(`/relatorios/status/${status}`),
        criar: (dto) => API.post('/relatorios', dto)
    },

    /* ============ SOLICITACOES ============ */
    solicitacoes: {
        listar: () => API.get('/solicitacoes-relatorio'),
        porResponsavel: (id) => API.get(`/solicitacoes-relatorio/responsavel/${id}`),
        porStatus: (status) => API.get(`/solicitacoes-relatorio/status/${status}`),
        criar: (dto) => API.post('/solicitacoes-relatorio', dto),
        atualizarStatus: (id, status) => API.patch(`/solicitacoes-relatorio/${id}/status/${status}`)
    },

    /* ============ ESTRUTURA ============ */
    estrutura: {
        anosLetivos: () => API.get('/anos-letivos'),
        criarAnoLetivo: (dto) => API.post('/anos-letivos', dto),
        cursos: () => API.get('/cursos'),
        criarCurso: (dto) => API.post('/cursos', dto),
        criarSerie: (cursoId, nome) => API.post(`/cursos/${cursoId}/series`, { nome }),
        turmas: () => API.get('/turmas'),
        criarTurma: (dto) => API.post('/turmas', dto),
        disciplinas: () => API.get('/disciplinas'),
        criarDisciplina: (dto) => API.post('/disciplinas', dto),
        professores: () => API.get('/professores'),
        criarProfessor: (dto) => API.post('/professores', dto),
        turmaDisciplinasPorTurma: (turmaId) => API.get(`/turma-disciplinas/turma/${turmaId}`),
        criarTurmaDisciplina: (dto) => API.post('/turma-disciplinas', dto),
        criarMatricula: (dto) => API.post('/matriculas', dto),
        matriculas: () => API.get('/matriculas')
    }
};
