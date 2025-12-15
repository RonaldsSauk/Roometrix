/**
 * Chart Room Data Module
 * Functions for fetching room-specific data
 */

/**
 * Fetch room data for a specific period (used by period buttons)
 */
function fetchRoomDataForPeriod(roomId, period, chartType) {
    const { getResponsivePoints } = window.ChartConfig;
    const points = getResponsivePoints(period);

    fetch(`/api/sensor-data/room/${roomId}/time-series?period=${period}&metric=all&points=${points}`)
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                if (chartType === 'time-trends') {
                    window.ChartTimeTrends.updateTimeTrendsWithData(data);
                } else if (chartType === 'combined-metrics') {
                    window.ChartCombinedMetrics.updateCombinedMetricsWithData(data);
                    // Also load threshold events for the room
                    fetchRoomThresholdEvents(roomId, period);
                }
            } else {
                console.error('No data for room:', data.message);
            }
        })
        .catch(error => {
            console.error('Error fetching room data for period:', error);
        });
}

/**
 * Fetch threshold events for a room
 */
function fetchRoomThresholdEvents(roomId, period) {
    fetch(`/api/sensor-data/room/${roomId}/threshold-events?period=${period}`)
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                window.ChartThresholdEvents.updateThresholdEventsChart(data);
            } else {
                console.log('No threshold events data for room:', data.message);
            }
        })
        .catch(error => {
            console.error('Error fetching room threshold events:', error);
        });
}

// Export for use in other modules
window.ChartRoomData = {
    fetchRoomDataForPeriod,
    fetchRoomThresholdEvents
};

