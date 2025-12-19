/**
 * Predictive Analytics Charts Module
 * Comfort and safety index from database indices table
 */

/**
 * Initialize predictive analytics charts with real data
 */
async function initPredictiveCharts(deviceId, period = '24h') {
    const { DEFAULT_DEVICE_ID } = window.ChartConfig;
    const { createLineChart, destroyChart } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    period = period || window.currentPeriod || '24h';

    console.log(`Initializing predictive charts for device ${deviceId} with period ${period}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/predictive?period=${period}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch predictive data');
            return;
        }

        // Use labels from API if available
        const chartLabels = data.labels || [];

        // Comfort History Chart
        if (document.getElementById('comfortHistoryChart')) {
            destroyChart('comfortHistoryChart');
            createLineChart('comfortHistoryChart', chartLabels, [{
                label: 'Comfort Index',
                data: data.comfortForecast,
                borderColor: '#2E7D32',
                backgroundColor: 'rgba(46, 125, 50, 0.1)',
                fill: true,
                tension: 0.4
            }]);
        }

        // Safety History Chart
        if (document.getElementById('safetyHistoryChart')) {
            destroyChart('safetyHistoryChart');
            createLineChart('safetyHistoryChart', chartLabels, [{
                label: 'Safety Index',
                data: data.safetyForecast,
                borderColor: '#1565C0',
                backgroundColor: 'rgba(21, 101, 192, 0.1)',
                fill: true,
                tension: 0.4
            }]);
        }

        // Update gauge values
        const comfortGauge = document.querySelector('.gauge-value.comfort');
        if (comfortGauge) {
            comfortGauge.textContent = data.comfortIndex || '--';
        }

        const safetyGauge = document.querySelector('.gauge-value.safety');
        if (safetyGauge) {
            safetyGauge.textContent = data.safetyIndex || '--';
        }

        // Update labels
        const comfortLabel = document.getElementById('comfort-label');
        if (comfortLabel && data.comfortLabel) {
            comfortLabel.textContent = data.comfortLabel;
        }

        const safetyLabel = document.getElementById('safety-label');
        if (safetyLabel && data.safetyLabel) {
            safetyLabel.textContent = data.safetyLabel;
        }

        // Show placeholder message if no real data
        if (data.placeholder) {
            console.warn('Using placeholder data:', data.message);
        }

    } catch (error) {
        console.error('Error initializing predictive charts:', error);
    }
}

// Export for use in other modules
window.ChartPredictive = {
    initPredictiveCharts
};

