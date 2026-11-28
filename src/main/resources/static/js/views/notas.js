/* ============================================================
   VIEW: Notas — avaliações, lançamento de notas e boletim
   ============================================================ */

window.Views = window.Views || {};

Views.notas = {
    title: 'Notas',
    subtitle: 'Avaliações e boletim dos alunos',

    _turmas: [],
    _turmaDisciplines: [],
    _avaliacoes: [],
    _matriculas: [],

    async render(container) {
        container.innerHTML = `
            <div class="card" style="margin-bottom:20px">
                <div class="card-body">
                    <div class="form-row" style="margin-bottom:0">
                        <div class="form-group" style="margin-bottom:0">
                            <label>Turma</label>
                            <select id="nota-turma"><option value="">Selecione...</option></select>
                        </div>
                        <div class="form-group" style="margin-bottom:0">
                            <label>Disciplina (vínculo)</label>
                            <select id="nota-turma-disciplina"><option value="">Selecione a turma primeiro</option></select>
                        </div>
                    </div>
                </div>
            </div>

            <div class="grid-2">
                <!-- Nova avaliação -->
                <div class="card">
                    <div class="card-header"><h3><i data-lucide="plus-circle"></i> Nova avaliação</h3></div>
                    <div class="card-body">
                        <form id="form-avaliacao">
                            <div class="form-group">
                                <label>Título *</label>
                                <input name="titulo" required placeholder="Ex: Prova 1 - Frações">
                            </div>
                            <div class="form-row">
                                <div class="form-group">
                                    <label>Tipo</label>
                                    <select name="tipo">
                                        <option value="PROVA">Prova</option>
                                        <option value="TRABALHO">Trabalho</option>
                                        <option value="SIMULADO">Simulado</option>
                                        <option value="PARTICIPACAO">Participação</option>
                                        <option value="RECUPERACAO">Recuperação</option>
                                        <option value="OUTRO">Outro</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label>Data</label>
                                    <input type="date" name="data">
                                </div>
                            </div>
                            <div class="form-group">
                                <label>Peso</label>
                                <input type="number" name="peso" step="0.1" min="0" placeholder="Ex: 2.0">
                            </div>
                            <input type="hidden" name="turmaDisciplinaId" id="av-turma-disciplina-id">
                            <button type="submit" class="btn btn-primary btn-block">
                                <i data-lucide="plus"></i> Criar avaliação
                            </button>
                        </form>
                    </div>
                </div>

                <!-- Lançar nota -->
                <div class="card">
                    <div class="card-header"><h3><i data-lucide="pen-line"></i> Lançar nota</h3></div>
                    <div class="card-body">
                        <form id="form-nota">
                            <div class="form-group">
                                <label>Avaliação *</label>
                                <select name="avaliacaoId" id="nota-avaliacao" required>
                                    <option value="">Selecione a disciplina primeiro</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Aluno (matrícula) *</label>
                                <select name="matriculaId" id="nota-matricula" required>
                                    <option value="">Carregando...</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Nota (0–10) *</label>
                                <input type="number" name="valor" step="0.1" min="0" max="10" required placeholder="Ex: 8.5">
                            </div>
                            <button type="submit" class="btn btn-primary btn-block">
                                <i data-lucide="save"></i> Lançar nota
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Boletim -->
            <div class="card" style="margin-top:20px">
                <div class="card-header">
                    <h3><i data-lucide="bar-chart-3"></i> Boletim do aluno</h3>
                    <select id="boletim-matricula" style="min-width:260px">
                        <option value="">Selecione um aluno...</option>
                    </select>
                </div>
                <div class="card-body no-padding" id="boletim-container">
                    <div class="empty-state">
                        <i data-lucide="bar-chart-3"></i>
                        <h4>Selecione um aluno</h4>
                        <p>Escolha uma matrícula pra ver as notas</p>
                    </div>
                </div>
            </div>
        `;

        try {
            this._turmas = await API.estrutura.turmas();
            document.getElementById('nota-turma').innerHTML = Utils.selectOptions(
                this._turmas.map(t => ({ id: t.id, label: t.nome }))
            );
        } catch (e) {
            Utils.toast('Erro ao carregar turmas: ' + e.message, 'error');
        }

        // Carrega matrículas da turma pro select de nota/boletim
        document.getElementById('nota-turma').onchange = () => this._onTurmaChange();
        document.getElementById('boletim-matricula').onchange = () => this._carregarBoletim();

        document.getElementById('form-avaliacao').onsubmit = (e) => { e.preventDefault(); this._criarAvaliacao(e.target); };
        document.getElementById('form-nota').onsubmit = (e) => { e.preventDefault(); this._lancarNota(e.target); };

        if (window.lucide) lucide.createIcons();
    },

    /** Quando a turma muda: carrega disciplinas e matrículas dela. */
    async _onTurmaChange() {
        const turmaId = Utils.val('nota-turma');
        const selTd = document.getElementById('nota-turma-disciplina');
        const selAv = document.getElementById('nota-avaliacao');
        const selMat = document.getElementById('nota-matricula');
        const selBol = document.getElementById('boletim-matricula');

        selTd.innerHTML = '<option value="">Carregando...</option>';
        selAv.innerHTML = '<option value="">Selecione a disciplina primeiro</option>';
        selMat.innerHTML = '<option value="">Carregando...</option>';
        selBol.innerHTML = '<option value="">Carregando...</option>';
        this._avaliacoes = [];

        if (!turmaId) {
            selTd.innerHTML = '<option value="">Selecione a turma primeiro</option>';
            selMat.innerHTML = '<option value="">Selecione a turma primeiro</option>';
            selBol.innerHTML = '<option value="">Selecione a turma primeiro</option>';
            return;
        }

        try {
            const [tds, mats] = await Promise.all([
                API.estrutura.turmaDisciplinasPorTurma(turmaId),
                API.matriculas.porTurma(turmaId)
            ]);

            this._turmaDisciplines = tds;
            this._matriculas = mats.filter(m => m.status === 'ATIVO' || !m.status);

            selTd.innerHTML = Utils.selectOptions(
                tds.map(td => ({ id: td.id, label: `${td.disciplinaNome || 'Disciplina'} (#${td.id})` }))
            );

            const matOptions = this._matriculas.map(m => ({
                id: m.id, label: `${m.alunoNome || 'Aluno'} (#${m.id})`
            }));
            selMat.innerHTML = Utils.selectOptions(matOptions, 'Selecione o aluno');
            selBol.innerHTML = Utils.selectOptions(matOptions, 'Selecione um aluno...');
        } catch (e) {
            Utils.toast('Erro ao carregar dados da turma: ' + e.message, 'error');
        }

        // Quando escolhe o vínculo turma-disciplina, carrega as avaliações dele
        selTd.onchange = () => this._onTurmaDisciplinaChange();
    },

    async _onTurmaDisciplinaChange() {
        const tdId = Utils.val('nota-turma-disciplina');
        const selAv = document.getElementById('nota-avaliacao');
        document.getElementById('av-turma-disciplina-id').value = tdId;

        if (!tdId) {
            selAv.innerHTML = '<option value="">Selecione a disciplina primeiro</option>';
            this._avaliacoes = [];
            return;
        }

        selAv.innerHTML = '<option value="">Carregando...</option>';
        try {
            this._avaliacoes = await API.avaliacoes.porTurmaDisciplina(tdId);
            selAv.innerHTML = Utils.selectOptions(
                this._avaliacoes.map(a => ({
                    id: a.id,
                    label: `${a.titulo} — ${Utils.fmtDate(a.data)} (${a.tipo})`
                })),
                'Selecione a avaliação'
            );
        } catch (e) {
            selAv.innerHTML = '<option value="">Erro ao carregar</option>';
            Utils.toast(e.message, 'error');
        }
    },

    async _criarAvaliacao(form) {
        const dto = Utils.formData(form);
        dto.turmaDisciplinaId = Number(dto.turmaDisciplinaId) || Utils.val('nota-turma-disciplina');
        if (!dto.turmaDisciplinaId) { Utils.toast('Selecione a disciplina', 'error'); return; }
        dto.peso = dto.peso ? Number(dto.peso) : null;

        try {
            await API.avaliacoes.criar(dto);
            Utils.toast('Avaliação criada!');
            form.reset();
            this._onTurmaDisciplinaChange(); // recarrega avaliações
        } catch (e) {
            Utils.toast(e.message, 'error');
        }
    },

    async _lancarNota(form) {
        const dto = Utils.formData(form);
        dto.matriculaId = Number(dto.matriculaId);
        dto.avaliacaoId = Number(dto.avaliacaoId);
        dto.valor = Number(dto.valor);

        try {
            await API.notas.criar(dto);
            Utils.toast('Nota lançada!');
            form.reset();
        } catch (e) {
            Utils.toast(e.message, 'error');
        }
    },

    async _carregarBoletim() {
        const matriculaId = Utils.val('boletim-matricula');
        const container = document.getElementById('boletim-container');
        if (!matriculaId) {
            container.innerHTML = Utils.emptyState('bar-chart-3', 'Selecione um aluno', 'Escolha uma matrícula pra ver as notas');
            return;
        }

        container.innerHTML = Utils.loading();
        try {
            const notas = await API.notas.porMatricula(matriculaId);
            if (notas.length === 0) {
                container.innerHTML = Utils.emptyState('bar-chart-3', 'Sem notas', 'Nenhuma nota lançada pra esse aluno ainda');
                if (window.lucide) lucide.createIcons();
                return;
            }

            // Agrupa por avaliação
            const porAvaliacao = {};
            notas.forEach(n => {
                const key = n.avaliacaoTitulo || `Avaliação #${n.avaliacaoId}`;
                porAvaliacao[key] = n;
            });

            container.innerHTML = `
                <div class="table-wrapper">
                    <table>
                        <thead><tr><th>Avaliação</th><th>Disciplina</th><th>Tipo</th><th>Data</th><th>Nota</th></tr></thead>
                        <tbody>
                            ${notas.map(n => `
                                <tr>
                                    <td class="cell-primary">${Utils.escapeHtml(n.avaliacaoTitulo || '—')}</td>
                                    <td>${Utils.escapeHtml(n.disciplinaNome || '—')}</td>
                                    <td>${Utils.badge(n.avaliacaoTipo)}</td>
                                    <td>${Utils.fmtDate(n.avaliacaoData)}</td>
                                    <td><strong>${n.valor}</strong></td>
                                </tr>`).join('')}
                        </tbody>
                    </table>
                </div>`;
        } catch (e) {
            container.innerHTML = Utils.emptyState('alert-circle', 'Erro', e.message);
        }
        if (window.lucide) lucide.createIcons();
    }
};
