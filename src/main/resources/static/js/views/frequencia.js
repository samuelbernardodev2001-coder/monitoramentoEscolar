/* ============================================================
   VIEW: Frequência — chamada de alunos por turma e data
   ============================================================ */

window.Views = window.Views || {};

Views.frequencia = {
    title: 'Frequência',
    subtitle: 'Chamada e acompanhamento de presenças',

    _turmas: [],
    _matriculas: [],
    _frequencias: {}, // mapa matriculaId -> status já registrado

    async render(container) {
        container.innerHTML = `
            <div class="card" style="margin-bottom:20px">
                <div class="card-body">
                    <div class="form-row" style="margin-bottom:0">
                        <div class="form-group" style="margin-bottom:0">
                            <label>Turma</label>
                            <select id="freq-turma"><option value="">Selecione...</option></select>
                        </div>
                        <div class="form-group" style="margin-bottom:0">
                            <label>Data</label>
                            <input type="date" id="freq-data" value="${new Date().toISOString().split('T')[0]}">
                        </div>
                        <div class="form-group" style="margin-bottom:0;display:flex;align-items:flex-end">
                            <button class="btn btn-primary" id="btn-carregar-chamada">
                                <i data-lucide="search"></i> Carregar chamada
                            </button>
                        </div>
                    </div>
                </div>
            </div>
            <div id="chamada-container"></div>
        `;

        try {
            this._turmas = await API.estrutura.turmas();
            document.getElementById('freq-turma').innerHTML = Utils.selectOptions(
                this._turmas.map(t => ({ id: t.id, label: t.nome }))
            );
        } catch (e) {
            Utils.toast('Erro ao carregar turmas: ' + e.message, 'error');
        }

        document.getElementById('btn-carregar-chamada').onclick = () => this._carregarChamada();
        if (window.lucide) lucide.createIcons();
    },

    async _carregarChamada() {
        const turmaId = Utils.val('freq-turma');
        const data = Utils.val('freq-data');
        const container = document.getElementById('chamada-container');

        if (!turmaId || !data) {
            Utils.toast('Selecione turma e data', 'error');
            return;
        }

        container.innerHTML = Utils.loading();

        try {
            // Carrega matrículas ativas da turma + frequências já registradas no dia
            const [matriculas, frequencias] = await Promise.all([
                API.matriculas.porTurma(turmaId),
                API.frequencia.porTurmaData(turmaId, data).catch(() => [])
            ]);

            // Filtra só ATIVAS
            this._matriculas = matriculas.filter(m => m.status === 'ATIVO' || !m.status);
            this._frequencias = {};
            frequencias.forEach(f => { this._frequencias[f.matriculaId] = f.status; });

            if (this._matriculas.length === 0) {
                container.innerHTML = Utils.emptyState('calendar-check', 'Nenhum aluno ativo', 'Matricule alunos nessa turma primeiro');
                if (window.lucide) lucide.createIcons();
                return;
            }

            container.innerHTML = `
                <div class="card">
                    <div class="card-header">
                        <h3>Chamada — ${Utils.escapeHtml(this._turmas.find(t => t.id == turmaId)?.nome || '')} — ${Utils.fmtDate(data)}</h3>
                        <button class="btn btn-success" id="btn-salvar-chamada">
                            <i data-lucide="save"></i> Salvar chamada
                        </button>
                    </div>
                    <div class="card-body no-padding">
                        <div class="table-wrapper">
                            <table>
                                <thead>
                                    <tr><th>Aluno</th><th>Matrícula</th><th style="width:280px">Status</th></tr>
                                </thead>
                                <tbody>
                                    ${this._matriculas.map(m => `
                                        <tr>
                                            <td class="cell-primary">${Utils.escapeHtml(m.alunoNome || `Aluno #${m.alunoId}`)}</td>
                                            <td class="cell-secondary">#${m.id}</td>
                                            <td>
                                                <div style="display:flex;gap:8px">
                                                    ${['PRESENTE', 'FALTA', 'FALTA_JUSTIFICADA'].map(s => `
                                                        <label style="display:flex;align-items:center;gap:4px;font-size:0.8rem;cursor:pointer">
                                                            <input type="radio" name="freq-${m.id}" value="${s}"
                                                                ${this._frequencias[m.id] === s ? 'checked' : ''}>
                                                            ${s.replace(/_/g, ' ')}
                                                        </label>`).join('')}
                                                </div>
                                            </td>
                                        </tr>`).join('')}
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            `;

            document.getElementById('btn-salvar-chamada').onclick = () => this._salvar(turmaId, data);
            if (window.lucide) lucide.createIcons();
        } catch (e) {
            container.innerHTML = Utils.emptyState('alert-circle', 'Erro ao carregar', e.message);
            if (window.lucide) lucide.createIcons();
        }
    },

    async _salvar(turmaId, data) {
        // Percorre cada matrícula e salva o status marcado
        const registros = [];
        for (const m of this._matriculas) {
            const marcado = document.querySelector(`input[name="freq-${m.id}"]:checked`);
            if (marcado) {
                registros.push({ matriculaId: m.id, data, status: marcado.value });
            }
        }

        if (registros.length === 0) {
            Utils.toast('Marque o status de pelo menos um aluno', 'error');
            return;
        }

        try {
            // Salva sequencialmente — a API não tem endpoint de lote
            for (const dto of registros) {
                await API.frequencia.criar(dto);
            }
            Utils.toast(`Chamada salva: ${registros.length} registro(s)`);
        } catch (e) {
            Utils.toast('Erro ao salvar: ' + e.message, 'error');
        }
    }
};
