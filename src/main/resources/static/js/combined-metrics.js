/**
 * Combined Metrics Page JavaScript
 * Handlers for room selection on the combined-metrics dashboard
 */

function onRoomSelected(roomId) {
    console.log('Room selected for combined metrics:', roomId);
    showRoomLoading(true);

    // Store the selected room
    window.currentRoomId = roomId;
    const period = window.currentPeriod || '24h';

    // Use the exported function from sensor-charts.js
    if (window.SensorCharts && window.SensorCharts.fetchRoomDataForPeriod) {
        window.SensorCharts.fetchRoomDataForPeriod(roomId, period, 'combined-metrics');
    }
    showRoomLoading(false);
}

function onAllRoomsSelected() {
    console.log('All rooms selected for combined metrics');
    showRoomLoading(true);

    window.currentRoomId = null;
    // Re-init with default device
    if (window.SensorCharts && window.SensorCharts.initCombinedMetricsChart) {
        window.SensorCharts.initCombinedMetricsChart();
    }
    showRoomLoading(false);
}

