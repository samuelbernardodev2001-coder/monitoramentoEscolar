/* ============================================================
   VIEW: Dashboard — visão geral com cards de estatísticas
   ============================================================ */

window.Views = window.Views || {};

Views.dashboard = {
    title: 'Dashboard',
    subtitle: 'Visão geral do sistema',

    async render(container) {
        container.innerHTML = Utils.loading();

        // Carrega tudo em paralelo — Promise.all é mais rápido que sequencial
        const [alunos, matriculas, turmas, ocorrencias, relatorios, solicitacoes] =
            await Promise.all([
                API.alunos.listar().catch(() => []),
                API.matriculas.listar().catch(() => []),
                API.estrutura.turmas().catch(() => []),
                API.ocorrencias.porTipo('GRAVE').catch(() => []),
                API.relatorios.listar().catch(() => []),
                API.solicitacoes.listar().catch(() => [])
            ]);

        const totalAlunos = alunos.length;
        const totalMatriculas = matriculas.length;
        const totalTurmas = turmas.length;
        const totalRelatorios = relatorios.length;
        const solicitacoesPendentes = solicitacoes.filter(s => s.status === 'PENDENTE').length;

        // Ocorrências graves = alerta pro dashboard
        const graves = ocorrencias.filter(o => o.tipo === 'GRAVE').length;

        container.innerHTML = `
            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-icon indigo"><i data-lucide="user-round"></i></div>
                    <div class="stat-info">
                        <div class="stat-value">${totalAlunos}</div>
                        <div class="stat-label">Alunos cadastrados</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon green"><i data-lucide="clipboard-check"></i></div>
                    <div class="stat-info">
                        <div class="stat-value">${totalMatriculas}</div>
                        <div class="stat-label">Matrículas ativas</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon blue"><i data-lucide="school"></i></div>
                    <div class="stat-info">
                        <div class="stat-value">${totalTurmas}</div>
                        <div class="stat-label">Turmas</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon ${solicitacoesPendentes > 0 ? 'amber' : 'green'}">
                        <i data-lucide="inbox"></i>
                    </div>
                    <div class="stat-info">
                        <div class="stat-value">${solicitacoesPendentes}</div>
                        <div class="stat-label">Solicitações pendentes</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon ${graves > 0 ? 'red' : 'green'}">
                        <i data-lucide="alert-triangle"></i>
                    </div>
                    <div class="stat-info">
                        <div class="stat-value">${graves}</div>
                        <div class="stat-label">Ocorrências graves</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon blue"><i data-lucide="file-text"></i></div>
                    <div class="stat-info">
                        <div class="stat-value">${totalRelatorios}</div>
                        <div class="stat-label">Relatórios gerados</div>
                    </div>
                </div>
            </div>

            <div class="grid-2">
                <div class="card">
                    <div class="card-header">
                        <h3>Últimos alunos</h3>
                        <a href="#/alunos" class="btn btn-secondary btn-sm">Ver todos</a>
                    </div>
                    <div class="card-body no-padding">
                        ${alunos.length === 0 ? Utils.emptyState('user-round', 'Nenhum aluno', 'Cadastre o primeiro aluno') : `
                        <div class="table-wrapper">
                            <table>
                                <thead><tr><th>Nome</th><th>CPF</th><th>Telefone</th></tr></thead>
                                <tbody>
                                    ${alunos.slice(0, 5).map(a => `
                                        <tr>
                                            <td class="cell-primary">${Utils.escapeHtml(a.nome)}</td>
                                            <td>${Utils.escapeHtml(a.cpf || '—')}</td>
                                            <td>${Utils.escapeHtml(a.telefone || '—')}</td>
                                        </tr>`).join('')}
                                </tbody>
                            </table>
                        </div>`}
                    </div>
                </div>

                <div class="card">
                    <div class="card-header">
                        <h3>Solicitações recentes</h3>
                        <a href="#/solicitacoes" class="btn btn-secondary btn-sm">Ver todas</a>
                    </div>
                    <div class="card-body no-padding">
                        ${solicitacoes.length === 0 ? Utils.emptyState('inbox', 'Nenhuma solicitação', 'Os responsáveis ainda não pediram relatórios') : `
                        <div class="table-wrapper">
                            <table>
                                <thead><tr><th>Aluno</th><th>Tipo</th><th>Status</th></tr></thead>
                                <tbody>
                                    ${solicitacoes.slice(0, 5).map(s => `
                                        <tr>
                                            <td class="cell-primary">${Utils.escapeHtml(s.alunoNome)}</td>
                                            <td>${Utils.escapeHtml(s.tipo)}</td>
                                            <td>${Utils.badge(s.status)}</td>
                                        </tr>`).join('')}
                                </tbody>
                            </table>
                        </div>`}
                    </div>
                </div>
            </div>
        `;

        if (window.lucide) lucide.createIcons();
    }
};
