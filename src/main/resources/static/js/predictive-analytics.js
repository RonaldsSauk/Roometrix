/**
 * Comfort & Safety Index Page JavaScript
 * Handles room selection and period controls for comfort/safety index charts
 */

// Disable "All Rooms" option for this page - must be set before room-selector.js runs
window.hideAllRoomsOption = true;

// Current state
window.currentPeriod = window.currentPeriod || '24h';

/**
 * Initialize comfort & safety index page
 */
async function initPredictiveAnalytics() {
    // Auto-select first room if available
    if (typeof selectFirstRoom === 'function') {
        selectFirstRoom();
    } else {
        // Fallback: use default device
        const deviceId = window.currentDeviceId || window.ChartConfig?.DEFAULT_DEVICE_ID || 1;
        const period = window.currentPeriod || '24h';
        console.log(`Initializing comfort & safety index for device ${deviceId} with period ${period}`);
        await loadPredictiveData(deviceId, period);
    }
}

/**
 * Load predictive data from API
 */
async function loadPredictiveData(deviceId, period) {
    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/predictive?period=${period}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch predictive data');
            return;
        }

        // Update gauge values
        updateGauges(data);

        // Update history charts
        updateHistoryCharts(data, period);

    } catch (error) {
        console.error('Error loading predictive data:', error);
    }
}

/**
 * Update gauge displays
 */
function updateGauges(data) {
    // Comfort gauge
    const comfortGauge = document.querySelector('.gauge-value.comfort');
    if (comfortGauge) {
        comfortGauge.textContent = data.comfortIndex || '--';
    }

    // Comfort label
    const comfortLabel = document.getElementById('comfort-label');
    if (comfortLabel && data.comfortLabel) {
        comfortLabel.textContent = data.comfortLabel;
    }

    // Safety gauge
    const safetyGauge = document.querySelector('.gauge-value.safety');
    if (safetyGauge) {
        safetyGauge.textContent = data.safetyIndex || '--';
    }

    // Safety label
    const safetyLabel = document.getElementById('safety-label');
    if (safetyLabel && data.safetyLabel) {
        safetyLabel.textContent = data.safetyLabel;
    }
}

/**
 * Update history charts with data
 */
function updateHistoryCharts(data, period) {
    const { createLineChart, destroyChart } = window.ChartUtils || {};

    if (!createLineChart) {
        console.error('ChartUtils not available');
        return;
    }

    const labels = data.labels || [];
    const comfortData = data.comfortForecast || [];
    const safetyData = data.safetyForecast || [];

    // Comfort History Chart
    if (document.getElementById('comfortHistoryChart')) {
        destroyChart('comfortHistoryChart');
        createLineChart('comfortHistoryChart', labels, [{
            label: 'Comfort Index',
            data: comfortData,
            borderColor: '#2E7D32',
            backgroundColor: 'rgba(46, 125, 50, 0.1)',
            fill: true,
            tension: 0.4
        }]);
    }

    // Safety History Chart
    if (document.getElementById('safetyHistoryChart')) {
        destroyChart('safetyHistoryChart');
        createLineChart('safetyHistoryChart', labels, [{
            label: 'Safety Index',
            data: safetyData,
            borderColor: '#1565C0',
            backgroundColor: 'rgba(21, 101, 192, 0.1)',
            fill: true,
            tension: 0.4
        }]);
    }
}

/**
 * Handle room selection
 */
async function onRoomSelected(roomId) {
    console.log('Room selected for comfort & safety index:', roomId);
    window.currentRoomId = roomId;

    if (typeof getCurrentRoomDeviceIds === 'function') {
        const deviceIds = getCurrentRoomDeviceIds();
        if (deviceIds && deviceIds.length > 0) {
            window.currentDeviceId = deviceIds[0];
            await loadPredictiveData(window.currentDeviceId, window.currentPeriod);
        }
    }
}

/**
 * Handle period button clicks
 */
function setupPeriodButtons() {
    document.querySelectorAll('.chart-control-btn').forEach(btn => {
        btn.addEventListener('click', async function() {
            const period = this.dataset.period;

            // Update button states within the same chart container
            const container = this.closest('.chart-container');
            container.querySelectorAll('.chart-control-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            // Sync all period buttons on the page
            const allButtons = document.querySelectorAll(`.chart-control-btn[data-period="${period}"]`);
            allButtons.forEach(b => {
                b.closest('.chart-container').querySelectorAll('.chart-control-btn').forEach(btn => btn.classList.remove('active'));
                b.classList.add('active');
            });

            window.currentPeriod = period;

            // Reload data with new period
            const deviceId = window.currentDeviceId || window.ChartConfig?.DEFAULT_DEVICE_ID || 1;
            await loadPredictiveData(deviceId, period);
        });
    });
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    // Wait for chart modules to load
    setTimeout(() => {
        setupPeriodButtons();
        initPredictiveAnalytics();
    }, 100);
});

