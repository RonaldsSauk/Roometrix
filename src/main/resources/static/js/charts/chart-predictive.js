/**
 * Predictive Analytics Charts Module
 * Comfort and safety index forecasts
 */

/**
 * Initialize predictive analytics placeholder charts
 */
async function initPredictiveCharts(deviceId) {
    const { DEFAULT_DEVICE_ID } = window.ChartConfig;
    const { createLineChart } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    console.log(`Initializing predictive charts for device ${deviceId}`);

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

// Export for use in other modules
window.ChartPredictive = {
    initPredictiveCharts
};

