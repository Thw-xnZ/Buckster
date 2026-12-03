'use strict';
document.addEventListener('DOMContentLoaded', () => {
    const busca = document.getElementById('buscaArmarios');
    const linhas = document.querySelectorAll('#tabelaArmarios tr[data-registro]');
    const vazio = document.getElementById('semResultados');
    const normalizar = s => s.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
    const status = document.getElementById('statusArmarios');
    function filtrar() {
        let visiveis = 0;
        linhas.forEach(linha => {
            const texto = Array.from(linha.cells).slice(0,3).map(c => c.textContent).join(' ');
            linha.hidden = !normalizar(texto).includes(normalizar(busca.value.trim())) || (status.value !== "" && linha.dataset.status !== status.value);
            if (!linha.hidden) visiveis++;
        });
        vazio.hidden = linhas.length === 0 || visiveis > 0;
    }
    busca.addEventListener("input", filtrar);
    status.addEventListener("change", filtrar);
});
