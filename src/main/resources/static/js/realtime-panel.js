/**
 * Realtime Panel JavaScript Module
 * Handles realtime data updates with metric changes
 * Works with room-selector.js for room switching functionality
 */

/**
 * Get the current device/room ID to fetch data for
 * Uses global currentRoomId set by room-selector.js
 */
function getActiveDeviceId() {
    // Use global currentRoomId if set by room-selector
    if (typeof window.currentRoomId !== 'undefined' && window.currentRoomId !== null) {
        // If 'all' is selected, we need to handle differently
        if (window.currentRoomId === 'all') {
            // For 'all rooms', get the first available device ID
            if (typeof getCurrentRoomDeviceIds === 'function') {
                const deviceIds = getCurrentRoomDeviceIds();
                if (deviceIds && deviceIds.length > 0) {
                    return deviceIds[0];
                }
            }
            return null; // Will trigger aggregated view
        }
        return window.currentRoomId;
    }
    return null;
}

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
 * Load realtime data from API for the current room/device
 */
async function loadRealtimeData() {
    const deviceId = getActiveDeviceId();

    if (!deviceId) {
        // No device selected or available - try to load aggregated data
        await loadAggregatedData();
        return;
    }

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/realtime`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch realtime data');
            showNoDataMessage();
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
        showNoDataMessage();
    }
}

/**
 * Load aggregated data for all rooms (when "All Rooms" is selected)
 */
async function loadAggregatedData() {
    try {
        const response = await fetch('/pages/api/latest-sensor-data');
        const data = await response.json();

        if (!data.success) {
            showNoDataMessage();
            return;
        }

        // Update timestamp
        const timestampEl = document.getElementById('lastUpdateTimestamp');
        if (timestampEl && data.timestamp) {
            timestampEl.textContent = data.timestamp;
        }

        // Update metric values (aggregated data format is different)
        const tempEl = document.getElementById('temperatureValue');
        const humidityEl = document.getElementById('humidityValue');
        const co2El = document.getElementById('co2Value');
        const noiseEl = document.getElementById('noiseValue');
        const tvocEl = document.getElementById('tvocValue');

        if (tempEl) tempEl.textContent = data.temperature || '--';
        if (humidityEl) humidityEl.textContent = data.humidity || '--';
        if (co2El) co2El.textContent = data.co2 || '--';
        if (noiseEl) noiseEl.textContent = data.noise || '--';
        if (tvocEl) tvocEl.textContent = data.tvoc || '--';

        // Clear change indicators for aggregated view
        ['temperature', 'humidity', 'co2', 'noise', 'tvoc'].forEach(metric => {
            const changeEl = document.getElementById(`${metric}Change`);
            if (changeEl) {
                changeEl.textContent = '-- --';
                changeEl.classList.remove('positive', 'negative');
            }
        });

    } catch (error) {
        console.error('Error loading aggregated data:', error);
        showNoDataMessage();
    }
}

/**
 * Function called when a room is selected from the room switcher
 * This is called by room-selector.js
 */
async function onRoomSelected(roomId) {
    console.log('Room selected:', roomId);
    await loadRealtimeData();
}

/**
 * Function called when "All Rooms" is selected
 * This is called by room-selector.js
 */
async function onAllRoomsSelected() {
    console.log('All rooms selected');
    await loadAggregatedData();
}

/**
 * Show no data message when data is unavailable
 */
function showNoDataMessage() {
    const metrics = ['temperature', 'humidity', 'co2', 'noise', 'tvoc'];
    metrics.forEach(metric => {
        const valueEl = document.getElementById(`${metric}Value`);
        if (valueEl) valueEl.textContent = '--';

        const changeEl = document.getElementById(`${metric}Change`);
        if (changeEl) {
            changeEl.textContent = '-- --';
            changeEl.classList.remove('positive', 'negative');
        }
    });

    const timestampEl = document.getElementById('lastUpdateTimestamp');
    if (timestampEl) {
        timestampEl.textContent = 'No data available';
    }
}

/**
 * Initialize realtime panel
 */
function initRealtimePanel() {
    // Wait a bit for room-selector to initialize first
    setTimeout(() => {
        loadRealtimeData();
    }, 500);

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
    loadAggregatedData,
    updateMetricCard,
    onRoomSelected,
    onAllRoomsSelected,
    getActiveDeviceId
};

