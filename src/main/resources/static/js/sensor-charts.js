/**
 * Sensor Charts Module for Roometrix
 * Uses Chart.js for data visualization
 */

// Default device ID - can be overridden
const DEFAULT_DEVICE_ID = 101;

// Chart instances storage for cleanup
const chartInstances = {};

/**
 * Get responsive data points configuration based on screen width and period
 */
function getResponsivePoints(period) {
    const width = window.innerWidth;

    // Mobile (<768px)
    if (width < 768) {
        return {
            '24h': 12,  // Every 2 hours
            '7d': 14,   // 2 per day
            '30d': 10   // Every 3 days
        }[period] || 12;
    }
    // Tablet / Wide mobile (768-1199px)
    else if (width < 1200) {
        return {
            '24h': 16,  // Every 1.5 hours
            '7d': 21,   // 3 per day
            '30d': 15   // Every 2 days
        }[period] || 16;
    }
    // Desktop (>=1200px)
    else {
        return {
            '24h': 24,  // Every hour
            '7d': 28,   // 4 per day
            '30d': 30   // Every day
        }[period] || 24;
    }
}

// Chart.js default configuration - clean style without dots
const chartDefaults = {
    responsive: true,
    maintainAspectRatio: false,
    spanGaps: true, // Connect lines across null values
    animation: {
        duration: 1500,
        easing: 'easeInOutQuart',
        x: {
            type: 'number',
            easing: 'easeOutQuart',
            duration: 1500,
            from: NaN, // the point is initially not drawn
            delay(ctx) {
                if (ctx.type !== 'data' || ctx.xStarted) return 0;
                ctx.xStarted = true;
                return ctx.index * 50;
            }
        },
        y: {
            type: 'number',
            easing: 'easeOutQuart',
            duration: 1000,
            from: (ctx) => {
                if (ctx.type === 'data') {
                    return ctx.chart.scales.y.getPixelForValue(ctx.chart.scales.y.min);
                }
            },
            delay(ctx) {
                if (ctx.type !== 'data' || ctx.yStarted) return 0;
                ctx.yStarted = true;
                return ctx.index * 50;
            }
        }
    },
    transitions: {
        active: {
            animation: {
                duration: 300
            }
        },
        show: {
            animations: {
                x: { from: 0 },
                y: { from: 0 }
            }
        },
        hide: {
            animations: {
                x: { to: 0 },
                y: { to: 0 }
            }
        }
    },
    plugins: {
        legend: {
            display: true,
            position: 'top',
            labels: {
                usePointStyle: true,
                padding: 15,
                font: {
                    size: 12
                }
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
            displayColors: true,
            filter: function(tooltipItem) {
                // Hide tooltip for null values
                return tooltipItem.raw !== null;
            },
            callbacks: {
                title: function(tooltipItems) {
                    return tooltipItems[0].label;
                }
            }
        }
    },
    scales: {
        x: {
            display: true,
            grid: {
                display: false
            },
            ticks: {
                maxRotation: 45,
                minRotation: 0,
                autoSkip: true,
                maxTicksLimit: 12,
                font: {
                    size: 11
                }
            }
        },
        y: {
            display: true,
            beginAtZero: false,
            grid: {
                color: 'rgba(0, 0, 0, 0.05)'
            },
            ticks: {
                font: {
                    size: 11
                }
            }
        }
    },
    interaction: {
        mode: 'nearest',
        axis: 'x',
        intersect: false
    },
    elements: {
        point: {
            radius: 0,          // No dots by default
            hoverRadius: 6,     // Show dot on hover
            hitRadius: 10       // Larger hit area for tooltip
        },
        line: {
            tension: 0.4,       // Smooth curves
            borderWidth: 2.5,
            fill: true
        }
    }
};

/**
 * Start subtle loop animation for chart - CSS-based glow pulse
 */
function startLoopAnimation(chart) {
    if (!chart || !chart.canvas) return;

    // Add CSS animation class to canvas
    chart.canvas.classList.add('chart-pulse-animation');
}

/**
 * Stop loop animation for a chart
 */
function stopLoopAnimation(chart) {
    if (chart && chart.canvas) {
        chart.canvas.classList.remove('chart-pulse-animation');
    }
    if (chart && chart.loopAnimationId) {
        cancelAnimationFrame(chart.loopAnimationId);
        chart.loopAnimationId = null;
    }
}

// Color palette for charts
const chartColors = {
    temperature: { border: '#1565C0', background: 'rgba(21, 101, 192, 0.1)' },
    humidity: { border: '#2E7D32', background: 'rgba(46, 125, 50, 0.1)' },
    co2: { border: '#F57C00', background: 'rgba(245, 124, 0, 0.1)' },
    noise: { border: '#C62828', background: 'rgba(198, 40, 40, 0.1)' },
    tvoc: { border: '#7B1FA2', background: 'rgba(123, 31, 162, 0.1)' },
    occupancy: { border: '#6A1B9A', background: 'rgba(106, 27, 154, 0.1)' }
};

/**
 * Destroy existing chart instance and stop animations
 */
function destroyChart(chartId) {
    if (chartInstances[chartId]) {
        stopLoopAnimation(chartInstances[chartId]);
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

    const chart = new Chart(ctx, config);
    chartInstances[canvasId] = chart;

    // Start loop animation after initial animation completes
    setTimeout(() => {
        startLoopAnimation(chart);
    }, 2000);

    return chart;
}

/**
 * Initialize time trends charts (individual metric charts)
 */
async function initTimeTrendsCharts(deviceId = DEFAULT_DEVICE_ID, period = '7d') {
    const points = getResponsivePoints(period);
    console.log(`Initializing time trends charts for device ${deviceId} with period ${period} (${points} points)`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/time-series?period=${period}&metric=all&points=${points}`);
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
                fill: true
            }]);
        }

        // Humidity Chart
        if (document.getElementById('humidityChart')) {
            createLineChart('humidityChart', labels, [{
                label: 'Humidity (%)',
                data: datasets.humidity,
                borderColor: chartColors.humidity.border,
                backgroundColor: chartColors.humidity.background,
                fill: true
            }]);
        }

        // CO2 Chart
        if (document.getElementById('co2Chart')) {
            createLineChart('co2Chart', labels, [{
                label: 'CO₂ (ppm)',
                data: datasets.co2,
                borderColor: chartColors.co2.border,
                backgroundColor: chartColors.co2.background,
                fill: true
            }]);
        }

        // Noise Chart
        if (document.getElementById('noiseChart')) {
            createLineChart('noiseChart', labels, [{
                label: 'Noise (dB)',
                data: datasets.noise,
                borderColor: chartColors.noise.border,
                backgroundColor: chartColors.noise.background,
                fill: true
            }]);
        }

        // TVOC Chart
        if (document.getElementById('tvocChart')) {
            createLineChart('tvocChart', labels, [{
                label: 'TVOC (ppb)',
                data: datasets.tvoc,
                borderColor: chartColors.tvoc.border,
                backgroundColor: chartColors.tvoc.background,
                fill: true
            }]);
        }

        // Occupancy Chart
        if (document.getElementById('occupancyChart')) {
            createLineChart('occupancyChart', labels, [{
                label: 'Occupancy',
                data: datasets.occupancy,
                borderColor: chartColors.occupancy.border,
                backgroundColor: chartColors.occupancy.background,
                fill: true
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
    const points = getResponsivePoints(period);
    console.log(`Initializing combined metrics chart for device ${deviceId} with period ${period} (${points} points)`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/time-series?period=${period}&metric=all&points=${points}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch combined metrics data');
            return;
        }

        if (document.getElementById('combinedMetricsChart')) {
            const chartDatasets = [
                {
                    label: 'Temperature (°C)',
                    data: data.datasets.temperature,
                    borderColor: chartColors.temperature.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y'
                },
                {
                    label: 'Humidity (%)',
                    data: data.datasets.humidity,
                    borderColor: chartColors.humidity.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y'
                },
                {
                    label: 'CO₂ (ppm)',
                    data: data.datasets.co2,
                    borderColor: chartColors.co2.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y1'
                },
                {
                    label: 'Noise (dB)',
                    data: data.datasets.noise,
                    borderColor: chartColors.noise.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y'
                },
                {
                    label: 'TVOC (ppb)',
                    data: data.datasets.tvoc,
                    borderColor: chartColors.tvoc.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y1'
                },
                {
                    label: 'Occupancy',
                    data: data.datasets.occupancy,
                    borderColor: chartColors.occupancy.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y1'
                }
            ];

            createLineChart('combinedMetricsChart', data.labels, chartDatasets, {
                plugins: {
                    ...chartDefaults.plugins,
                    legend: {
                        display: false // We use custom legend
                    }
                },
                scales: {
                    x: chartDefaults.scales.x,
                    y: {
                        type: 'linear',
                        display: true,
                        position: 'left',
                        title: {
                            display: true,
                            text: 'Temp / Humidity / Noise'
                        },
                        grid: {
                            color: 'rgba(0, 0, 0, 0.05)'
                        }
                    },
                    y1: {
                        type: 'linear',
                        display: true,
                        position: 'right',
                        title: {
                            display: true,
                            text: 'CO₂ / Occupancy'
                        },
                        grid: {
                            drawOnChartArea: false
                        }
                    }
                }
            });
        }

        // Update statistics cards if present - calculate from raw data
        updateStatisticsCardsFromData(data.datasets);

        // Also load threshold events chart
        await initThresholdEventsChart(deviceId, period);

    } catch (error) {
        console.error('Error initializing combined metrics chart:', error);
    }
}

/**
 * Initialize threshold exceedance events bar chart
 */
async function initThresholdEventsChart(deviceId = DEFAULT_DEVICE_ID, period = '24h') {
    console.log(`Initializing threshold events chart for device ${deviceId} with period ${period}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/threshold-events?period=${period}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch threshold events data');
            return;
        }

        const ctx = document.getElementById('thresholdEventsChart');
        if (!ctx) return;

        destroyChart('thresholdEventsChart');

        const barColors = [
            chartColors.temperature.border,
            chartColors.humidity.border,
            chartColors.co2.border,
            chartColors.noise.border,
            chartColors.occupancy.border
        ];

        chartInstances['thresholdEventsChart'] = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: data.labels,
                datasets: [{
                    label: 'Exceedance Events',
                    data: data.data,
                    backgroundColor: barColors,
                    borderColor: barColors,
                    borderWidth: 1,
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: {
                    duration: 1000,
                    easing: 'easeOutQuart',
                    delay: (context) => context.dataIndex * 100
                },
                plugins: {
                    legend: {
                        display: false
                    },
                    tooltip: {
                        callbacks: {
                            title: (items) => items[0].label,
                            label: (context) => {
                                const metric = context.label.toLowerCase();
                                const threshold = data.thresholds[metric] || '';
                                return [
                                    `Events: ${context.raw}`,
                                    `Threshold: ${threshold}`,
                                    `Total readings: ${data.totalReadings}`
                                ];
                            }
                        }
                    }
                },
                scales: {
                    x: {
                        grid: { display: false }
                    },
                    y: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: 'Number of Exceedances'
                        },
                        grid: {
                            color: 'rgba(0, 0, 0, 0.05)'
                        }
                    }
                }
            }
        });

        // Start animation after delay
        setTimeout(() => {
            startLoopAnimation(chartInstances['thresholdEventsChart']);
        }, 1500);

    } catch (error) {
        console.error('Error initializing threshold events chart:', error);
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
 * Update statistics cards by calculating from raw dataset arrays
 */
function updateStatisticsCardsFromData(datasets) {
    const calcStats = (arr, unit) => {
        const valid = arr.filter(v => v !== null && v !== undefined);
        if (valid.length === 0) return { min: '--', max: '--', avg: '--', unit };
        const min = Math.min(...valid);
        const max = Math.max(...valid);
        const avg = valid.reduce((a, b) => a + b, 0) / valid.length;
        return {
            min: Math.round(min * 10) / 10,
            max: Math.round(max * 10) / 10,
            avg: Math.round(avg * 10) / 10,
            unit
        };
    };

    const stats = {
        temperature: calcStats(datasets.temperature || [], '°C'),
        humidity: calcStats(datasets.humidity || [], '%'),
        co2: calcStats(datasets.co2 || [], ' ppm'),
        noise: calcStats(datasets.noise || [], ' dB'),
        occupancy: calcStats(datasets.occupancy || [], '')
    };

    updateStatisticsCards(stats);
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

            // Store current period globally
            window.currentPeriod = period;

            // Check if a room is selected
            const currentRoomId = window.currentRoomId;

            if (currentRoomId) {
                // If room is selected, fetch room-based data
                console.log(`Fetching ${chartType} data for room ${currentRoomId} with period ${period}`);
                fetchRoomDataForPeriod(currentRoomId, period, chartType);
            } else {
                // Use default device
                console.log(`Fetching ${chartType} data for default device with period ${period}`);
                initFunction(DEFAULT_DEVICE_ID, period);
            }

            // Update subtitle text
            const subtitleMap = {
                '24h': 'Last 24 hours',
                '7d': 'Last 7 days',
                '30d': 'Last 30 days'
            };

            // Update all subtitles on the page
            document.querySelectorAll('.chart-subtitle').forEach(subtitle => {
                if (subtitleMap[period]) {
                    subtitle.textContent = subtitleMap[period];
                }
            });
        });
    });
}

/**
 * Fetch room data for a specific period (used by period buttons)
 */
function fetchRoomDataForPeriod(roomId, period, chartType) {
    const points = getResponsivePoints(period);

    fetch(`/api/sensor-data/room/${roomId}/time-series?period=${period}&metric=all&points=${points}`)
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                if (chartType === 'time-trends') {
                    updateTimeTrendsWithData(data);
                } else if (chartType === 'combined-metrics') {
                    updateCombinedMetricsWithData(data);
                    // Also load threshold events for the room
                    fetchRoomThresholdEvents(roomId, period);
                }
            } else {
                console.error('No data for room:', data.message);
            }
        })
        .catch(error => {
            console.error('Error fetching room data for period:', error);
        });
}

/**
 * Fetch threshold events for a room
 */
function fetchRoomThresholdEvents(roomId, period) {
    fetch(`/api/sensor-data/room/${roomId}/threshold-events?period=${period}`)
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                updateThresholdEventsChart(data);
            } else {
                console.log('No threshold events data for room:', data.message);
            }
        })
        .catch(error => {
            console.error('Error fetching room threshold events:', error);
        });
}

/**
 * Update threshold events chart with new data
 */
function updateThresholdEventsChart(data) {
    const ctx = document.getElementById('thresholdEventsChart');
    if (!ctx) return;

    destroyChart('thresholdEventsChart');

    const barColors = [
        chartColors.temperature.border,
        chartColors.humidity.border,
        chartColors.co2.border,
        chartColors.noise.border,
        chartColors.occupancy.border
    ];

    chartInstances['thresholdEventsChart'] = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: data.labels,
            datasets: [{
                label: 'Exceedance Events',
                data: data.data,
                backgroundColor: barColors,
                borderColor: barColors,
                borderWidth: 1,
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            animation: {
                duration: 1000,
                easing: 'easeOutQuart',
                delay: (context) => context.dataIndex * 100
            },
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    callbacks: {
                        title: (items) => items[0].label,
                        label: (context) => {
                            const metric = context.label.toLowerCase();
                            const threshold = data.thresholds[metric] || '';
                            return [
                                `Events: ${context.raw}`,
                                `Threshold: ${threshold}`,
                                `Total readings: ${data.totalReadings}`
                            ];
                        }
                    }
                }
            },
            scales: {
                x: {
                    grid: { display: false }
                },
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: 'Number of Exceedances'
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                }
            }
        }
    });
}

/**
 * Update time trends charts with new data
 */
function updateTimeTrendsWithData(data) {
    const labels = data.labels;
    const datasets = data.datasets;

    // Temperature Chart
    if (document.getElementById('temperatureChart')) {
        destroyChart('temperatureChart');
        createLineChart('temperatureChart', labels, [{
            label: 'Temperature (°C)',
            data: datasets.temperature,
            borderColor: chartColors.temperature.border,
            backgroundColor: chartColors.temperature.background,
            fill: true
        }]);
    }

    // Humidity Chart
    if (document.getElementById('humidityChart')) {
        destroyChart('humidityChart');
        createLineChart('humidityChart', labels, [{
            label: 'Humidity (%)',
            data: datasets.humidity,
            borderColor: chartColors.humidity.border,
            backgroundColor: chartColors.humidity.background,
            fill: true
        }]);
    }

    // CO2 Chart
    if (document.getElementById('co2Chart')) {
        destroyChart('co2Chart');
        createLineChart('co2Chart', labels, [{
            label: 'CO₂ (ppm)',
            data: datasets.co2,
            borderColor: chartColors.co2.border,
            backgroundColor: chartColors.co2.background,
            fill: true
        }]);
    }

    // Noise Chart
    if (document.getElementById('noiseChart')) {
        destroyChart('noiseChart');
        createLineChart('noiseChart', labels, [{
            label: 'Noise (dB)',
            data: datasets.noise,
            borderColor: chartColors.noise.border,
            backgroundColor: chartColors.noise.background,
            fill: true
        }]);
    }

    // Occupancy Chart
    if (document.getElementById('occupancyChart')) {
        destroyChart('occupancyChart');
        createLineChart('occupancyChart', labels, [{
            label: 'Occupancy',
            data: datasets.occupancy,
            borderColor: chartColors.occupancy.border,
            backgroundColor: chartColors.occupancy.background,
            fill: true
        }]);
    }
}

/**
 * Update combined metrics chart with new data
 */
function updateCombinedMetricsWithData(data) {
    const labels = data.labels;
    const datasets = data.datasets;

    if (document.getElementById('combinedMetricsChart')) {
        destroyChart('combinedMetricsChart');

        const chartDatasets = [
            {
                label: 'Temperature (°C)',
                data: datasets.temperature,
                borderColor: chartColors.temperature.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y'
            },
            {
                label: 'Humidity (%)',
                data: datasets.humidity,
                borderColor: chartColors.humidity.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y'
            },
            {
                label: 'CO₂ (ppm)',
                data: datasets.co2,
                borderColor: chartColors.co2.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y1'
            },
            {
                label: 'Noise (dB)',
                data: datasets.noise,
                borderColor: chartColors.noise.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y'
            },
            {
                label: 'Occupancy',
                data: datasets.occupancy,
                borderColor: chartColors.occupancy.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y1'
            }
        ];

        createLineChart('combinedMetricsChart', labels, chartDatasets, {
            plugins: {
                ...chartDefaults.plugins,
                legend: {
                    display: false
                }
            },
            scales: {
                x: chartDefaults.scales.x,
                y: {
                    type: 'linear',
                    display: true,
                    position: 'left',
                    title: {
                        display: true,
                        text: 'Temp / Humidity / Noise'
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                y1: {
                    type: 'linear',
                    display: true,
                    position: 'right',
                    title: {
                        display: true,
                        text: 'CO₂ / Occupancy'
                    },
                    grid: {
                        drawOnChartArea: false
                    }
                }
            }
        });

        // Update statistics cards if present
        updateStatisticsCardsFromData(datasets);
    }
}

/**
 * Auto-detect page type and initialize appropriate charts
 */
function initPageCharts() {
    const path = window.location.pathname;
    let refreshFunction = null;
    let currentPeriod = '7d'; // Default period

    if (path.includes('time-trends')) {
        initTimeTrendsCharts();
        setupPeriodButtons('time-trends', initTimeTrendsCharts);
        refreshFunction = () => initTimeTrendsCharts(DEFAULT_DEVICE_ID, currentPeriod);
    } else if (path.includes('combined-metrics')) {
        currentPeriod = '24h';
        initCombinedMetricsChart();
        setupPeriodButtons('combined-metrics', initCombinedMetricsChart);
        refreshFunction = () => initCombinedMetricsChart(DEFAULT_DEVICE_ID, currentPeriod);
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

    // Handle window resize with debounce - reload charts with new responsive points
    let resizeTimeout;
    let lastWidth = window.innerWidth;

    window.addEventListener('resize', () => {
        clearTimeout(resizeTimeout);
        resizeTimeout = setTimeout(() => {
            const newWidth = window.innerWidth;
            // Only reload if width changed significantly (crossed breakpoint)
            const crossedBreakpoint =
                (lastWidth < 768 && newWidth >= 768) ||
                (lastWidth >= 768 && newWidth < 768) ||
                (lastWidth < 1200 && newWidth >= 1200) ||
                (lastWidth >= 1200 && newWidth < 1200);

            if (crossedBreakpoint && refreshFunction) {
                console.log('Breakpoint crossed, reloading charts with new responsive points');
                refreshFunction();
            }
            lastWidth = newWidth;
        }, 300);
    });

    // Track current period from button clicks
    document.querySelectorAll('.chart-control-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            currentPeriod = this.textContent.toLowerCase();
        });
    });
}

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', initPageCharts);

// Export functions for external use
window.SensorCharts = {
    initTimeTrendsCharts,
    initCombinedMetricsChart,
    initThresholdEventsChart,
    initDistributionCharts,
    initCorrelationCharts,
    initPredictiveCharts,
    initForecastCharts,
    destroyChart,
    createLineChart,
    updateTimeTrendsWithData,
    updateCombinedMetricsWithData,
    updateThresholdEventsChart,
    fetchRoomDataForPeriod,
    fetchRoomThresholdEvents,
    getResponsivePoints,
    chartColors
};

// Also export createLineChart and destroyChart globally for inline scripts
window.createLineChart = createLineChart;
window.destroyChart = destroyChart;

