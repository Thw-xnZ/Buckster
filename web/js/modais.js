'use strict';
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-abrir]').forEach(botao => {
        botao.addEventListener('click', () => {
            const modal = document.getElementById(botao.dataset.abrir);
            if (!modal) return;
            if (botao.dataset.armario) modal.querySelector('[name="txtarmario"]').value = botao.dataset.armario;
            else if (modal.id === 'novaReserva') modal.querySelector('[name="txtarmario"]').value = '';
            modal.showModal();
        });
    });
    document.querySelectorAll('[data-fechar]').forEach(botao => {
        botao.addEventListener('click', () => botao.closest('dialog').close());
    });
    const busca = document.getElementById('busca');
    const status = document.getElementById('filtroStatus');
    const local = document.getElementById('filtroLocal');
    const normalizar = texto => texto.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
    function filtrar() {
        document.querySelectorAll('#tabelaReservas tbody tr[data-status]').forEach(linha => {
            linha.hidden = !normalizar(linha.textContent).includes(normalizar(busca.value)) ||
                (status.value !== '' && linha.dataset.status !== status.value) ||
                !normalizar(linha.dataset.local).includes(normalizar(local.value));
        });
    }
    if (busca && status && local) {
        busca.addEventListener('input', filtrar);
        status.addEventListener('change', filtrar);
        local.addEventListener('input', filtrar);
    }
});
document.addEventListener('submit', evento => {
    const op = evento.submitter && evento.submitter.value;
    if ((op === 'FINALIZAR' || op === 'CANCELAR') && !window.confirm(op === 'FINALIZAR' ? 'Confirmar a devolução e finalizar a reserva?' : 'Confirmar o cancelamento da reserva?')) evento.preventDefault();
});
