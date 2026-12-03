'use strict';
document.addEventListener('DOMContentLoaded', () => {
    const busca = document.getElementById('buscaClientes');
    const linhas = document.querySelectorAll('#tabelaClientes tr[data-cliente]');
    const vazio = document.getElementById('semResultados');
    const normalizar = s => s.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
    busca.addEventListener('input', () => {
        let visiveis = 0;
        linhas.forEach(linha => {
            const texto = Array.from(linha.cells).slice(0,4).map(c => c.textContent).join(' ');
            linha.hidden = !normalizar(texto).includes(normalizar(busca.value.trim()));
            if (!linha.hidden) visiveis++;
        });
        vazio.hidden = linhas.length === 0 || visiveis > 0;
    });
});
