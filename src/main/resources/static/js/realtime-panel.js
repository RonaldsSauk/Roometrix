/**
 * Realtime Panel JavaScript Module
 * Handles realtime data updates with metric changes
 */

const REALTIME_DEVICE_ID = 101;

/**
 * Update metric card with value and change indicator
 */
function updateMetricCard(metricName, data) {
    const valueEl = document.getElementById(`${metricName}Value`);
    const changeEl = document.getElementById(`${metricName}Change`);

    if (valueEl && data.value !== null && data.value !== undefined) {
        valueEl.textContent = typeof data.value === 'number' ?
            (Number.isInteger(data.value) ? data.value : data.value.toFixed(1)) :
            data.value;
    }

    if (changeEl && data.change !== undefined && data.change !== null) {
        const changeValue = Math.abs(data.change);
        const arrow = data.direction === 'up' ? '↑' : '↓';
        const unit = data.unit || '';

        // Format the change value
        let formattedChange;
        if (Number.isInteger(changeValue)) {
            formattedChange = changeValue;
        } else {
            formattedChange = changeValue.toFixed(1);
        }

        changeEl.textContent = `${arrow} ${formattedChange}${unit}`;
        changeEl.classList.remove('positive', 'negative');

        // For temperature and CO2, up is generally bad; for humidity in range is good
        if (data.direction === 'up') {
            changeEl.classList.add('positive');
        } else {
            changeEl.classList.add('negative');
        }
    } else if (changeEl) {
        // No change data available
        changeEl.textContent = '-- --';
        changeEl.classList.remove('positive', 'negative');
    }
}

/**
 * Load realtime data from API
 */
async function loadRealtimeData() {
    try {
        const response = await fetch(`/api/sensor-data/${REALTIME_DEVICE_ID}/realtime`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch realtime data');
            return;
        }

        // Update timestamp
        const timestampEl = document.getElementById('lastUpdateTimestamp');
        if (timestampEl && data.timestamp) {
            timestampEl.textContent = data.timestamp;
        }

        // Update each metric card
        if (data.temperature) updateMetricCard('temperature', data.temperature);
        if (data.humidity) updateMetricCard('humidity', data.humidity);
        if (data.co2) updateMetricCard('co2', data.co2);
        if (data.noise) updateMetricCard('noise', data.noise);
        if (data.tvoc) updateMetricCard('tvoc', data.tvoc);
        if (data.occupancy) updateMetricCard('occupancy', data.occupancy);

    } catch (error) {
        console.error('Error loading realtime data:', error);
    }
}

/**
 * Initialize realtime panel
 */
function initRealtimePanel() {
    // Load data immediately
    loadRealtimeData();

    // Refresh data every 30 seconds
    setInterval(loadRealtimeData, 30000);

    // Listen for global refresh events
    window.addEventListener('liveDataRefresh', loadRealtimeData);
}

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', initRealtimePanel);

// Export for external use
window.RealtimePanel = {
    loadRealtimeData,
    updateMetricCard
};

