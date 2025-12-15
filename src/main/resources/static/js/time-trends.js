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
                if (window.ChartTimeTrends) {
                    await window.ChartTimeTrends.initTimeTrendsCharts(deviceId, period);
                } else if (window.SensorCharts?.initTimeTrendsCharts) {
                    await window.SensorCharts.initTimeTrendsCharts(deviceId, period);
                }
            } finally {
                if (typeof showRoomLoading === 'function') showRoomLoading(false);
            }
        });
    });
});
