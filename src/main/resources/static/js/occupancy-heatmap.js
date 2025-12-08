/**
 * Occupancy Heatmap JavaScript Module
 * Handles room occupancy visualization and data loading
 */

/**
 * Get color based on occupancy percentage
 * @param {number} percentage - Occupancy percentage (0-100)
 * @returns {string} - Hex color code
 */
function getOccupancyColor(percentage) {
    if (percentage <= 30) return '#22c55e'; // green
    if (percentage <= 70) return '#eab308'; // yellow
    if (percentage <= 90) return '#f97316'; // orange
    return '#ef4444'; // red
}

/**
 * Get status badge HTML based on occupancy percentage
 * @param {number} percentage - Occupancy percentage (0-100)
 * @returns {string} - HTML string for status badge
 */
function getStatusBadge(percentage) {
    if (percentage <= 30) return '<span class="status-badge success">Low</span>';
    if (percentage <= 70) return '<span class="status-badge warning">Medium</span>';
    if (percentage <= 90) return '<span class="status-badge" style="background:#f97316;color:white;">High</span>';
    return '<span class="status-badge danger">Critical</span>';
}

/**
 * Get data freshness badge for individual sensor
 * @param {string} status - fresh, stale, or offline
 * @returns {string} - HTML string for data status indicator
 */
function getDataStatusBadge(status) {
    switch (status) {
        case 'fresh':
            return '<span class="data-status-dot fresh" title="Data is current (< 2 min)"></span>';
        case 'stale':
            return '<span class="data-status-dot stale" title="Data is stale (> 2 min)"></span>';
        case 'offline':
        default:
            return '<span class="data-status-dot offline" title="Sensor offline"></span>';
    }
}

/**
 * Get sensor status text with badge for table display
 * @param {string} status - fresh, stale, or offline
 * @returns {string} - HTML string for status cell
 */
function getSensorStatusText(status) {
    switch (status) {
        case 'fresh':
            return '<span class="status-badge success">Live</span>';
        case 'stale':
            return '<span class="status-badge warning">Delayed</span>';
        case 'offline':
        default:
            return '<span class="status-badge danger">Offline</span>';
    }
}

/**
 * Update the live data status indicator in header
 * @param {object} dataStatus - Status object from API
 */
function updateLiveDataStatus(dataStatus) {
    const indicator = document.getElementById('liveDataIndicator');
    if (!indicator) return;

    // Remove all status classes
    indicator.classList.remove('status-green', 'status-yellow', 'status-red');

    // Add appropriate status class
    indicator.classList.add('status-' + dataStatus.overall);

    // Update text based on status
    const statusTexts = {
        green: 'Live Data',
        yellow: 'Data Delayed',
        red: 'Offline'
    };

    indicator.textContent = statusTexts[dataStatus.overall] || 'Live Data';
    indicator.title = `${dataStatus.fresh}/${dataStatus.total} sensors current`;
}

/**
 * Load and render heatmap data from API
 */
async function loadHeatmapData() {
    try {
        const response = await fetch('/api/sensor-data/rooms/occupancy-heatmap');
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to load heatmap data');
            return;
        }

        const rooms = data.rooms;
        const container = document.getElementById('occupancyHeatmap');
        const tableBody = document.getElementById('roomTableBody');

        // Note: Live data status indicator is updated by live-data-status.js globally

        // Calculate summary stats
        let totalOccupancy = 0;
        let activeRooms = 0;
        let totalPercentage = 0;

        rooms.forEach(room => {
            totalOccupancy += room.occupancy || 0;
            if (room.occupancy > 0) activeRooms++;
            totalPercentage += room.percentage || 0;
        });

        const avgUtilization = rooms.length > 0 ? (totalPercentage / rooms.length).toFixed(1) : 0;

        // Update summary cards
        const totalOccupancyEl = document.getElementById('totalOccupancy');
        const activeRoomsEl = document.getElementById('activeRooms');
        const avgUtilizationEl = document.getElementById('avgUtilization');

        if (totalOccupancyEl) totalOccupancyEl.textContent = totalOccupancy;
        if (activeRoomsEl) activeRoomsEl.textContent = activeRooms + '/' + rooms.length;
        if (avgUtilizationEl) avgUtilizationEl.textContent = avgUtilization + '%';

        // Render room boxes
        if (container) {
            if (rooms.length === 0) {
                container.innerHTML = '<div class="loading-placeholder">No room data available</div>';
            } else {
                container.innerHTML = rooms.map(room => `
                    <div class="room-box ${room.dataStatus === 'stale' ? 'stale-data' : ''} ${room.dataStatus === 'offline' ? 'offline-data' : ''}"
                         style="background: ${getOccupancyColor(room.percentage)}"
                         onclick="showRoomDetails(${room.roomId || (room.deviceIds && room.deviceIds[0]) || 0})"
                         title="${room.roomName}: ${room.occupancy}/${room.maxCapacity} (${room.percentage}%)${room.deviceCount > 1 ? ' [' + room.deviceCount + ' sensors]' : ''}">
                        <div class="room-box-header">
                            ${getDataStatusBadge(room.dataStatus)}
                            ${room.deviceCount > 1 ? '<span class="sensor-count" title="' + room.deviceCount + ' sensors in this room">📡' + room.deviceCount + '</span>' : ''}
                        </div>
                        <span class="room-name">${room.roomName}</span>
                        <span class="occupancy-count">${room.occupancy}</span>
                        <span class="occupancy-max">/ ${room.maxCapacity}</span>
                        <div class="room-details">
                            ${room.temperature ? room.temperature.toFixed(1) + '°C' : '--'} • 
                            ${room.co2 ? Math.round(room.co2) + ' ppm' : '--'}
                        </div>
                    </div>
                `).join('');
            }
        }

        // Render table
        if (tableBody) {
            if (rooms.length === 0) {
                tableBody.innerHTML = '<tr><td colspan="8" class="text-center">No data available</td></tr>';
            } else {
                tableBody.innerHTML = rooms.map(room => `
                    <tr class="${room.dataStatus === 'stale' ? 'table-warning' : ''} ${room.dataStatus === 'offline' ? 'table-danger' : ''}">
                        <td>
                            <strong>${room.roomName}</strong>
                            ${room.deviceCount > 1 ? '<br><small class="text-muted">' + room.deviceCount + ' sensors (avg)</small>' : ''}
                        </td>
                        <td>${room.occupancy}</td>
                        <td>${room.maxCapacity}</td>
                        <td>${getStatusBadge(room.percentage)} ${room.percentage}%</td>
                        <td>${room.temperature ? room.temperature.toFixed(1) + '°C' : '--'}</td>
                        <td>${room.co2 ? Math.round(room.co2) + ' ppm' : '--'}</td>
                        <td>${room.timestamp || '--'}</td>
                        <td>${getSensorStatusText(room.dataStatus)}</td>
                    </tr>
                `).join('');
            }
        }

        // Update last refresh time
        const lastRefreshEl = document.getElementById('lastRefresh');
        if (lastRefreshEl) {
            lastRefreshEl.textContent = new Date().toLocaleTimeString();
        }

    } catch (error) {
        console.error('Error loading heatmap data:', error);
        const container = document.getElementById('occupancyHeatmap');
        if (container) {
            container.innerHTML = '<div class="loading-placeholder">Error loading data. Please try again.</div>';
        }
        // Update status to red on error
        updateLiveDataStatus({ overall: 'red', fresh: 0, total: 0 });
    }
}

/**
 * Show room details - can be customized to open modal or navigate
 * @param {number} deviceId - Device/Room ID
 */
function showRoomDetails(deviceId) {
    console.log('Show details for device:', deviceId);
    // Option 1: Navigate to time-trends page for this device
    // window.location.href = '/pages/time-trends?deviceId=' + deviceId;

    // Option 2: Show alert (temporary)
    alert('Room details for Device ID: ' + deviceId + '\n\nThis could open a detailed view or modal.');
}

/**
 * Initialize heatmap on page load
 */
function initOccupancyHeatmap() {
    // Load data immediately
    loadHeatmapData();

    // Listen for global refresh events from live-data-status.js
    window.addEventListener('liveDataRefresh', loadHeatmapData);
}

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', initOccupancyHeatmap);

// Export functions for external use
window.OccupancyHeatmap = {
    loadHeatmapData,
    showRoomDetails,
    getOccupancyColor,
    getStatusBadge,
    getDataStatusBadge
};

