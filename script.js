document.addEventListener('DOMContentLoaded', () => {

    const initialLogs = [
        { time: '20:42:10', meterId: 'MTR-IND-502', sector: 'Industrial', volume: 94.2, sigma: '+3.8σ', status: 'CRITICAL_BREACH' },
        { time: '20:30:05', meterId: 'MTR-AGR-204', sector: 'Agricultural', volume: 78.0, sigma: '+3.1σ', status: 'ANOMALY_WARNING' }
    ];

    let chartInstance = null;
    let autoStreamInterval = null;

    function initChart() {
        const ctx = document.getElementById('extractionChart').getContext('2d');
        
        const gradient = ctx.createLinearGradient(0, 0, 0, 300);
        gradient.addColorStop(0, 'rgba(0, 255, 102, 0.4)');
        gradient.addColorStop(1, 'rgba(0, 255, 102, 0.0)');

        chartInstance = new Chart(ctx, {
            type: 'line',
            data: {
                labels: ['15:00', '16:00', '17:00', '18:00', '19:00', '20:00', 'Current'],
                datasets: [
                    {
                        label: 'Extraction Volume (kL)',
                        data: [22, 25, 21, 28, 24, 26, 32],
                        borderColor: '#00ff66',
                        borderWidth: 2,
                        backgroundColor: gradient,
                        fill: true,
                        tension: 0.3,
                        pointBackgroundColor: '#00ff66',
                        pointBorderColor: '#ffffff',
                        pointHoverRadius: 6
                    },
                    {
                        label: '3σ Baseline Cap (35 kL)',
                        data: [35, 35, 35, 35, 35, 35, 35],
                        borderColor: '#ff3366',
                        borderDash: [5, 5],
                        borderWidth: 1.5,
                        pointRadius: 0,
                        fill: false
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        labels: { color: '#00ff66', font: { family: 'Fira Code', size: 11 } }
                    }
                },
                scales: {
                    x: {
                        grid: { color: 'rgba(0, 255, 102, 0.1)' },
                        ticks: { color: '#6b8e73', font: { family: 'Fira Code' } }
                    },
                    y: {
                        beginAtZero: true,
                        grid: { color: 'rgba(0, 255, 102, 0.1)' },
                        ticks: { color: '#6b8e73', font: { family: 'Fira Code' } },
                        title: { display: true, text: 'EXTRACTION (kL)', color: '#6b8e73' }
                    }
                }
            }
        });
    }

    function renderLogs(logs) {
        const tableBody = document.getElementById('auditTableBody');
        tableBody.innerHTML = '';

        logs.forEach(log => {
            const isCritical = log.status === 'CRITICAL_BREACH';
            const badgeClass = isCritical ? 'bg-danger-subtle text-danger' : 'bg-neon-subtle text-neon';
            
            const row = `
                <tr>
                    <td class="ps-4 fw-mono text-muted">${log.time}</td>
                    <td class="fw-bold text-neon">${log.meterId}</td>
                    <td><span class="badge bg-neon-subtle">${log.sector}</span></td>
                    <td class="fw-bold text-white">${log.volume} kL</td>
                    <td class="text-danger fw-bold">${log.sigma}</td>
                    <td>
                        <span class="badge ${badgeClass}">
                            <i class="fa-solid fa-triangle-exclamation me-1"></i> ${log.status}
                        </span>
                    </td>
                </tr>
            `;
            tableBody.innerHTML += row;
        });
    }

    function handleIngest(e) {
        e.preventDefault();
        
        const meterId = document.getElementById('inputMeterId').value;
        const volume = parseFloat(document.getElementById('inputVolume').value);
        if (isNaN(volume)) return;

        let sector = 'Residential';
        let baseline = 35.0;
        if (meterId.includes('AGR')) { sector = 'Agricultural'; baseline = 65.0; }
        if (meterId.includes('IND')) { sector = 'Industrial'; baseline = 90.0; }

        const currentTime = new Date().toLocaleTimeString('en-US', { hour12: false });

        chartInstance.data.labels.shift();
        chartInstance.data.labels.push(currentTime.substring(0, 5));
        chartInstance.data.datasets[0].data.shift();
        chartInstance.data.datasets[0].data.push(volume);
        chartInstance.update();

        if (volume > baseline) {
            const dev = ((volume - baseline) / 5.0 + 3.0).toFixed(1);
            initialLogs.unshift({
                time: currentTime,
                meterId: meterId,
                sector: sector,
                volume: volume,
                sigma: `+${dev}σ`,
                status: volume > 90 ? 'CRITICAL_BREACH' : 'ANOMALY_WARNING'
            });
            renderLogs(initialLogs);

            const anomalyKpi = document.getElementById('kpiAnomalies');
            const currentVal = parseInt(anomalyKpi.innerText);
            anomalyKpi.childNodes[0].nodeValue = (currentVal + 1) + ' ';
        }

        document.getElementById('inputVolume').value = '';
    }

    function toggleAutoStream(enabled) {
        if (enabled) {
            autoStreamInterval = setInterval(() => {
                const randomVol = (Math.random() * 85 + 15).toFixed(1);
                document.getElementById('inputVolume').value = randomVol;
                document.getElementById('ingestForm').dispatchEvent(new Event('submit'));
            }, 3000);
        } else {
            clearInterval(autoStreamInterval);
        }
    }

    initChart();
    renderLogs(initialLogs);

    document.getElementById('ingestForm').addEventListener('submit', handleIngest);
    document.getElementById('autoStreamSwitch').addEventListener('change', (e) => toggleAutoStream(e.target.checked));
});