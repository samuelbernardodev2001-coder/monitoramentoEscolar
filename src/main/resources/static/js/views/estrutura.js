/* ============================================================
   VIEW: Estrutura Escolar — anos letivos, cursos, turmas,
   disciplinas, professores, matrículas e vínculos
   ============================================================ */

window.Views = window.Views || {};

Views.estrutura = {
    title: 'Estrutura Escolar',
    subtitle: 'Cadastros base do instituto',

    _tab: 'anos',
    _data: { anos: [], cursos: [], turmas: [], disciplinas: [], professores: [], matriculas: [], alunos: [] },

    async render(container) {
        container.innerHTML = `
            <div class="card">
                <div class="card-header" style="gap:8px;flex-wrap:wrap">
                    ${['anos|Anos Letivos','cursos|Cursos','turmas|Turmas','disciplinas|Disciplinas','professores|Professores','matriculas|Matrículas','vinculos|Vínculos'].map(t => {
                        const [key, label] = t.split('|');
                        return `<button class="btn btn-sm ${this._tab === key ? 'btn-primary' : 'btn-secondary'}" data-tab="${key}">${label}</button>`;
                    }).join('')}
                </div>
                <div class="card-body" id="estrutura-content">${Utils.loading()}</div>
            </div>
        `;

        container.querySelectorAll('[data-tab]').forEach(btn => {
            btn.onclick = () => { this._tab = btn.dataset.tab; this.render(container); };
        });

        await this._load();
        this._renderTab();
        if (window.lucide) lucide.createIcons();
    },

    async _load() {
        const [anos, cursos, turmas, disciplinas, professores, matriculas, alunos] = await Promise.all([
            API.estrutura.anosLetivos().catch(() => []),
            API.estrutura.cursos().catch(() => []),
            API.estrutura.turmas().catch(() => []),
            API.estrutura.disciplinas().catch(() => []),
            API.estrutura.professores().catch(() => []),
            API.estrutura.matriculas().catch(() => []),
            API.alunos.listar().catch(() => [])
        ]);
        this._data = { anos, cursos, turmas, disciplinas, professores, matriculas, alunos };
    },

    _renderTab() {
        const el = document.getElementById('estrutura-content');
        if (!el) return;

        switch (this._tab) {
            case 'anos': this._renderAnos(el); break;
            case 'cursos': this._renderCursos(el); break;
            case 'turmas': this._renderTurmas(el); break;
            case 'disciplinas': this._renderDisciplinas(el); break;
            case 'professores': this._renderProfessores(el); break;
            case 'matriculas': this._renderMatriculas(el); break;
            case 'vinculos': this._renderVinculos(el); break;
        }
        if (window.lucide) lucide.createIcons();
    },

    /* ============ ANOS LETIVOS ============ */
    _renderAnos(el) {
        el.innerHTML = `
            <div style="margin-bottom:16px;text-align:right">
                <button class="btn btn-primary btn-sm" onclick="Views.estrutura._modalAno()"><i data-lucide="plus"></i> Novo ano</button>
            </div>
            ${this._data.anos.length === 0 ? Utils.emptyState('calendar', 'Nenhum ano letivo', 'Cadastre o primeiro ano') : `
            <div class="table-wrapper"><table>
                <thead><tr><th>Ano</th><th>Início</th><th>Fim</th></tr></thead>
                <tbody>${this._data.anos.map(a => `
                    <tr><td class="cell-primary">${Utils.escapeHtml(a.ano)}</td>
                    <td>${Utils.fmtDate(a.dataInicio)}</td><td>${Utils.fmtDate(a.dataFim)}</td></tr>`).join('')}
                </tbody></table></div>`}`;
    },

    _modalAno() {
        Utils.openModal('Novo Ano Letivo', `
            <form id="form-ano">
                <div class="form-group"><label>Ano *</label><input name="ano" required placeholder="Ex: 2026"></div>
                <div class="form-row">
                    <div class="form-group"><label>Data início</label><input type="date" name="dataInicio"></div>
                    <div class="form-group"><label>Data fim</label><input type="date" name="dataFim"></div>
                </div>
            </form>`,
            `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
             <button class="btn btn-primary" id="btn-save">Salvar</button>`);
        document.getElementById('btn-save').onclick = async () => {
            try {
                await API.estrutura.criarAnoLetivo(Utils.formData(document.getElementById('form-ano')));
                Utils.toast('Ano letivo criado!'); Utils.closeModal(); await this.render(document.getElementById('view-container'));
            } catch (e) { Utils.toast(e.message, 'error'); }
        };
    },

    /* ============ CURSOS ============ */
    _renderCursos(el) {
        el.innerHTML = `
            <div style="margin-bottom:16px;text-align:right">
                <button class="btn btn-primary btn-sm" onclick="Views.estrutura._modalCurso()"><i data-lucide="plus"></i> Novo curso</button>
            </div>
            ${this._data.cursos.length === 0 ? Utils.emptyState('school', 'Nenhum curso', 'Cadastre o primeiro curso') : `
            <div class="grid-3">${this._data.cursos.map(c => `
                <div class="card" style="margin:0">
                    <div class="card-body">
                        <h4 style="margin-bottom:4px">${Utils.escapeHtml(c.nome)}</h4>
                        <p style="font-size:0.82rem;color:var(--color-text-secondary);margin-bottom:12px">${Utils.escapeHtml(c.descricao || 'Sem descrição')}</p>
                        <div style="font-size:0.78rem;color:var(--color-text-muted)">
                            <strong>Séries:</strong> ${(c.series || []).map(s => Utils.escapeHtml(s.nome)).join(', ') || '—'}
                        </div>
                        <button class="btn btn-secondary btn-sm" style="margin-top:12px" onclick="Views.estrutura._modalSerie(${c.id}, '${Utils.escapeHtml(c.nome)}')">+ Série</button>
                    </div>
                </div>`).join('')}</div>`}`;
    },

    _modalCurso() {
        Utils.openModal('Novo Curso', `
            <form id="form-curso">
                <div class="form-group"><label>Nome *</label><input name="nome" required></div>
                <div class="form-group"><label>Descrição</label><textarea name="descricao"></textarea></div>
            </form>`,
            `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
             <button class="btn btn-primary" id="btn-save">Salvar</button>`);
        document.getElementById('btn-save').onclick = async () => {
            try {
                await API.estrutura.criarCurso(Utils.formData(document.getElementById('form-curso')));
                Utils.toast('Curso criado!'); Utils.closeModal(); await this.render(document.getElementById('view-container'));
            } catch (e) { Utils.toast(e.message, 'error'); }
        };
    },

    _modalSerie(cursoId, cursoNome) {
        Utils.openModal(`Nova Série — ${cursoNome}`, `
            <form id="form-serie">
                <div class="form-group"><label>Nome da série *</label><input name="nome" required placeholder="Ex: 1º Ano"></div>
            </form>`,
            `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
             <button class="btn btn-primary" id="btn-save">Salvar</button>`);
        document.getElementById('btn-save').onclick = async () => {
            try {
                await API.estrutura.criarSerie(cursoId, Utils.val ? document.querySelector('#form-serie [name=nome]').value : '');
                Utils.toast('Série criada!'); Utils.closeModal(); await this.render(document.getElementById('view-container'));
            } catch (e) { Utils.toast(e.message, 'error'); }
        };
    },

    /* ============ TURMAS ============ */
    _renderTurmas(el) {
        el.innerHTML = `
            <div style="margin-bottom:16px;text-align:right">
                <button class="btn btn-primary btn-sm" onclick="Views.estrutura._modalTurma()"><i data-lucide="plus"></i> Nova turma</button>
            </div>
            ${this._data.turmas.length === 0 ? Utils.emptyState('school', 'Nenhuma turma', 'Cadastre a primeira turma') : `
            <div class="table-wrapper"><table>
                <thead><tr><th>Nome</th><th>Série</th><th>Ano Letivo</th><th>Turno</th></tr></thead>
                <tbody>${this._data.turmas.map(t => `
                    <tr><td class="cell-primary">${Utils.escapeHtml(t.nome)}</td>
                    <td>${Utils.escapeHtml(t.serieNome || '—')}</td>
                    <td>${Utils.escapeHtml(t.anoLetivoAno || t.anoLetivo || '—')}</td>
                    <td>${Utils.badge(t.turno)}</td></tr>`).join('')}
                </tbody></table></div>`}`;
    },

    async _modalTurma() {
        Utils.openModal('Nova Turma', '<div class="loading-spinner">Carregando...</div>', '');
        try {
            const cursos = await API.estrutura.cursos();
            // Achata séries de todos os cursos num select só
            const series = [];
            cursos.forEach(c => (c.series || []).forEach(s => series.push({ id: s.id, label: `${s.nome} — ${c.nome}` })));
            const anos = await API.estrutura.anosLetivos();

            Utils.openModal('Nova Turma', `
                <form id="form-turma">
                    <div class="form-group"><label>Nome *</label><input name="nome" required placeholder="Ex: 1º Ano Manhã A"></div>
                    <div class="form-row">
                        <div class="form-group"><label>Turno *</label>
                            <select name="turno" required>
                                <option value="MANHA">Manhã</option>
                                <option value="TARDE">Tarde</option>
                                <option value="NOITE">Noite</option>
                            </select></div>
                        <div class="form-group"><label>Série *</label>
                            <select name="serieId" required>${Utils.selectOptions(series)}</select></div>
                    </div>
                    <div class="form-group"><label>Ano letivo *</label>
                        <select name="anoLetivoId" required>${Utils.selectOptions(anos.map(a => ({ id: a.id, label: a.ano })))}</select></div>
                </form>`,
                `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
                 <button class="btn btn-primary" id="btn-save">Salvar</button>`);
            document.getElementById('btn-save').onclick = async () => {
                const dto = Utils.formData(document.getElementById('form-turma'));
                dto.serieId = Number(dto.serieId); dto.anoLetivoId = Number(dto.anoLetivoId);
                try {
                    await API.estrutura.criarTurma(dto);
                    Utils.toast('Turma criada!'); Utils.closeModal(); await this.render(document.getElementById('view-container'));
                } catch (e) { Utils.toast(e.message, 'error'); }
            };
        } catch (e) { Utils.closeModal(); Utils.toast(e.message, 'error'); }
    },

    /* ============ DISCIPLINAS ============ */
    _renderDisciplinas(el) {
        el.innerHTML = `
            <div style="margin-bottom:16px;text-align:right">
                <button class="btn btn-primary btn-sm" onclick="Views.estrutura._modalDisciplina()"><i data-lucide="plus"></i> Nova disciplina</button>
            </div>
            ${this._data.disciplinas.length === 0 ? Utils.emptyState('book-open', 'Nenhuma disciplina', 'Cadastre a primeira disciplina') : `
            <div class="table-wrapper"><table>
                <thead><tr><th>Nome</th><th>Descrição</th><th>Série</th></tr></thead>
                <tbody>${this._data.disciplinas.map(d => `
                    <tr><td class="cell-primary">${Utils.escapeHtml(d.nome)}</td>
                    <td>${Utils.escapeHtml(d.descricao || '—')}</td>
                    <td>${Utils.escapeHtml(d.serieNome || '—')}</td></tr>`).join('')}
                </tbody></table></div>`}`;
    },

    async _modalDisciplina() {
        Utils.openModal('Nova Disciplina', '<div class="loading-spinner">Carregando...</div>', '');
        try {
            const cursos = await API.estrutura.cursos();
            const series = [];
            cursos.forEach(c => (c.series || []).forEach(s => series.push({ id: s.id, label: `${s.nome} — ${c.nome}` })));

            Utils.openModal('Nova Disciplina', `
                <form id="form-disciplina">
                    <div class="form-group"><label>Nome *</label><input name="nome" required placeholder="Ex: Matemática"></div>
                    <div class="form-group"><label>Descrição</label><input name="descricao"></div>
                    <div class="form-group"><label>Série *</label>
                        <select name="serieId" required>${Utils.selectOptions(series)}</select></div>
                </form>`,
                `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
                 <button class="btn btn-primary" id="btn-save">Salvar</button>`);
            document.getElementById('btn-save').onclick = async () => {
                const dto = Utils.formData(document.getElementById('form-disciplina'));
                dto.serieId = Number(dto.serieId);
                try {
                    await API.estrutura.criarDisciplina(dto);
                    Utils.toast('Disciplina criada!'); Utils.closeModal(); await this.render(document.getElementById('view-container'));
                } catch (e) { Utils.toast(e.message, 'error'); }
            };
        } catch (e) { Utils.closeModal(); Utils.toast(e.message, 'error'); }
    },

    /* ============ PROFESSORES ============ */
    _renderProfessores(el) {
        el.innerHTML = `
            <div style="margin-bottom:16px;text-align:right">
                <button class="btn btn-primary btn-sm" onclick="Views.estrutura._modalProfessor()"><i data-lucide="plus"></i> Novo professor</button>
            </div>
            ${this._data.professores.length === 0 ? Utils.emptyState('book-open', 'Nenhum professor', 'Cadastre o primeiro professor') : `
            <div class="table-wrapper"><table>
                <thead><tr><th>Nome</th><th>Formação</th><th>CPF</th><th>Email</th><th>Telefone</th></tr></thead>
                <tbody>${this._data.professores.map(p => `
                    <tr><td class="cell-primary">${Utils.escapeHtml(p.nome)}</td>
                    <td>${Utils.escapeHtml(p.formacao || '—')}</td>
                    <td>${Utils.escapeHtml(p.cpf || '—')}</td>
                    <td>${Utils.escapeHtml(p.email || '—')}</td>
                    <td>${Utils.escapeHtml(p.telefone || '—')}</td></tr>`).join('')}
                </tbody></table></div>`}`;
    },

    _modalProfessor() {
        Utils.openModal('Novo Professor', `
            <form id="form-professor">
                <div class="form-group"><label>Nome *</label><input name="nome" required></div>
                <div class="form-group"><label>Formação</label><input name="formacao" placeholder="Ex: Licenciatura em Matemática"></div>
                <div class="form-row">
                    <div class="form-group"><label>CPF</label><input name="cpf"></div>
                    <div class="form-group"><label>Telefone</label><input name="telefone"></div>
                </div>
                <div class="form-group"><label>Email</label><input type="email" name="email"></div>
            </form>`,
            `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
             <button class="btn btn-primary" id="btn-save">Salvar</button>`);
        document.getElementById('btn-save').onclick = async () => {
            try {
                await API.estrutura.criarProfessor(Utils.formData(document.getElementById('form-professor')));
                Utils.toast('Professor criado!'); Utils.closeModal(); await this.render(document.getElementById('view-container'));
            } catch (e) { Utils.toast(e.message, 'error'); }
        };
    },

    /* ============ MATRICULAS ============ */
    _renderMatriculas(el) {
        el.innerHTML = `
            <div style="margin-bottom:16px;text-align:right">
                <button class="btn btn-primary btn-sm" onclick="Views.estrutura._modalMatricula()"><i data-lucide="plus"></i> Nova matrícula</button>
            </div>
            ${this._data.matriculas.length === 0 ? Utils.emptyState('clipboard-check', 'Nenhuma matrícula', 'Matricule o primeiro aluno') : `
            <div class="table-wrapper"><table>
                <thead><tr><th>Aluno</th><th>Turma</th><th>Status</th></tr></thead>
                <tbody>${this._data.matriculas.map(m => `
                    <tr><td class="cell-primary">${Utils.escapeHtml(m.alunoNome || '—')}</td>
                    <td>${Utils.escapeHtml(m.turmaNome || '—')}</td>
                    <td>${Utils.badge(m.status)}</td></tr>`).join('')}
                </tbody></table></div>`}`;
    },

    _modalMatricula() {
        Utils.openModal('Nova Matrícula', `
            <form id="form-matricula">
                <div class="form-row">
                    <div class="form-group"><label>Aluno *</label>
                        <select name="alunoId" required>${Utils.selectOptions(this._data.alunos.map(a => ({ id: a.id, label: a.nome })))}</select></div>
                    <div class="form-group"><label>Turma *</label>
                        <select name="turmaId" required>${Utils.selectOptions(this._data.turmas.map(t => ({ id: t.id, label: t.nome })))}</select></div>
                </div>
                <div class="form-group"><label>Status</label>
                    <select name="status">
                        <option value="ATIVO">Ativo</option>
                        <option value="INATIVO">Inativo</option>
                        <option value="TRANCADO">Trancado</option>
                    </select></div>
            </form>`,
            `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
             <button class="btn btn-primary" id="btn-save">Salvar</button>`);
        document.getElementById('btn-save').onclick = async () => {
            const dto = Utils.formData(document.getElementById('form-matricula'));
            dto.alunoId = Number(dto.alunoId); dto.turmaId = Number(dto.turmaId);
            try {
                await API.estrutura.criarMatricula(dto);
                Utils.toast('Matrícula criada!'); Utils.closeModal(); await this.render(document.getElementById('view-container'));
            } catch (e) { Utils.toast(e.message, 'error'); }
        };
    },

    /* ============ VÍNCULOS TURMA-DISCIPLINA ============ */
    _renderVinculos(el) {
        el.innerHTML = `
            <div style="margin-bottom:16px;text-align:right">
                <button class="btn btn-primary btn-sm" onclick="Views.estrutura._modalVinculo()"><i data-lucide="plus"></i> Novo vínculo</button>
            </div>
            <div class="empty-state">
                <i data-lucide="link"></i>
                <h4>Vínculos turma ↔ disciplina</h4>
                <p>Crie vínculos pra definir quais disciplinas cada turma tem.<br>
                Depois vincule professores em Professor-Disciplina.</p>
            </div>`;
    },

    _modalVinculo() {
        Utils.openModal('Vincular Disciplina à Turma', `
            <form id="form-vinculo">
                <div class="form-row">
                    <div class="form-group"><label>Turma *</label>
                        <select name="turmaId" required>${Utils.selectOptions(this._data.turmas.map(t => ({ id: t.id, label: t.nome })))}</select></div>
                    <div class="form-group"><label>Disciplina *</label>
                        <select name="disciplinaId" required>${Utils.selectOptions(this._data.disciplinas.map(d => ({ id: d.id, label: d.nome })))}</select></div>
                </div>
            </form>`,
            `<button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
             <button class="btn btn-primary" id="btn-save">Vincular</button>`);
        document.getElementById('btn-save').onclick = async () => {
            const dto = Utils.formData(document.getElementById('form-vinculo'));
            dto.turmaId = Number(dto.turmaId); dto.disciplinaId = Number(dto.disciplinaId);
            try {
                await API.estrutura.criarTurmaDisciplina(dto);
                Utils.toast('Vínculo criado!'); Utils.closeModal();
            } catch (e) { Utils.toast(e.message, 'error'); }
        };
    }
};
