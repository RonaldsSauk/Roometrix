/**
 * Combined Metrics Page JavaScript
 * Handlers for room selection on the combined-metrics dashboard
 */

async function onRoomSelected(roomId) {
    console.log('Room selected for combined metrics:', roomId);

    // Store the selected room
    window.currentRoomId = roomId;
    const period = window.currentPeriod || '24h';

    // Get device IDs for this room
    if (typeof getCurrentRoomDeviceIds === 'function') {
        const deviceIds = getCurrentRoomDeviceIds();
        if (deviceIds && deviceIds.length > 0) {
            // Use first device ID for the room
            const deviceId = deviceIds[0];

            // Use the exported function from sensor-charts.js
            if (window.SensorCharts && window.SensorCharts.initCombinedMetricsChart) {
                await window.SensorCharts.initCombinedMetricsChart(deviceId, period);
            } else if (typeof initCombinedMetricsChart === 'function') {
                await initCombinedMetricsChart(deviceId, period);
            }
        }
    }
}

async function onAllRoomsSelected() {
    console.log('All rooms selected for combined metrics');

    window.currentRoomId = null;
    const period = window.currentPeriod || '24h';

    // Re-init with default device (101)
    if (window.SensorCharts && window.SensorCharts.initCombinedMetricsChart) {
        await window.SensorCharts.initCombinedMetricsChart(101, period);
    } else if (typeof initCombinedMetricsChart === 'function') {
        await initCombinedMetricsChart(101, period);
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

            // Reload chart with new period
            showRoomLoading(true);
            try {
                const deviceId = window.currentRoomId || 101;
                if (window.SensorCharts && window.SensorCharts.initCombinedMetricsChart) {
                    await window.SensorCharts.initCombinedMetricsChart(deviceId, period);
                } else if (typeof initCombinedMetricsChart === 'function') {
                    await initCombinedMetricsChart(deviceId, period);
                }
            } finally {
                showRoomLoading(false);
            }
        });
    });
});

