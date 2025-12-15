/**
 * Time Trends Charts Module
 * Individual metric charts for time-based analysis
 */

/**
 * Initialize time trends charts (individual metric charts)
 */
async function initTimeTrendsCharts(deviceId, period = '7d') {
    const { DEFAULT_DEVICE_ID, getResponsivePoints, chartColors } = window.ChartConfig;
    const { createLineChart } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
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
 * Update time trends charts with new data
 */
function updateTimeTrendsWithData(data) {
    const { chartColors } = window.ChartConfig;
    const { destroyChart, createLineChart } = window.ChartUtils;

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

// Export for use in other modules
window.ChartTimeTrends = {
    initTimeTrendsCharts,
    updateTimeTrendsWithData
};

