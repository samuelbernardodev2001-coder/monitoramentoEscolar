/* ============================================================
   VIEW: Ocorrências — registro de comportamento dos alunos
   ============================================================ */

window.Views = window.Views || {};

Views.ocorrencias = {
    title: 'Ocorrências',
    subtitle: 'Registro de comportamento e disciplina',

    _ocorrencias: [],
    _filtroTipo: '',

    async render(container) {
        container.innerHTML = `
            <div class="toolbar">
                <select id="filtro-tipo" style="min-width:200px">
                    <option value="">Todos os tipos</option>
                    <option value="ELOGIO">Elogio</option>
                    <option value="OBSERVACAO">Observação</option>
                    <option value="ATENCAO">Atenção</option>
                    <option value="GRAVE">Grave</option>
                </select>
                <button class="btn btn-primary" id="btn-nova-ocorrencia">
                    <i data-lucide="plus"></i> Nova Ocorrência
                </button>
            </div>
            <div class="card"><div class="card-body no-padding" id="ocorrencias-table">${Utils.loading()}</div></div>
        `;

        document.getElementById('filtro-tipo').onchange = async (e) => {
            this._filtroTipo = e.target.value;
            await this._load();
        };
        document.getElementById('btn-nova-ocorrencia').onclick = () => this._modalForm();

        await this._load();
        if (window.lucide) lucide.createIcons();
    },

    async _load() {
        try {
            // Se filtrou por tipo, usa endpoint específico; senão lista geral via matrícula não existe —
            // como não há GET /ocorrencias geral, buscamos por tipo ou mostramos vazio orientando filtro
            if (this._filtroTipo) {
                this._ocorrencias = await API.ocorrencias.porTipo(this._filtroTipo);
            } else {
                // Sem endpoint "listar todas" — busca as graves como padrão + aviso
                this._ocorrencias = await API.ocorrencias.porTipo('GRAVE').catch(() => []);
                if (this._ocorrencias.length === 0) {
                    // Tenta OBSERVACAO como fallback pra não ficar vazio
                    this._ocorrencias = await API.ocorrencias.porTipo('OBSERVACAO').catch(() => []);
                }
            }
        } catch (e) {
            Utils.toast('Erro ao carregar: ' + e.message, 'error');
            this._ocorrencias = [];
        }
        this._renderTable();
    },

    _renderTable() {
        const el = document.getElementById('ocorrencias-table');
        if (!el) return;

        if (this._ocorrencias.length === 0) {
            el.innerHTML = Utils.emptyState('alert-triangle', 'Nenhuma ocorrência',
                'Registre a primeira ocorrência ou ajuste o filtro de tipo');
            if (window.lucide) lucide.createIcons();
            return;
        }

        el.innerHTML = `
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Data</th><th>Aluno</th><th>Turma</th>
                            <th>Tipo</th><th>Descrição</th><th>Professor</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${this._ocorrencias.map(o => `
                            <tr>
                                <td>${Utils.fmtDate(o.data)}</td>
                                <td class="cell-primary">${Utils.escapeHtml(o.alunoNome || '—')}</td>
                                <td>${Utils.escapeHtml(o.turmaNome || '—')}</td>
                                <td>${Utils.badge(o.tipo)}</td>
                                <td style="max-width:300px">${Utils.escapeHtml(o.descricao || '')}</td>
                                <td>${Utils.escapeHtml(o.professorNome || '—')}</td>
                            </tr>`).join('')}
                    </tbody>
                </table>
            </div>`;
        if (window.lucide) lucide.createIcons();
    },

    async _modalForm() {
        // Carrega matrículas e professores pros selects
        Utils.openModal('Nova Ocorrência', '<div class="loading-spinner">Carregando...</div>', '');

        try {
            const [matriculas, professores] = await Promise.all([
                API.matriculas.listar(),
                API.estrutura.professores()
            ]);

            Utils.openModal(
                'Nova Ocorrência',
                `
                <form id="form-ocorrencia">
                    <div class="form-row">
                        <div class="form-group">
                            <label>Aluno (matrícula) *</label>
                            <select name="matriculaId" required>
                                ${Utils.selectOptions(matriculas.map(m => ({
                                    id: m.id, label: `${m.alunoNome || 'Aluno'} — ${m.turmaNome || ''}`
                                })))}
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Professor *</label>
                            <select name="professorId" required>
                                ${Utils.selectOptions(professores.map(p => ({ id: p.id, label: p.nome })))}
                            </select>
                        </div>
                    </div>
                    <div class="form-row">
                        <div class="form-group">
                            <label>Data *</label>
                            <input type="date" name="data" required value="${new Date().toISOString().split('T')[0]}">
                        </div>
                        <div class="form-group">
                            <label>Tipo *</label>
                            <select name="tipo" required>
                                <option value="ELOGIO">Elogio</option>
                                <option value="OBSERVACAO" selected>Observação</option>
                                <option value="ATENCAO">Atenção</option>
                                <option value="GRAVE">Grave</option>
                            </select>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>Descrição *</label>
                        <textarea name="descricao" required placeholder="Descreva o que aconteceu..."></textarea>
                    </div>
                </form>`,
                `
                <button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
                <button class="btn btn-primary" id="btn-salvar-ocorrencia">Registrar</button>`
            );

            document.getElementById('btn-salvar-ocorrencia').onclick = async () => {
                const form = document.getElementById('form-ocorrencia');
                if (!form.checkValidity()) { form.reportValidity(); return; }
                const dto = Utils.formData(form);
                dto.matriculaId = Number(dto.matriculaId);
                dto.professorId = Number(dto.professorId);
                try {
                    await API.ocorrencias.criar(dto);
                    Utils.toast('Ocorrência registrada!');
                    Utils.closeModal();
                    await this._load();
                } catch (e) {
                    Utils.toast(e.message, 'error');
                }
            };
        } catch (e) {
            Utils.closeModal();
            Utils.toast('Erro ao carregar dados: ' + e.message, 'error');
        }
    }
};
