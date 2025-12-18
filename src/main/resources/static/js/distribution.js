/**
 * Distribution Analysis Page JavaScript
 * Handlers for room and period selection on the distribution dashboard
 */

// Current state
window.currentPeriod = window.currentPeriod || '24h';

async function onRoomSelected(roomId) {
    console.log('Room selected for distribution:', roomId);

    // Store the selected room
    window.currentRoomId = roomId;

    // Refresh charts with current period
    await refreshDistributionCharts();
}

async function refreshDistributionCharts() {
    // Get device IDs for current room
    if (typeof getCurrentRoomDeviceIds === 'function') {
        const deviceIds = getCurrentRoomDeviceIds();
        if (deviceIds && deviceIds.length > 0) {
            const deviceId = deviceIds[0];
            const period = window.currentPeriod || '24h';

            // Use modular chart system
            if (window.ChartDistribution) {
                await window.ChartDistribution.initDistributionCharts(deviceId, period);
            } else if (window.SensorCharts?.initDistributionCharts) {
                await window.SensorCharts.initDistributionCharts(deviceId, period);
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

            // Get period from data attribute or button text
            const period = this.dataset.period || this.textContent.trim().toLowerCase();
            window.currentPeriod = period;

            // Reload charts with new period
            if (typeof showRoomLoading === 'function') showRoomLoading(true);
            try {
                await refreshDistributionCharts();
            } finally {
                if (typeof showRoomLoading === 'function') showRoomLoading(false);
            }
        });
    });
});

