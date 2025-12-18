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
                    await loadHourlyHumidityChart(deviceId);
                    await loadHourlyCO2Chart(deviceId);
                    await loadHourlyNoiseChart(deviceId);
                    await loadHourlyTVOCChart(deviceId);
                    await loadHourlyOccupancyChart(deviceId);
                } else if (period === '7d') {
                    await load7DayTemperatureChart(deviceId);
                    await load7DayHumidityChart(deviceId);
                    await load7DayCO2Chart(deviceId);
                    await load7DayNoiseChart(deviceId);
                    await load7DayTVOCChart(deviceId);
                    await load7DayOccupancyChart(deviceId);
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

async function loadHourlyHumidityChart(deviceId) {
    const res = await fetch("/pages/api/hourly/humidity");
    const data = await res.json();

    const labels = data.map(d => d.hour);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("humidityChart");
    if (!canvas) return;

    if (window.humidityChartInstance) {
        window.humidityChartInstance.destroy();
    }

    window.humidityChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "Humidity (%) – 24H",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false
        }
    });
}

async function load7DayHumidityChart(deviceId) {
    const res = await fetch("/pages/api/trends/humidity/7d");
    const data = await res.json();

    const labels = data.map(d => d.date);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("humidityChart");
    if (!canvas) return;

    if (window.humidityChartInstance) {
        window.humidityChartInstance.destroy();
    }

    window.humidityChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "Humidity (%) – 7D",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false
        }
    });
}

async function loadHourlyCO2Chart(deviceId) {
    const res = await fetch("/pages/api/hourly/co2");
    const data = await res.json();

    const labels = data.map(d => d.hour);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("co2Chart");
    if (!canvas) return;

    if (window.co2ChartInstance) {
        window.co2ChartInstance.destroy();
    }

    window.co2ChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "CO₂ (ppm) – 24H",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "ppm" }
                }
            }
        }
    });
}

async function load7DayCO2Chart(deviceId) {
    const res = await fetch("/pages/api/trends/co2/7d");
    const data = await res.json();

    const labels = data.map(d => d.date);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("co2Chart");
    if (!canvas) return;

    if (window.co2ChartInstance) {
        window.co2ChartInstance.destroy();
    }

    window.co2ChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "CO₂ (ppm) – 7D",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "ppm" }
                }
            }
        }
    });
}

async function loadHourlyNoiseChart(deviceId) {
    const res = await fetch("/pages/api/hourly/noise");
    const data = await res.json();

    const labels = data.map(d => d.hour);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("noiseChart");
    if (!canvas) return;

    if (window.noiseChartInstance) {
        window.noiseChartInstance.destroy();
    }

    window.noiseChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "Noise (dB) – 24H",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "dB" }
                }
            }
        }
    });
}


async function load7DayNoiseChart(deviceId) {
    const res = await fetch("/pages/api/trends/noise/7d");
    const data = await res.json();

    const labels = data.map(d => d.date);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("noiseChart");
    if (!canvas) return;

    if (window.noiseChartInstance) {
        window.noiseChartInstance.destroy();
    }

    window.noiseChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "Noise (dB) – 7D",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "dB" }
                }
            }
        }
    });
}

async function loadHourlyTVOCChart(deviceId) {
    const res = await fetch("/pages/api/hourly/tvoc");
    const data = await res.json();

    const labels = data.map(d => d.hour);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("tvocChart");
    if (!canvas) return;

    if (window.tvocChartInstance) {
        window.tvocChartInstance.destroy();
    }

    window.tvocChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "TVOC (ppb) – 24H",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "ppb" }
                }
            }
        }
    });
}

async function load7DayTVOCChart(deviceId) {
    const res = await fetch("/pages/api/trends/tvoc/7d");
    const data = await res.json();

    const labels = data.map(d => d.date);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("tvocChart");
    if (!canvas) return;

    if (window.tvocChartInstance) {
        window.tvocChartInstance.destroy();
    }

    window.tvocChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "TVOC (ppb) – 7D",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "ppb" }
                }
            }
        }
    });
}

async function loadHourlyOccupancyChart(deviceId) {
    const res = await fetch("/pages/api/hourly/occupancy");
    const data = await res.json();

    const labels = data.map(d => d.hour);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("occupancyChart");
    if (!canvas) return;

    if (window.occupancyChartInstance) {
        window.occupancyChartInstance.destroy();
    }

    window.occupancyChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "Occupancy – 24H",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "People" },
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    });
}

async function load7DayOccupancyChart(deviceId) {
    const res = await fetch("/pages/api/trends/occupancy/7d");
    const data = await res.json();

    const labels = data.map(d => d.date);
    const values = data.map(d => d.value);

    const canvas = document.getElementById("occupancyChart");
    if (!canvas) return;

    if (window.occupancyChartInstance) {
        window.occupancyChartInstance.destroy();
    }

    window.occupancyChartInstance = new Chart(canvas, {
        type: "line",
        data: {
            labels,
            datasets: [{
                label: "Occupancy – 7D",
                data: values,
                tension: 0.4,
                borderWidth: 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    title: { display: true, text: "People" },
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    });
}

