/* ============================================================
   VIEW: Relatórios — listagem, criação e visualização
   ============================================================ */

window.Views = window.Views || {};

Views.relatorios = {
    title: 'Relatórios',
    subtitle: 'Relatórios enviados aos responsáveis',

    _relatorios: [],
    _filtroStatus: '',

    async render(container) {
        container.innerHTML = `
            <div class="toolbar">
                <select id="filtro-status" style="min-width:200px">
                    <option value="">Todos os status</option>
                    <option value="RASCUNHO">Rascunho</option>
                    <option value="ENVIADO">Enviado</option>
                    <option value="LIDO">Lido</option>
                </select>
                <button class="btn btn-primary" id="btn-novo-relatorio">
                    <i data-lucide="plus"></i> Novo Relatório
                </button>
            </div>
            <div class="card"><div class="card-body no-padding" id="relatorios-table">${Utils.loading()}</div></div>
        `;

        document.getElementById('filtro-status').onchange = async (e) => {
            this._filtroStatus = e.target.value;
            await this._load();
        };
        document.getElementById('btn-novo-relatorio').onclick = () => this._modalForm();

        await this._load();
        if (window.lucide) lucide.createIcons();
    },

    async _load() {
        try {
            this._relatorios = this._filtroStatus
                ? await API.relatorios.porStatus(this._filtroStatus)
                : await API.relatorios.listar();
        } catch (e) {
            Utils.toast('Erro ao carregar: ' + e.message, 'error');
            this._relatorios = [];
        }
        this._renderTable();
    },

    _renderTable() {
        const el = document.getElementById('relatorios-table');
        if (!el) return;

        if (this._relatorios.length === 0) {
            el.innerHTML = Utils.emptyState('file-text', 'Nenhum relatório',
                'Crie o primeiro relatório pra enviar ao responsável');
            if (window.lucide) lucide.createIcons();
            return;
        }

        el.innerHTML = `
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Título</th><th>Aluno</th><th>Tipo</th>
                            <th>Status</th><th>Gerado em</th><th>Enviado em</th><th style="width:100px">Ações</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${this._relatorios.map(r => `
                            <tr>
                                <td class="cell-primary">${Utils.escapeHtml(r.titulo)}</td>
                                <td>${Utils.escapeHtml(r.alunoNome || '—')}</td>
                                <td>${Utils.badge(r.tipo)}</td>
                                <td>${Utils.badge(r.status)}</td>
                                <td>${Utils.fmtDate(r.dataGeracao)}</td>
                                <td>${r.dataEnvio ? Utils.fmtDateTime(r.dataEnvio) : '—'}</td>
                                <td>
                                    <button class="btn-icon" title="Visualizar" onclick='Views.relatorios._visualizar(${JSON.stringify(r).replace(/'/g, "&#39;")})'>
                                        <i data-lucide="eye"></i>
                                    </button>
                                </td>
                            </tr>`).join('')}
                    </tbody>
                </table>
            </div>`;
        if (window.lucide) lucide.createIcons();
    },

    _visualizar(relatorio) {
        Utils.openModal(
            relatorio.titulo,
            `
            <div style="margin-bottom:16px;display:flex;gap:8px;flex-wrap:wrap">
                ${Utils.badge(relatorio.tipo)}
                ${Utils.badge(relatorio.status)}
            </div>
            <div style="font-size:0.85rem;color:var(--color-text-secondary);margin-bottom:16px">
                <strong>Aluno:</strong> ${Utils.escapeHtml(relatorio.alunoNome || '—')} &nbsp;•&nbsp;
                <strong>Gerado em:</strong> ${Utils.fmtDate(relatorio.dataGeracao)} &nbsp;•&nbsp;
                <strong>Por:</strong> ${Utils.escapeHtml(relatorio.professorNome || 'Sistema')}
            </div>
            <div style="background:#f8fafc;border-radius:var(--radius-md);padding:20px;font-size:0.9rem;line-height:1.7;white-space:pre-wrap">${Utils.escapeHtml(relatorio.conteudo)}</div>`,
            `<button class="btn btn-secondary" onclick="Utils.closeModal()">Fechar</button>`
        );
    },

    async _modalForm() {
        Utils.openModal('Novo Relatório', '<div class="loading-spinner">Carregando...</div>', '');

        try {
            const [alunos, professores] = await Promise.all([
                API.alunos.listar(),
                API.estrutura.professores()
            ]);

            Utils.openModal(
                'Novo Relatório',
                `
                <form id="form-relatorio">
                    <div class="form-group">
                        <label>Título *</label>
                        <input name="titulo" required placeholder="Ex: Desempenho - João - 1º Bimestre">
                    </div>
                    <div class="form-row">
                        <div class="form-group">
                            <label>Tipo *</label>
                            <select name="tipo" required>
                                <option value="DESEMPENHO">Desempenho</option>
                                <option value="FREQUENCIA">Frequência</option>
                                <option value="COMPORTAMENTO">Comportamento</option>
                                <option value="GERAL">Geral</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Status inicial</label>
                            <select name="status">
                                <option value="RASCUNHO">Rascunho</option>
                                <option value="ENVIADO">Enviado</option>
                            </select>
                        </div>
                    </div>
                    <div class="form-row">
                        <div class="form-group">
                            <label>Aluno *</label>
                            <select name="alunoId" required>
                                ${Utils.selectOptions(alunos.map(a => ({ id: a.id, label: a.nome })))}
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Professor (opcional)</label>
                            <select name="professorId">
                                <option value="">Sistema (automático)</option>
                                ${Utils.selectOptions(professores.map(p => ({ id: p.id, label: p.nome })))}
                            </select>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>Conteúdo *</label>
                        <textarea name="conteudo" required placeholder="Escreva o relatório ou descreva o que o sistema deve gerar..."></textarea>
                    </div>
                </form>`,
                `
                <button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
                <button class="btn btn-primary" id="btn-salvar-relatorio">Criar</button>`
            );

            document.getElementById('btn-salvar-relatorio').onclick = async () => {
                const form = document.getElementById('form-relatorio');
                if (!form.checkValidity()) { form.reportValidity(); return; }
                const dto = Utils.formData(form);
                dto.alunoId = Number(dto.alunoId);
                dto.professorId = dto.professorId ? Number(dto.professorId) : null;
                try {
                    await API.relatorios.criar(dto);
                    Utils.toast('Relatório criado!');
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
