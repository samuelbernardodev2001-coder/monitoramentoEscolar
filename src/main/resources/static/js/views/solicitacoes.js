/* ============================================================
   VIEW: Solicitações — pedidos de relatório dos responsáveis
   ============================================================ */

window.Views = window.Views || {};

Views.solicitacoes = {
    title: 'Solicitações',
    subtitle: 'Pedidos de relatório dos responsáveis',

    _solicitacoes: [],
    _filtroStatus: '',

    async render(container) {
        container.innerHTML = `
            <div class="toolbar">
                <select id="filtro-status" style="min-width:200px">
                    <option value="">Todos os status</option>
                    <option value="PENDENTE">Pendente</option>
                    <option value="EM_ANDAMENTO">Em andamento</option>
                    <option value="ATENDIDA">Atendida</option>
                    <option value="CANCELADA">Cancelada</option>
                </select>
                <button class="btn btn-primary" id="btn-nova-solicitacao">
                    <i data-lucide="plus"></i> Nova Solicitação
                </button>
            </div>
            <div class="card"><div class="card-body no-padding" id="solicitacoes-table">${Utils.loading()}</div></div>
        `;

        document.getElementById('filtro-status').onchange = async (e) => {
            this._filtroStatus = e.target.value;
            await this._load();
        };
        document.getElementById('btn-nova-solicitacao').onclick = () => this._modalForm();

        await this._load();
        if (window.lucide) lucide.createIcons();
    },

    async _load() {
        try {
            this._solicitacoes = this._filtroStatus
                ? await API.solicitacoes.porStatus(this._filtroStatus)
                : await API.solicitacoes.listar();
        } catch (e) {
            Utils.toast('Erro ao carregar: ' + e.message, 'error');
            this._solicitacoes = [];
        }
        this._renderTable();
    },

    _renderTable() {
        const el = document.getElementById('solicitacoes-table');
        if (!el) return;

        if (this._solicitacoes.length === 0) {
            el.innerHTML = Utils.emptyState('inbox', 'Nenhuma solicitação',
                'Os responsáveis ainda não pediram relatórios');
            if (window.lucide) lucide.createIcons();
            return;
        }

        el.innerHTML = `
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Data</th><th>Aluno</th><th>Responsável</th>
                            <th>Tipo</th><th>Observação</th><th>Status</th><th style="width:220px">Ações</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${this._solicitacoes.map(s => `
                            <tr>
                                <td>${Utils.fmtDate(s.dataSolicitacao)}</td>
                                <td class="cell-primary">${Utils.escapeHtml(s.alunoNome || '—')}</td>
                                <td>${Utils.escapeHtml(s.responsavelNome || '—')}</td>
                                <td>${Utils.badge(s.tipo)}</td>
                                <td style="max-width:200px">${Utils.escapeHtml(s.observacao || '—')}</td>
                                <td>${Utils.badge(s.status)}</td>
                                <td>${this._acoes(s)}</td>
                            </tr>`).join('')}
                    </tbody>
                </table>
            </div>`;
        if (window.lucide) lucide.createIcons();
    },

    /** Botões de ação conforme o status atual. */
    _acoes(s) {
        const btns = [];
        if (s.status === 'PENDENTE') {
            btns.push(`<button class="btn btn-secondary btn-sm" onclick="Views.solicitacoes._mudarStatus(${s.id}, 'EM_ANDAMENTO')">Iniciar</button>`);
            btns.push(`<button class="btn btn-danger btn-sm" onclick="Views.solicitacoes._mudarStatus(${s.id}, 'CANCELADA')">Cancelar</button>`);
        } else if (s.status === 'EM_ANDAMENTO') {
            btns.push(`<button class="btn btn-success btn-sm" onclick="Views.solicitacoes._mudarStatus(${s.id}, 'ATENDIDA')">Atender</button>`);
        }
        return btns.join(' ');
    },

    async _mudarStatus(id, status) {
        try {
            await API.solicitacoes.atualizarStatus(id, status);
            Utils.toast(`Status atualizado para ${status.replace(/_/g, ' ')}`);
            await this._load();
        } catch (e) {
            Utils.toast(e.message, 'error');
        }
    },

    async _modalForm() {
        Utils.openModal('Nova Solicitação', '<div class="loading-spinner">Carregando...</div>', '');

        try {
            const [responsaveis, alunos] = await Promise.all([
                API.responsaveis.listar(),
                API.alunos.listar()
            ]);

            Utils.openModal(
                'Nova Solicitação de Relatório',
                `
                <form id="form-solicitacao">
                    <div class="form-row">
                        <div class="form-group">
                            <label>Responsável *</label>
                            <select name="responsavelId" required>
                                ${Utils.selectOptions(responsaveis.map(r => ({ id: r.id, label: r.nome })))}
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Aluno *</label>
                            <select name="alunoId" required>
                                ${Utils.selectOptions(alunos.map(a => ({ id: a.id, label: a.nome })))}
                            </select>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>Tipo de relatório *</label>
                        <select name="tipo" required>
                            <option value="DESEMPENHO">Desempenho</option>
                            <option value="FREQUENCIA">Frequência</option>
                            <option value="COMPORTAMENTO">Comportamento</option>
                            <option value="GERAL">Geral</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Observação</label>
                        <textarea name="observacao" placeholder="Ex: Quero saber por que meu filho está indo mal em Matemática"></textarea>
                    </div>
                </form>`,
                `
                <button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
                <button class="btn btn-primary" id="btn-salvar-solicitacao">Solicitar</button>`
            );

            document.getElementById('btn-salvar-solicitacao').onclick = async () => {
                const form = document.getElementById('form-solicitacao');
                if (!form.checkValidity()) { form.reportValidity(); return; }
                const dto = Utils.formData(form);
                dto.responsavelId = Number(dto.responsavelId);
                dto.alunoId = Number(dto.alunoId);
                try {
                    await API.solicitacoes.criar(dto);
                    Utils.toast('Solicitação criada!');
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
