/**
 * Distribution Analysis Page JavaScript
 * Handlers for room selection on the distribution dashboard
 */

async function onRoomSelected(roomId) {
    console.log('Room selected for distribution:', roomId);

    // Store the selected room
    window.currentRoomId = roomId;

    // Get device IDs for this room
    if (typeof getCurrentRoomDeviceIds === 'function') {
        const deviceIds = getCurrentRoomDeviceIds();
        if (deviceIds && deviceIds.length > 0) {
            const deviceId = deviceIds[0];

            // Use modular chart system
            if (window.ChartDistribution) {
                await window.ChartDistribution.initDistributionCharts(deviceId);
            } else if (window.SensorCharts?.initDistributionCharts) {
                await window.SensorCharts.initDistributionCharts(deviceId);
            }
        }
    }
}