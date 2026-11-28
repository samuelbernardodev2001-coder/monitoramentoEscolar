/* ============================================================
   VIEW: Responsáveis — cadastro e vínculo com alunos
   ============================================================ */

window.Views = window.Views || {};

Views.responsaveis = {
    title: 'Responsáveis',
    subtitle: 'Responsáveis legais e vínculos com alunos',

    _responsaveis: [],
    _vinculos: [],

    async render(container) {
        container.innerHTML = `
            <div class="grid-2">
                <!-- Responsáveis -->
                <div class="card">
                    <div class="card-header">
                        <h3>Responsáveis</h3>
                        <button class="btn btn-primary btn-sm" id="btn-novo-responsavel">
                            <i data-lucide="plus"></i> Novo
                        </button>
                    </div>
                    <div class="card-body no-padding" id="responsaveis-table">${Utils.loading()}</div>
                </div>

                <!-- Vínculos -->
                <div class="card">
                    <div class="card-header">
                        <h3>Vínculos aluno ↔ responsável</h3>
                        <button class="btn btn-primary btn-sm" id="btn-novo-vinculo">
                            <i data-lucide="plus"></i> Vincular
                        </button>
                    </div>
                    <div class="card-body no-padding" id="vinculos-table">${Utils.loading()}</div>
                </div>
            </div>
        `;

        document.getElementById('btn-novo-responsavel').onclick = () => this._modalResponsavel();
        document.getElementById('btn-novo-vinculo').onclick = () => this._modalVinculo();

        await this._load();
        if (window.lucide) lucide.createIcons();
    },

    async _load() {
        try {
            const [resps, vinculos] = await Promise.all([
                API.responsaveis.listar(),
                // Vínculos: não há GET geral — busca via alunos seria N+1.
                // Por ora carrega vazio e o usuário filtra por aluno no modal.
                Promise.resolve([])
            ]);
            this._responsaveis = resps;
            this._vinculos = vinculos;
        } catch (e) {
            Utils.toast('Erro ao carregar: ' + e.message, 'error');
        }
        this._renderResponsaveis();
        this._renderVinculos();
    },

    _renderResponsaveis() {
        const el = document.getElementById('responsaveis-table');
        if (!el) return;

        if (this._responsaveis.length === 0) {
            el.innerHTML = Utils.emptyState('users', 'Nenhum responsável', 'Cadastre o primeiro responsável');
            if (window.lucide) lucide.createIcons();
            return;
        }

        el.innerHTML = `
            <div class="table-wrapper">
                <table>
                    <thead><tr><th>Nome</th><th>CPF</th><th>Telefone</th><th>Email</th><th style="width:60px"></th></tr></thead>
                    <tbody>
                        ${this._responsaveis.map(r => `
                            <tr>
                                <td class="cell-primary">${Utils.escapeHtml(r.nome)}</td>
                                <td>${Utils.escapeHtml(r.cpf || '—')}</td>
                                <td>${Utils.escapeHtml(r.telefone || '—')}</td>
                                <td>${Utils.escapeHtml(r.email || '—')}</td>
                                <td>
                                    <button class="btn-icon" title="Excluir" onclick="Views.responsaveis._excluir(${r.id}, '${Utils.escapeHtml(r.nome)}')">
                                        <i data-lucide="trash-2"></i>
                                    </button>
                                </td>
                            </tr>`).join('')}
                    </tbody>
                </table>
            </div>`;
        if (window.lucide) lucide.createIcons();
    },

    _renderVinculos() {
        const el = document.getElementById('vinculos-table');
        if (!el) return;

        // Mostra orientação: vínculos são consultados por aluno
        el.innerHTML = `
            <div style="padding:30px;text-align:center;color:var(--color-text-secondary);font-size:0.88rem">
                <i data-lucide="link" style="width:32px;height:32px;color:var(--color-text-muted);margin-bottom:8px"></i>
                <p>Os vínculos são consultados por aluno.</p>
                <p style="font-size:0.8rem;margin-top:4px">Use "Vincular" pra criar um novo vínculo.</p>
            </div>`;
        if (window.lucide) lucide.createIcons();
    },

    _modalResponsavel() {
        Utils.openModal(
            'Novo Responsável',
            `
            <form id="form-responsavel">
                <div class="form-group">
                    <label>Nome completo *</label>
                    <input name="nome" required>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label>CPF</label>
                        <input name="cpf" placeholder="000.000.000-00">
                    </div>
                    <div class="form-group">
                        <label>Telefone *</label>
                        <input name="telefone" required placeholder="(11) 99999-9999">
                    </div>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" name="email">
                </div>
            </form>`,
            `
            <button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
            <button class="btn btn-primary" id="btn-salvar-responsavel">Cadastrar</button>`
        );

        document.getElementById('btn-salvar-responsavel').onclick = async () => {
            const form = document.getElementById('form-responsavel');
            if (!form.checkValidity()) { form.reportValidity(); return; }
            try {
                await API.responsaveis.criar(Utils.formData(form));
                Utils.toast('Responsável cadastrado!');
                Utils.closeModal();
                await this._load();
            } catch (e) {
                Utils.toast(e.message, 'error');
            }
        };
    },

    async _modalVinculo() {
        Utils.openModal('Vincular Responsável', '<div class="loading-spinner">Carregando...</div>', '');

        try {
            const [alunos, responsaveis] = await Promise.all([
                API.alunos.listar(),
                API.responsaveis.listar()
            ]);

            Utils.openModal(
                'Vincular Responsável ao Aluno',
                `
                <form id="form-vinculo">
                    <div class="form-row">
                        <div class="form-group">
                            <label>Aluno *</label>
                            <select name="alunoId" required>
                                ${Utils.selectOptions(alunos.map(a => ({ id: a.id, label: a.nome })))}
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Responsável *</label>
                            <select name="responsavelId" required>
                                ${Utils.selectOptions(responsaveis.map(r => ({ id: r.id, label: r.nome })))}
                            </select>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>Parentesco *</label>
                        <select name="parentesco" required>
                            <option value="">Selecione...</option>
                            <option value="Mãe">Mãe</option>
                            <option value="Pai">Pai</option>
                            <option value="Avó">Avó</option>
                            <option value="Avô">Avô</option>
                            <option value="Tio">Tio</option>
                            <option value="Tia">Tia</option>
                            <option value="Responsável legal">Responsável legal</option>
                            <option value="Outro">Outro</option>
                        </select>
                    </div>
                </form>`,
                `
                <button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
                <button class="btn btn-primary" id="btn-salvar-vinculo">Vincular</button>`
            );

            document.getElementById('btn-salvar-vinculo').onclick = async () => {
                const form = document.getElementById('form-vinculo');
                if (!form.checkValidity()) { form.reportValidity(); return; }
                const dto = Utils.formData(form);
                dto.alunoId = Number(dto.alunoId);
                dto.responsavelId = Number(dto.responsavelId);
                try {
                    await API.alunoResponsaveis.criar(dto);
                    Utils.toast('Vínculo criado!');
                    Utils.closeModal();
                } catch (e) {
                    Utils.toast(e.message, 'error');
                }
            };
        } catch (e) {
            Utils.closeModal();
            Utils.toast('Erro ao carregar dados: ' + e.message, 'error');
        }
    },

    _excluir(id, nome) {
        Utils.confirm('Excluir responsável', `Excluir <b>${Utils.escapeHtml(nome)}</b>?`, async () => {
            try {
                await API.responsaveis.excluir(id);
                Utils.toast('Responsável excluído.');
                await this._load();
            } catch (e) {
                Utils.toast(e.message, 'error');
            }
        });
    }
};
