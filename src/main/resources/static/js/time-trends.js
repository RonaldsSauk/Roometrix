/**
 * Time Trends Page JavaScript
 * Handlers for room selection on the time-trends dashboard
 */

// Current state
window.currentPeriod = window.currentPeriod || '7d';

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

async function onAllRoomsSelected() {
    console.log('All rooms selected for time trends');

    window.currentRoomId = null;
    const period = window.currentPeriod || '7d';

    // Re-init with default device
    if (window.ChartTimeTrends) {
        await window.ChartTimeTrends.initTimeTrendsCharts(101, period);
    } else if (window.SensorCharts?.initTimeTrendsCharts) {
        await window.SensorCharts.initTimeTrendsCharts(101, period);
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
                await refreshTimeTrendsCharts();
            } finally {
                if (typeof showRoomLoading === 'function') showRoomLoading(false);
            }
        });
    });
});

async function refreshTimeTrendsCharts() {
    // Get device ID from current room or use default
    let deviceId = 101; // default

    if (typeof getCurrentRoomDeviceIds === 'function') {
        const deviceIds = getCurrentRoomDeviceIds();
        if (deviceIds && deviceIds.length > 0) {
            deviceId = deviceIds[0];
        }
    }

    const period = window.currentPeriod || '7d';

    // Use modular chart system
    if (window.ChartTimeTrends) {
        await window.ChartTimeTrends.initTimeTrendsCharts(deviceId, period);
    } else if (window.SensorCharts?.initTimeTrendsCharts) {
        await window.SensorCharts.initTimeTrendsCharts(deviceId, period);
    }
}


