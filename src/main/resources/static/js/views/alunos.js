/* ============================================================
   VIEW: Alunos — listagem, busca, criar/editar/excluir
   ============================================================ */

window.Views = window.Views || {};

Views.alunos = {
    title: 'Alunos',
    subtitle: 'Cadastro e consulta de alunos',

    _alunos: [],
    _busca: '',

    async render(container) {
        container.innerHTML = `
            <div class="toolbar">
                <div class="search-box">
                    <i data-lucide="search"></i>
                    <input type="text" id="search-alunos" placeholder="Buscar por nome ou CPF..." value="${Utils.escapeHtml(this._busca)}">
                </div>
                <button class="btn btn-primary" id="btn-novo-aluno">
                    <i data-lucide="plus"></i> Novo Aluno
                </button>
            </div>
            <div class="card"><div class="card-body no-padding" id="alunos-table">${Utils.loading()}</div></div>
        `;

        document.getElementById('search-alunos').addEventListener('input', (e) => {
            this._busca = e.target.value;
            this._renderTable();
        });

        document.getElementById('btn-novo-aluno').onclick = () => this._modalForm(null);

        await this._load();
        if (window.lucide) lucide.createIcons();
    },

    async _load() {
        try {
            this._alunos = await API.alunos.listar();
        } catch (e) {
            Utils.toast('Erro ao carregar alunos: ' + e.message, 'error');
            this._alunos = [];
        }
        this._renderTable();
    },

    _renderTable() {
        const termo = this._busca.toLowerCase();
        const filtrados = this._alunos.filter(a =>
            (a.nome || '').toLowerCase().includes(termo) ||
            (a.cpf || '').toLowerCase().includes(termo)
        );

        const el = document.getElementById('alunos-table');
        if (!el) return;

        if (filtrados.length === 0) {
            el.innerHTML = Utils.emptyState('user-round', 'Nenhum aluno encontrado',
                this._busca ? 'Tente outro termo de busca' : 'Clique em "Novo Aluno" pra cadastrar');
            if (window.lucide) lucide.createIcons();
            return;
        }

        el.innerHTML = `
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Nome</th><th>Data Nascimento</th><th>CPF</th>
                            <th>Email</th><th>Telefone</th><th style="width:110px">Ações</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${filtrados.map(a => `
                            <tr>
                                <td class="cell-primary">${Utils.escapeHtml(a.nome)}</td>
                                <td>${Utils.fmtDate(a.dataNascimento)}</td>
                                <td>${Utils.escapeHtml(a.cpf || '—')}</td>
                                <td>${Utils.escapeHtml(a.email || '—')}</td>
                                <td>${Utils.escapeHtml(a.telefone || '—')}</td>
                                <td>
                                    <button class="btn-icon" title="Editar" onclick="Views.alunos._modalForm(${a.id})">
                                        <i data-lucide="pencil"></i>
                                    </button>
                                    <button class="btn-icon" title="Excluir" onclick="Views.alunos._excluir(${a.id}, '${Utils.escapeHtml(a.nome)}')">
                                        <i data-lucide="trash-2"></i>
                                    </button>
                                </td>
                            </tr>`).join('')}
                    </tbody>
                </table>
            </div>`;
        if (window.lucide) lucide.createIcons();
    },

    _modalForm(id) {
        const aluno = id ? this._alunos.find(a => a.id === id) : null;
        const isEdit = !!aluno;

        Utils.openModal(
            isEdit ? 'Editar Aluno' : 'Novo Aluno',
            `
            <form id="form-aluno">
                <div class="form-group">
                    <label>Nome completo *</label>
                    <input name="nome" required value="${Utils.escapeHtml(aluno?.nome || '')}">
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label>Data de nascimento</label>
                        <input type="date" name="dataNascimento" value="${aluno?.dataNascimento || ''}">
                    </div>
                    <div class="form-group">
                        <label>CPF</label>
                        <input name="cpf" value="${Utils.escapeHtml(aluno?.cpf || '')}" placeholder="000.000.000-00">
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label>Email</label>
                        <input type="email" name="email" value="${Utils.escapeHtml(aluno?.email || '')}">
                    </div>
                    <div class="form-group">
                        <label>Telefone</label>
                        <input name="telefone" value="${Utils.escapeHtml(aluno?.telefone || '')}" placeholder="(11) 99999-9999">
                    </div>
                </div>
            </form>`,
            `
            <button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
            <button class="btn btn-primary" id="btn-salvar-aluno">${isEdit ? 'Salvar' : 'Cadastrar'}</button>`
        );

        document.getElementById('btn-salvar-aluno').onclick = async () => {
            const form = document.getElementById('form-aluno');
            if (!form.checkValidity()) { form.reportValidity(); return; }
            const dto = Utils.formData(form);
            try {
                if (isEdit) await API.alunos.atualizar(id, dto);
                else await API.alunos.criar(dto);
                Utils.toast(isEdit ? 'Aluno atualizado!' : 'Aluno cadastrado!');
                Utils.closeModal();
                await this._load();
            } catch (e) {
                Utils.toast(e.message, 'error');
            }
        };
    },

    _excluir(id, nome) {
        Utils.confirm('Excluir aluno', `Tem certeza que deseja excluir <b>${Utils.escapeHtml(nome)}</b>? Essa ação não pode ser desfeita.`, async () => {
            try {
                await API.alunos.excluir(id);
                Utils.toast('Aluno excluído.');
                await this._load();
            } catch (e) {
                Utils.toast(e.message, 'error');
            }
        });
    }
};
