/**
 * Sensor Charts Module for Roometrix
 * Uses Chart.js for data visualization
 */

// Default device ID - can be overridden
const DEFAULT_DEVICE_ID = 101;

// Chart instances storage for cleanup
const chartInstances = {};

// Chart.js default configuration
const chartDefaults = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
        legend: {
            display: true,
            position: 'top',
            labels: {
                usePointStyle: true,
                padding: 15
            }
        },
        tooltip: {
            mode: 'index',
            intersect: false,
            backgroundColor: 'rgba(0, 0, 0, 0.8)',
            titleColor: '#fff',
            bodyColor: '#fff',
            borderColor: 'rgba(255, 255, 255, 0.1)',
            borderWidth: 1,
            padding: 12,
            displayColors: true
        }
    },
    scales: {
        x: {
            display: true,
            grid: {
                display: false
            },
            ticks: {
                maxTicksLimit: 10
            }
        },
        y: {
            display: true,
            beginAtZero: false,
            grid: {
                color: 'rgba(0, 0, 0, 0.05)'
            }
        }
    },
    interaction: {
        mode: 'nearest',
        axis: 'x',
        intersect: false
    }
};

// Color palette for charts
const chartColors = {
    temperature: { border: '#1565C0', background: 'rgba(21, 101, 192, 0.1)' },
    humidity: { border: '#2E7D32', background: 'rgba(46, 125, 50, 0.1)' },
    co2: { border: '#F57C00', background: 'rgba(245, 124, 0, 0.1)' },
    noise: { border: '#C62828', background: 'rgba(198, 40, 40, 0.1)' },
    occupancy: { border: '#7B1FA2', background: 'rgba(123, 31, 162, 0.1)' }
};

/**
 * Destroy existing chart instance
 */
function destroyChart(chartId) {
    if (chartInstances[chartId]) {
        chartInstances[chartId].destroy();
        delete chartInstances[chartId];
    }
}

/**
 * Create a line chart
 */
function createLineChart(canvasId, labels, datasets, options = {}) {
    destroyChart(canvasId);

    const ctx = document.getElementById(canvasId);
    if (!ctx) {
        console.error(`Canvas element not found: ${canvasId}`);
        return null;
    }

    const config = {
        type: 'line',
        data: {
            labels: labels,
            datasets: datasets
        },
        options: {
            ...chartDefaults,
            ...options
        }
    };

    chartInstances[canvasId] = new Chart(ctx, config);
    return chartInstances[canvasId];
}

/**
 * Initialize time trends charts (individual metric charts)
 */
async function initTimeTrendsCharts(deviceId = DEFAULT_DEVICE_ID, period = '7d') {
    console.log(`Initializing time trends charts for device ${deviceId} with period ${period}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/time-series?period=${period}&metric=all`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch time series data');
            return;
        }

        const labels = data.labels;
        const datasets = data.datasets;

        // Temperature Chart
        if (document.getElementById('temperatureChart')) {
            createLineChart('temperatureChart', labels, [{
                label: 'Temperature (°C)',
                data: datasets.temperature,
                borderColor: chartColors.temperature.border,
                backgroundColor: chartColors.temperature.background,
                fill: true,
                tension: 0.4
            }]);
        }

        // Humidity Chart
        if (document.getElementById('humidityChart')) {
            createLineChart('humidityChart', labels, [{
                label: 'Humidity (%)',
                data: datasets.humidity,
                borderColor: chartColors.humidity.border,
                backgroundColor: chartColors.humidity.background,
                fill: true,
                tension: 0.4
            }]);
        }

        // CO2 Chart
        if (document.getElementById('co2Chart')) {
            createLineChart('co2Chart', labels, [{
                label: 'CO₂ (ppm)',
                data: datasets.co2,
                borderColor: chartColors.co2.border,
                backgroundColor: chartColors.co2.background,
                fill: true,
                tension: 0.4
            }]);
        }

        // Noise Chart
        if (document.getElementById('noiseChart')) {
            createLineChart('noiseChart', labels, [{
                label: 'Noise (dB)',
                data: datasets.noise,
                borderColor: chartColors.noise.border,
                backgroundColor: chartColors.noise.background,
                fill: true,
                tension: 0.4
            }]);
        }

        // Occupancy Chart
        if (document.getElementById('occupancyChart')) {
            createLineChart('occupancyChart', labels, [{
                label: 'Occupancy',
                data: datasets.occupancy,
                borderColor: chartColors.occupancy.border,
                backgroundColor: chartColors.occupancy.background,
                fill: true,
                tension: 0.4
            }]);
        }

    } catch (error) {
        console.error('Error initializing time trends charts:', error);
    }
}

/**
 * Initialize combined metrics chart (multi-line chart)
 */
async function initCombinedMetricsChart(deviceId = DEFAULT_DEVICE_ID, period = '24h') {
    console.log(`Initializing combined metrics chart for device ${deviceId} with period ${period}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/combined-metrics?period=${period}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch combined metrics data');
            return;
        }

        if (document.getElementById('combinedMetricsChart')) {
            const datasets = data.datasets.map(ds => ({
                label: ds.label,
                data: ds.data,
                borderColor: ds.borderColor,
                backgroundColor: ds.backgroundColor,
                fill: false,
                tension: 0.4,
                borderWidth: 2
            }));

            createLineChart('combinedMetricsChart', data.labels, datasets, {
                plugins: {
                    ...chartDefaults.plugins,
                    legend: {
                        display: false // We use custom legend
                    }
                }
            });
        }

        // Update statistics cards if present
        if (data.statistics) {
            updateStatisticsCards(data.statistics);
        }

    } catch (error) {
        console.error('Error initializing combined metrics chart:', error);
    }
}

/**
 * Update statistics cards with data from API
 */
function updateStatisticsCards(stats) {
    const updateCard = (metric, data) => {
        const rangeEl = document.querySelector(`[data-stat="${metric}-range"]`);
        const avgEl = document.querySelector(`[data-stat="${metric}-avg"]`);

        if (rangeEl && data) {
            rangeEl.textContent = `${data.min}${data.unit} - ${data.max}${data.unit}`;
        }
        if (avgEl && data) {
            avgEl.textContent = `${data.avg}${data.unit}`;
        }
    };

    updateCard('temperature', stats.temperature);
    updateCard('humidity', stats.humidity);
    updateCard('co2', stats.co2);
    updateCard('noise', stats.noise);
    updateCard('occupancy', stats.occupancy);
}

/**
 * Initialize distribution placeholder charts
 */
async function initDistributionCharts(deviceId = DEFAULT_DEVICE_ID) {
    console.log(`Initializing distribution charts (placeholder) for device ${deviceId}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/distribution`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch distribution data');
            return;
        }

        // Temperature Distribution (Bar Chart)
        if (document.getElementById('temperatureDistChart')) {
            destroyChart('temperatureDistChart');
            const ctx = document.getElementById('temperatureDistChart');
            chartInstances['temperatureDistChart'] = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.temperatureDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.temperatureDistribution.data,
                        backgroundColor: chartColors.temperature.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    }
                }
            });
        }

        // Humidity Distribution
        if (document.getElementById('humidityDistChart')) {
            destroyChart('humidityDistChart');
            const ctx = document.getElementById('humidityDistChart');
            chartInstances['humidityDistChart'] = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.humidityDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.humidityDistribution.data,
                        backgroundColor: chartColors.humidity.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    }
                }
            });
        }

        // CO2 Distribution
        if (document.getElementById('co2DistChart')) {
            destroyChart('co2DistChart');
            const ctx = document.getElementById('co2DistChart');
            chartInstances['co2DistChart'] = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.co2Distribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.co2Distribution.data,
                        backgroundColor: chartColors.co2.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    }
                }
            });
        }

        // Noise Distribution
        if (document.getElementById('noiseDistChart')) {
            destroyChart('noiseDistChart');
            const ctx = document.getElementById('noiseDistChart');
            chartInstances['noiseDistChart'] = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.noiseDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.noiseDistribution.data,
                        backgroundColor: chartColors.noise.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    }
                }
            });
        }

    } catch (error) {
        console.error('Error initializing distribution charts:', error);
    }
}

/**
 * Initialize correlation placeholder charts
 */
async function initCorrelationCharts(deviceId = DEFAULT_DEVICE_ID) {
    console.log(`Initializing correlation charts (placeholder) for device ${deviceId}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/correlation`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch correlation data');
            return;
        }

        // Temperature vs Occupancy Scatter
        if (document.getElementById('tempOccupancyChart')) {
            destroyChart('tempOccupancyChart');
            const ctx = document.getElementById('tempOccupancyChart');
            chartInstances['tempOccupancyChart'] = new Chart(ctx, {
                type: 'scatter',
                data: {
                    datasets: [{
                        label: 'Temperature vs Occupancy',
                        data: data.scatterData.temperatureVsOccupancy,
                        backgroundColor: chartColors.temperature.border,
                        pointRadius: 6
                    }]
                },
                options: {
                    ...chartDefaults,
                    scales: {
                        x: {
                            title: { display: true, text: 'Temperature (°C)' }
                        },
                        y: {
                            title: { display: true, text: 'Occupancy' }
                        }
                    }
                }
            });
        }

        // CO2 vs Occupancy Scatter
        if (document.getElementById('co2OccupancyChart')) {
            destroyChart('co2OccupancyChart');
            const ctx = document.getElementById('co2OccupancyChart');
            chartInstances['co2OccupancyChart'] = new Chart(ctx, {
                type: 'scatter',
                data: {
                    datasets: [{
                        label: 'CO₂ vs Occupancy',
                        data: data.scatterData.co2VsOccupancy,
                        backgroundColor: chartColors.co2.border,
                        pointRadius: 6
                    }]
                },
                options: {
                    ...chartDefaults,
                    scales: {
                        x: {
                            title: { display: true, text: 'CO₂ (ppm)' }
                        },
                        y: {
                            title: { display: true, text: 'Occupancy' }
                        }
                    }
                }
            });
        }

        // Correlation Matrix (using custom rendering or simplified version)
        if (document.getElementById('correlationMatrixChart')) {
            renderCorrelationMatrix('correlationMatrixChart', data.correlationMatrix);
        }

    } catch (error) {
        console.error('Error initializing correlation charts:', error);
    }
}

/**
 * Render correlation matrix as a heatmap-like display
 */
function renderCorrelationMatrix(canvasId, matrix) {
    destroyChart(canvasId);
    const ctx = document.getElementById(canvasId);
    if (!ctx) return;

    const metrics = Object.keys(matrix);
    const data = [];
    const backgroundColors = [];

    metrics.forEach((metric1, i) => {
        metrics.forEach((metric2, j) => {
            const value = matrix[metric1][metric2];
            data.push({
                x: j,
                y: i,
                v: value
            });

            // Color based on correlation strength
            const absValue = Math.abs(value);
            if (absValue > 0.7) {
                backgroundColors.push(value > 0 ? '#1565C0' : '#C62828');
            } else if (absValue > 0.3) {
                backgroundColors.push(value > 0 ? '#64B5F6' : '#EF9A9A');
            } else {
                backgroundColors.push('#E3F2FD');
            }
        });
    });

    // Simple bubble chart representation of correlation matrix
    chartInstances[canvasId] = new Chart(ctx, {
        type: 'bubble',
        data: {
            datasets: [{
                label: 'Correlation',
                data: data.map((d, i) => ({
                    x: d.x,
                    y: d.y,
                    r: Math.abs(d.v) * 20 + 5
                })),
                backgroundColor: backgroundColors
            }]
        },
        options: {
            ...chartDefaults,
            scales: {
                x: {
                    min: -0.5,
                    max: metrics.length - 0.5,
                    ticks: {
                        callback: (value) => metrics[Math.round(value)] || ''
                    }
                },
                y: {
                    min: -0.5,
                    max: metrics.length - 0.5,
                    ticks: {
                        callback: (value) => metrics[Math.round(value)] || ''
                    }
                }
            },
            plugins: {
                ...chartDefaults.plugins,
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: (context) => {
                            const dataIndex = context.dataIndex;
                            const i = Math.floor(dataIndex / metrics.length);
                            const j = dataIndex % metrics.length;
                            return `${metrics[i]} vs ${metrics[j]}: ${matrix[metrics[i]][metrics[j]].toFixed(2)}`;
                        }
                    }
                }
            }
        }
    });
}

/**
 * Initialize predictive analytics placeholder charts
 */
async function initPredictiveCharts(deviceId = DEFAULT_DEVICE_ID) {
    console.log(`Initializing predictive charts (placeholder) for device ${deviceId}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/predictive`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch predictive data');
            return;
        }

        // Comfort Index Forecast
        if (document.getElementById('comfortForecastChart')) {
            const labels = data.comfortForecast.map((_, i) => `+${i + 1}h`);
            createLineChart('comfortForecastChart', labels, [{
                label: 'Comfort Index',
                data: data.comfortForecast,
                borderColor: '#2E7D32',
                backgroundColor: 'rgba(46, 125, 50, 0.1)',
                fill: true,
                tension: 0.4
            }]);
        }

        // Safety Index Forecast
        if (document.getElementById('safetyForecastChart')) {
            const labels = data.safetyForecast.map((_, i) => `+${i + 1}h`);
            createLineChart('safetyForecastChart', labels, [{
                label: 'Safety Index',
                data: data.safetyForecast,
                borderColor: '#1565C0',
                backgroundColor: 'rgba(21, 101, 192, 0.1)',
                fill: true,
                tension: 0.4
            }]);
        }

        // Update gauge values
        if (data.comfortIndex) {
            const comfortGauge = document.querySelector('.gauge-value.comfort');
            if (comfortGauge) comfortGauge.textContent = data.comfortIndex;
        }
        if (data.safetyIndex) {
            const safetyGauge = document.querySelector('.gauge-value.safety');
            if (safetyGauge) safetyGauge.textContent = data.safetyIndex;
        }

    } catch (error) {
        console.error('Error initializing predictive charts:', error);
    }
}

/**
 * Initialize 24-hour forecast placeholder charts
 */
async function initForecastCharts(deviceId = DEFAULT_DEVICE_ID) {
    console.log(`Initializing forecast charts (placeholder) for device ${deviceId}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/forecast`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch forecast data');
            return;
        }

        // Combined Forecast Chart
        if (document.getElementById('combinedForecastChart')) {
            const datasets = data.datasets.map(ds => ({
                label: ds.label,
                data: ds.data,
                borderColor: ds.borderColor,
                backgroundColor: ds.backgroundColor,
                fill: true,
                tension: 0.4
            }));

            createLineChart('combinedForecastChart', data.labels, datasets, {
                plugins: {
                    ...chartDefaults.plugins,
                    legend: { display: false }
                }
            });
        }

    } catch (error) {
        console.error('Error initializing forecast charts:', error);
    }
}

/**
 * Handle time period button clicks
 */
function setupPeriodButtons(chartType, initFunction) {
    const buttons = document.querySelectorAll('.chart-control-btn');

    buttons.forEach(button => {
        button.addEventListener('click', function() {
            // Update active state
            buttons.forEach(btn => btn.classList.remove('active'));
            this.classList.add('active');

            // Get period from button text
            const period = this.textContent.toLowerCase();

            // Reinitialize charts with new period
            initFunction(DEFAULT_DEVICE_ID, period);

            // Update subtitle text
            const subtitleMap = {
                '24h': 'Last 24 hours',
                '7d': 'Last 7 days',
                '30d': 'Last 30 days'
            };
            const subtitle = document.querySelector('.chart-subtitle');
            if (subtitle && subtitleMap[period]) {
                subtitle.textContent = subtitleMap[period];
            }
        });
    });
}

/**
 * Auto-detect page type and initialize appropriate charts
 */
function initPageCharts() {
    const path = window.location.pathname;
    let refreshFunction = null;

    if (path.includes('time-trends')) {
        initTimeTrendsCharts();
        setupPeriodButtons('time-trends', initTimeTrendsCharts);
        refreshFunction = () => initTimeTrendsCharts();
    } else if (path.includes('combined-metrics')) {
        initCombinedMetricsChart();
        setupPeriodButtons('combined-metrics', initCombinedMetricsChart);
        refreshFunction = () => initCombinedMetricsChart();
    } else if (path.includes('distribution')) {
        initDistributionCharts();
        refreshFunction = () => initDistributionCharts();
    } else if (path.includes('correlation')) {
        initCorrelationCharts();
        refreshFunction = () => initCorrelationCharts();
    } else if (path.includes('predictive')) {
        initPredictiveCharts();
        refreshFunction = () => initPredictiveCharts();
    } else if (path.includes('forecast')) {
        initForecastCharts();
        refreshFunction = () => initForecastCharts();
    }

    // Listen for global refresh events from live-data-status.js
    if (refreshFunction) {
        window.addEventListener('liveDataRefresh', refreshFunction);
    }
}

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', initPageCharts);

// Export functions for external use
window.SensorCharts = {
    initTimeTrendsCharts,
    initCombinedMetricsChart,
    initDistributionCharts,
    initCorrelationCharts,
    initPredictiveCharts,
    initForecastCharts,
    destroyChart
};

