// Investigación adicional: integración básica de Chart.js mediante un script local.
var canvas = document.getElementById('graficoPrestamos');
if (canvas && typeof Chart !== 'undefined') {
    new Chart(canvas, {
        type: 'bar',
        data: {
            labels: ['Activos', 'Atrasados', 'Devueltos'],
            datasets: [{
                label: 'Cantidad de préstamos',
                data: [Number(canvas.dataset.activos), Number(canvas.dataset.atrasados), Number(canvas.dataset.devueltos)],
                backgroundColor: ['#198754', '#dc3545', '#6c757d']
            }]
        },
        options: {
            scales: {
                y: {beginAtZero: true, ticks: {precision: 0, color: '#f5f5f5'}},
                x: {ticks: {color: '#f5f5f5'}}
            },
            plugins: {legend: {labels: {color: '#f5f5f5'}}}
        }
    });
}
