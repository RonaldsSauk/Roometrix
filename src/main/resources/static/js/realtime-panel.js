/**
 * Realtime Panel Page JavaScript
 * Handles real-time data updates for the sensor panel
 */

// Function called when a room is selected
function onRoomSelected(roomId) {
    console.log('Room selected:', roomId);
    fetchRoomData(roomId);
}

// Function called when "All Rooms" is selected
function onAllRoomsSelected() {
    console.log('All rooms selected');
    // For all rooms, we could show aggregated data or a different view
    fetchAllRoomsData();
}

// Fetch data for a specific room
function fetchRoomData(roomId) {
    fetch(`/api/sensor-data/room/${roomId}/latest`)
        .then(response => response.json())
        .then(data => {
            showRoomLoading(false);
            if (data.success) {
                updateMetricCards(data);
                updateTimestamp(data.timestamp);
            } else {
                showNoDataMessage();
            }
        })
        .catch(error => {
            console.error('Error fetching room data:', error);
            showRoomLoading(false);
            showNoDataMessage();
        });
}

// Fetch data for all rooms (aggregated)
function fetchAllRoomsData() {
    showRoomLoading(true);
    fetch('/pages/api/latest-sensor-data')
        .then(response => response.json())
        .then(data => {
            showRoomLoading(false);
            if (data.success) {
                updateMetricCards(data);
                updateTimestamp(data.timestamp);
            } else {
                showNoDataMessage();
            }
        })
        .catch(error => {
            console.error('Error fetching all rooms data:', error);
            showRoomLoading(false);
            showNoDataMessage();
        });
}

// Update metric cards with data
function updateMetricCards(data) {
    const tempEl = document.getElementById('temperatureValue');
    const humidityEl = document.getElementById('humidityValue');
    const co2El = document.getElementById('co2Value');
    const noiseEl = document.getElementById('noiseValue');

    if (tempEl) tempEl.textContent = data.temperature || '--';
    if (humidityEl) humidityEl.textContent = data.humidity || '--';
    if (co2El) co2El.textContent = data.co2 || '--';
    if (noiseEl) noiseEl.textContent = data.noise || '--';
}

// Update timestamp display
function updateTimestamp(timestamp) {
    const timestampEl = document.getElementById('lastUpdateTimestamp');
    if (timestampEl) {
        if (timestamp) {
            timestampEl.textContent = timestamp;
        } else {
            timestampEl.textContent = new Date().toLocaleString();
        }
    }
}

// Show no data message
function showNoDataMessage() {
    const tempEl = document.getElementById('temperatureValue');
    const humidityEl = document.getElementById('humidityValue');
    const co2El = document.getElementById('co2Value');
    const noiseEl = document.getElementById('noiseValue');

    if (tempEl) tempEl.textContent = '--';
    if (humidityEl) humidityEl.textContent = '--';
    if (co2El) co2El.textContent = '--';
    if (noiseEl) noiseEl.textContent = '--';
}

// Auto-refresh data every 30 seconds
setInterval(() => {
    const roomId = getCurrentRoomId();
    if (roomId === 'all') {
        fetchAllRoomsData();
    } else if (roomId) {
        fetchRoomData(roomId);
    }
}, 30000);

