/* ============================================================
   UTILS — helpers compartilhados entre todas as views
   ============================================================ */

const Utils = {

    /** Escapa HTML pra evitar XSS ao renderizar dados da API. */
    escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    },

    /** Formata data ISO (yyyy-MM-dd) pra dd/mm/yyyy. */
    fmtDate(iso) {
        if (!iso) return '—';
        const [y, m, d] = iso.split('-');
        return `${d}/${m}/${y}`;
    },

    /** Formata data+hora ISO pra dd/mm/yyyy HH:mm. */
    fmtDateTime(iso) {
        if (!iso) return '—';
        const d = new Date(iso);
        return d.toLocaleString('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' });
    },

    /** Retorna classe de badge conforme o status (PT-BR -> cor). */
    badgeClass(status) {
        const map = {
            // matrícula
            ATIVO: 'badge-success', INATIVO: 'badge-neutral', TRANCADO: 'badge-warning', CANCELADO: 'badge-danger',
            // frequência
            PRESENTE: 'badge-success', FALTA: 'badge-danger', FALTA_JUSTIFICADA: 'badge-warning',
            // relatório
            RASCUNHO: 'badge-neutral', ENVIADO: 'badge-info', LIDO: 'badge-success',
            // solicitação
            PENDENTE: 'badge-warning', EM_ANDAMENTO: 'badge-info', ATENDIDA: 'badge-success',
            // ocorrência (tipo)
            ELOGIO: 'badge-success', OBSERVACAO: 'badge-info', ATENCAO: 'badge-warning', GRAVE: 'badge-danger',
            // avaliação
            PROVA: 'badge-primary', TRABALHO: 'badge-info', SIMULADO: 'badge-warning',
            PARTICIPACAO: 'badge-success', RECUPERACAO: 'badge-danger', OUTRO: 'badge-neutral'
        };
        return map[status] || 'badge-neutral';
    },

    /** Renderiza um badge de status. */
    badge(status) {
        if (!status) return '—';
        return `<span class="badge ${this.badgeClass(status)}">${this.escapeHtml(status.replace(/_/g, ' '))}</span>`;
    },

    /** Estado vazio padronizado. */
    emptyState(icon, title, subtitle) {
        return `
            <div class="empty-state">
                <i data-lucide="${icon}"></i>
                <h4>${title}</h4>
                <p>${subtitle || ''}</p>
            </div>`;
    },

    /** Loading padronizado. */
    loading() {
        return '<div class="loading-spinner">Carregando...</div>';
    },

    /* ============ MODAL ============ */

    openModal(title, bodyHtml, footerHtml = '') {
        document.getElementById('modal-title').textContent = title;
        document.getElementById('modal-body').innerHTML = bodyHtml;
        document.getElementById('modal-footer').innerHTML = footerHtml;
        document.getElementById('modal-overlay').classList.remove('hidden');
        if (window.lucide) lucide.createIcons();
    },

    closeModal() {
        document.getElementById('modal-overlay').classList.add('hidden');
    },

    /** Modal de confirmação simples. onConfirm é chamado ao clicar em "Confirmar". */
    confirm(title, message, onConfirm, confirmLabel = 'Confirmar', danger = true) {
        this.openModal(title, `<p style="font-size:0.9rem;color:var(--color-text-secondary)">${message}</p>`, `
            <button class="btn btn-secondary" onclick="Utils.closeModal()">Cancelar</button>
            <button class="btn ${danger ? 'btn-danger' : 'btn-primary'}" id="confirm-btn">${confirmLabel}</button>
        `);
        document.getElementById('confirm-btn').onclick = () => { this.closeModal(); onConfirm(); };
    },

    /* ============ TOAST ============ */

    toast(message, type = 'success') {
        const icons = { success: 'check-circle', error: 'alert-circle', info: 'info' };
        const container = document.getElementById('toast-container');
        const el = document.createElement('div');
        el.className = `toast ${type}`;
        el.innerHTML = `<i data-lucide="${icons[type] || 'info'}"></i><span>${this.escapeHtml(message)}</span>`;
        container.appendChild(el);
        if (window.lucide) lucide.createIcons();
        setTimeout(() => { el.style.opacity = '0'; el.style.transition = 'opacity 0.3s'; setTimeout(() => el.remove(), 300); }, 3500);
    },

    /* ============ HELPERS DE FORM ============ */

    /** Lê FormData de um form e devolve objeto simples. */
    formData(form) {
        const data = {};
        new FormData(form).forEach((v, k) => { if (v !== '') data[k] = v; });
        return data;
    },

    /** Monta <select> com options. items = [{id, label}] */
    selectOptions(items, placeholder = 'Selecione...') {
        return `<option value="">${placeholder}</option>` +
            items.map(i => `<option value="${i.id}">${this.escapeHtml(i.label)}</option>`).join('');
    },

    /** Extrai valor de input/select pelo id. */
    val(id) {
        const el = document.getElementById(id);
        return el ? el.value : '';
    }
};
