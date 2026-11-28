/* ============================================================
   APP — router, login, navegação e inicialização
   ============================================================ */

(function () {
    'use strict';

    /* ============ CONFIG ============ */

    const ROUTES = {
        'dashboard':    { view: Views.dashboard,    title: 'Dashboard',    subtitle: 'Visão geral do sistema' },
        'alunos':       { view: Views.alunos,       title: 'Alunos',       subtitle: 'Cadastro e consulta de alunos' },
        'frequencia':   { view: Views.frequencia,   title: 'Frequência',   subtitle: 'Chamada e acompanhamento de presenças' },
        'notas':        { view: Views.notas,        title: 'Notas',        subtitle: 'Avaliações e boletim dos alunos' },
        'ocorrencias':  { view: Views.ocorrencias,  title: 'Ocorrências',  subtitle: 'Registro de comportamento e disciplina' },
        'relatorios':   { view: Views.relatorios,   title: 'Relatórios',   subtitle: 'Relatórios enviados aos responsáveis' },
        'solicitacoes': { view: Views.solicitacoes, title: 'Solicitações', subtitle: 'Pedidos de relatório dos responsáveis' },
        'responsaveis': { view: Views.responsaveis, title: 'Responsáveis', subtitle: 'Responsáveis legais e vínculos com alunos' },
        'estrutura':    { view: Views.estrutura,    title: 'Estrutura',    subtitle: 'Cadastros base do instituto' }
    };

    const DEFAULT_ROUTE = 'dashboard';

    /* ============ ESTADO ============ */

    let currentUser = null;

    /* ============ LOGIN ============ */

    function initLogin() {
        const form = document.getElementById('login-form');
        const profileBtns = document.querySelectorAll('.profile-btn');
        let selectedProfile = 'admin';

        // Seletor de perfil visual
        profileBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                profileBtns.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                selectedProfile = btn.dataset.profile;
            });
        });

        form.addEventListener('submit', (e) => {
            e.preventDefault();
            const email = document.getElementById('login-email').value;
            const nome = email.split('@')[0] || 'Usuário';

            // Sem backend de auth ainda — login é visual
            currentUser = {
                nome: nome.charAt(0).toUpperCase() + nome.slice(1),
                email,
                perfil: selectedProfile
            };

            localStorage.setItem('monitoramento_user', JSON.stringify(currentUser));
            enterApp();
        });
    }

    function enterApp() {
        document.getElementById('login-screen').classList.add('hidden');
        document.getElementById('app').classList.remove('hidden');

        // Preenche dados do usuário na sidebar
        const perfilLabel = { admin: 'Administrador', professor: 'Professor', responsavel: 'Responsável' };
        document.getElementById('user-name').textContent = currentUser.nome;
        document.getElementById('user-role').textContent = perfilLabel[currentUser.perfil] || 'Usuário';
        document.getElementById('user-avatar').textContent = currentUser.nome.charAt(0).toUpperCase();

        // Data no topbar
        document.getElementById('topbar-date').textContent =
            new Date().toLocaleDateString('pt-BR', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });

        // Logout
        document.getElementById('btn-logout').onclick = () => {
            localStorage.removeItem('monitoramento_user');
            currentUser = null;
            document.getElementById('app').classList.add('hidden');
            document.getElementById('login-screen').classList.remove('hidden');
        };

        // Modal close
        document.getElementById('modal-close').onclick = Utils.closeModal;
        document.getElementById('modal-overlay').addEventListener('click', (e) => {
            if (e.target.id === 'modal-overlay') Utils.closeModal();
        });

        // Roteador
        window.addEventListener('hashchange', route);
        route(); // rota inicial
    }

    /* ============ ROUTER ============ */

    async function route() {
        const hash = window.location.hash.replace('#/', '') || DEFAULT_ROUTE;
        const routeConfig = ROUTES[hash] || ROUTES[DEFAULT_ROUTE];

        // Atualiza título e subtítulo
        document.getElementById('page-title').textContent = routeConfig.title;
        document.getElementById('page-subtitle').textContent = routeConfig.subtitle;

        // Atualiza nav ativo
        document.querySelectorAll('.nav-item').forEach(item => {
            item.classList.toggle('active', item.dataset.view === hash);
        });

        // Renderiza view
        const container = document.getElementById('view-container');
        container.innerHTML = Utils.loading();
        try {
            await routeConfig.view.render(container);
        } catch (e) {
            container.innerHTML = Utils.emptyState('alert-circle', 'Erro ao carregar', e.message);
            if (window.lucide) lucide.createIcons();
        }
    }

    /* ============ INIT ============ */

    document.addEventListener('DOMContentLoaded', () => {
        // Ícones Lucide
        if (window.lucide) lucide.createIcons();

        initLogin();

        // Sessão persistida?
        const saved = localStorage.getItem('monitoramento_user');
        if (saved) {
            try {
                currentUser = JSON.parse(saved);
                enterApp();
            } catch {
                localStorage.removeItem('monitoramento_user');
            }
        }
    });
})();
