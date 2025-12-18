/**
 * Time Trends Page JavaScript
 * Handlers for room selection on the time-trends dashboard
 */

async function onRoomSelected(roomId) {
    console.log('Room selected for time trends:', roomId);

    // Store the selected room
    window.currentRoomId = roomId;
    const period = window.currentPeriod || '7d';

    // Get device IDs for this room
    if (typeof getCurrentRoomDeviceIds === 'function') {
        const deviceIds = getCurrentRoomDeviceIds();
        if (deviceIds && deviceIds.length > 0) {
            const deviceId = deviceIds[0];

            // Use modular chart system
            if (window.ChartTimeTrends) {
                await window.ChartTimeTrends.initTimeTrendsCharts(deviceId, period);
            } else if (window.SensorCharts?.initTimeTrendsCharts) {
                await window.SensorCharts.initTimeTrendsCharts(deviceId, period);
            }
        }
    }
}

// Handle period button clicks
document.addEventListener('DOMContentLoaded', function() {
    const periodButtons = document.querySelectorAll('.chart-control-btn');

    periodButtons.forEach(btn => {
        btn.addEventListener('click', async function() {
            // Update active state
            periodButtons.forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            // Get period from button text
            const period = this.textContent.trim().toLowerCase();
            window.currentPeriod = period;

            // Reload charts with new period
            if (typeof showRoomLoading === 'function') showRoomLoading(true);
            try {
                const deviceId = window.currentRoomId || 101;
                if (period === '24h') {
                    await loadHourlyTemperatureChart(deviceId);
                } else if (period === '7d') {
                    await load7DayTemperatureChart(deviceId);
                } else {
                    if (window.ChartTimeTrends) {
                        await window.ChartTimeTrends.initTimeTrendsCharts(deviceId, period);
                    } else if (window.SensorCharts?.initTimeTrendsCharts) {
                        await window.SensorCharts.initTimeTrendsCharts(deviceId, period);
                    }
                }

            } finally {
                if (typeof showRoomLoading === 'function') showRoomLoading(false);
            }
        });
    });
});

async function loadHourlyTemperatureChart(deviceId) {
    const response = await fetch("/pages/api/hourly/temperature");
    const data = await response.json();

    const labels = data.map(d => d.hour);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("temperatureChart");
    if (!canvas) return;

    // Destroy previous chart if it exists
    if (window.temperatureChartInstance) {
        window.temperatureChartInstance.destroy();
    }

    window.temperatureChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels: labels,
            datasets: [{
                label: "Temperature (°C) – Previous Day",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                x: {
                    title: { display: true, text: "Hour" }
                },
                y: {
                    title: { display: true, text: "Temperature (°C)" }
                }
            }
        }
    });
}

async function load7DayTemperatureChart(deviceId) {
    const response = await fetch("/pages/api/trends/temperature/7d");
    const data = await response.json();

    const labels = data.map(d => d.date);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("temperatureChart");
    if (!canvas) return;

    if (window.temperatureChartInstance) {
        window.temperatureChartInstance.destroy();
    }

    window.temperatureChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels: labels,
            datasets: [{
                label: "Temperature (7-Day Trend)",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                x: {
                    title: { display: true, text: "Date" }
                },
                y: {
                    title: { display: true, text: "Temperature (°C)" }
                }
            }
        }
    });
}
