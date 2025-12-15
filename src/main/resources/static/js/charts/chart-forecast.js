/**
 * Forecast Charts Module
 * 24-hour forecast visualizations
 */

/**
 * Initialize 24-hour forecast placeholder charts
 */
async function initForecastCharts(deviceId) {
    const { DEFAULT_DEVICE_ID, chartDefaults } = window.ChartConfig;
    const { createLineChart } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    console.log(`Initializing forecast charts for device ${deviceId}`);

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

// Export for use in other modules
window.ChartForecast = {
    initForecastCharts
};

