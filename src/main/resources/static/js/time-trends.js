/**
 * Time Trends Page JavaScript
 * Handlers for room selection on the time-trends dashboard
 */

function onRoomSelected(roomId) {
    console.log('Room selected for time trends:', roomId);
    showRoomLoading(true);

    // Store the selected room
    window.currentRoomId = roomId;
    const period = window.currentPeriod || '7d';

    // Use the exported function from sensor-charts.js
    if (window.SensorCharts && window.SensorCharts.fetchRoomDataForPeriod) {
        window.SensorCharts.fetchRoomDataForPeriod(roomId, period, 'time-trends');
    }
    showRoomLoading(false);
}

function onAllRoomsSelected() {
    console.log('All rooms selected for time trends');
    showRoomLoading(true);

    window.currentRoomId = null;
    // Re-init with default device
    if (window.SensorCharts && window.SensorCharts.initTimeTrendsCharts) {
        window.SensorCharts.initTimeTrendsCharts();
    }
    showRoomLoading(false);
}

