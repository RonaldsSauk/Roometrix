/**
 * Realtime Panel JavaScript Module
 * Handles realtime data updates with metric changes
 * Works with room-selector.js for room switching functionality
 */

// Store current indoor values for comparison with external
let currentIndoorTemp = null;
let currentIndoorHumidity = null;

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

        // Update each metric card and store indoor values
        if (data.temperature) {
            updateMetricCard('temperature', data.temperature);
            currentIndoorTemp = data.temperature.value;
        }
        if (data.humidity) {
            updateMetricCard('humidity', data.humidity);
            currentIndoorHumidity = data.humidity.value;
        }
        if (data.co2) updateMetricCard('co2', data.co2);
        if (data.noise) updateMetricCard('noise', data.noise);
        if (data.tvoc) updateMetricCard('tvoc', data.tvoc);
        if (data.occupancy) updateMetricCard('occupancy', data.occupancy);

        // Load external data for comparison
        await loadExternalData();

        // Load alerts and health score
        await loadAlerts();
        await loadHealthScore();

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

        // Load external data, alerts and health score for aggregated view
        await loadExternalData();
        await loadAlerts();
        await loadHealthScore();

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

/**
 * Load external weather data based on current room's location
 */
async function loadExternalData() {
    const roomId = window.currentRoomId;

    try {
        let response;
        if (roomId && roomId !== 'all') {
            // Get external data for specific room's location
            response = await fetch(`/api/sensor-data/room/${roomId}/external`);
        } else {
            // Get latest external data overall
            response = await fetch('/api/sensor-data/external/latest');
        }

        const data = await response.json();

        if (!data.success) {
            showNoExternalDataMessage(data.message || 'No external data available');
            return;
        }

        // Update location name badge
        const locationNameEl = document.getElementById('externalLocationName');
        if (locationNameEl && data.locationName) {
            locationNameEl.textContent = data.locationName;
            locationNameEl.style.display = 'inline';
        }

        // Update external temperature
        const extTempEl = document.getElementById('externalTemperatureValue');
        if (extTempEl && data.externalTemperature) {
            const tempValue = data.externalTemperature.value;
            extTempEl.textContent = tempValue != null ? tempValue.toFixed(1) : '--';
        }

        // Update external humidity
        const extHumidityEl = document.getElementById('externalHumidityValue');
        if (extHumidityEl && data.externalHumidity) {
            const humidityValue = data.externalHumidity.value;
            extHumidityEl.textContent = humidityValue != null ? Math.round(humidityValue) : '--';
        }

        // Calculate and display differences
        updateDifferenceCards(data);

    } catch (error) {
        console.error('Error loading external data:', error);
        showNoExternalDataMessage('Error loading external data');
    }
}

/**
 * Update difference cards comparing indoor vs outdoor values
 */
function updateDifferenceCards(externalData) {
    const tempDiffEl = document.getElementById('tempDifferenceValue');
    const tempDiffLabelEl = document.getElementById('tempDifferenceLabel');
    const humidityDiffEl = document.getElementById('humidityDifferenceValue');
    const humidityDiffLabelEl = document.getElementById('humidityDifferenceLabel');

    // Temperature difference
    if (tempDiffEl && currentIndoorTemp != null && externalData.externalTemperature?.value != null) {
        const diff = currentIndoorTemp - externalData.externalTemperature.value;
        tempDiffEl.textContent = (diff >= 0 ? '+' : '') + diff.toFixed(1);

        if (tempDiffLabelEl) {
            if (diff > 0) {
                tempDiffLabelEl.textContent = 'Indoor warmer';
            } else if (diff < 0) {
                tempDiffLabelEl.textContent = 'Indoor cooler';
            } else {
                tempDiffLabelEl.textContent = 'Same as outside';
            }
        }
    } else if (tempDiffEl) {
        tempDiffEl.textContent = '--';
    }

    // Humidity difference
    if (humidityDiffEl && currentIndoorHumidity != null && externalData.externalHumidity?.value != null) {
        const diff = currentIndoorHumidity - externalData.externalHumidity.value;
        humidityDiffEl.textContent = (diff >= 0 ? '+' : '') + Math.round(diff);

        if (humidityDiffLabelEl) {
            if (diff > 0) {
                humidityDiffLabelEl.textContent = 'Indoor more humid';
            } else if (diff < 0) {
                humidityDiffLabelEl.textContent = 'Indoor drier';
            } else {
                humidityDiffLabelEl.textContent = 'Same as outside';
            }
        }
    } else if (humidityDiffEl) {
        humidityDiffEl.textContent = '--';
    }
}

/**
 * Show no external data message
 */
function showNoExternalDataMessage(message) {
    const locationNameEl = document.getElementById('externalLocationName');
    if (locationNameEl) {
        locationNameEl.textContent = message || 'No data';
        locationNameEl.style.display = 'inline';
    }

    const extTempEl = document.getElementById('externalTemperatureValue');
    if (extTempEl) extTempEl.textContent = '--';

    const extHumidityEl = document.getElementById('externalHumidityValue');
    if (extHumidityEl) extHumidityEl.textContent = '--';

    const tempDiffEl = document.getElementById('tempDifferenceValue');
    if (tempDiffEl) tempDiffEl.textContent = '--';

    const humidityDiffEl = document.getElementById('humidityDifferenceValue');
    if (humidityDiffEl) humidityDiffEl.textContent = '--';
}

/**
 * Load active alerts
 */
async function loadAlerts() {
    const roomId = window.currentRoomId;

    try {
        let response;
        if (roomId && roomId !== 'all') {
            response = await fetch(`/api/alerts/room/${roomId}`);
        } else {
            response = await fetch('/api/alerts/active');
        }

        const data = await response.json();

        if (!data.success) {
            console.error('Failed to load alerts');
            return;
        }

        updateAlertsDisplay(data.alerts || [], data.count || 0);

    } catch (error) {
        console.error('Error loading alerts:', error);
    }
}

/**
 * Update alerts display in the UI
 */
function updateAlertsDisplay(alerts, count) {
    const statusBadge = document.getElementById('alertStatusBadge');
    const statusIcon = document.getElementById('alertStatusIcon');
    const statusText = document.getElementById('alertStatusText');
    const noAlertsMessage = document.getElementById('noAlertsMessage');
    const alertsList = document.getElementById('alertsList');

    if (count === 0) {
        // All clear
        if (statusBadge) {
            statusBadge.className = 'status-badge success';
        }
        if (statusIcon) statusIcon.textContent = '✓';
        if (statusText) statusText.textContent = 'All Clear';
        if (noAlertsMessage) noAlertsMessage.style.display = 'block';
        if (alertsList) alertsList.style.display = 'none';
    } else {
        // Has alerts
        const hasCritical = alerts.some(a => a.severity === 'danger');
        if (statusBadge) {
            statusBadge.className = `status-badge ${hasCritical ? 'danger' : 'warning'}`;
        }
        if (statusIcon) statusIcon.textContent = '⚠';
        if (statusText) statusText.textContent = `${count} Alert${count > 1 ? 's' : ''}`;
        if (noAlertsMessage) noAlertsMessage.style.display = 'none';
        if (alertsList) {
            alertsList.style.display = 'flex';
            alertsList.innerHTML = alerts.map(alert => `
                <div class="alert-item ${alert.severity}">
                    <div class="alert-item-icon">${alert.icon}</div>
                    <div class="alert-item-content">
                        <div class="alert-item-title">${alert.type.replace(/_/g, ' ')}</div>
                        <div class="alert-item-message">${alert.message}</div>
                        <div class="alert-item-meta">
                            <span class="alert-item-room">${alert.roomNumber || 'Room'}</span>
                            <span>${alert.timestamp || ''}</span>
                        </div>
                    </div>
                    <div class="alert-item-actions">
                        <button class="alert-resolve-btn" onclick="resolveAlert(${alert.id})">
                            ✓ Resolve
                        </button>
                    </div>
                </div>
            `).join('');
        }
    }
}

/**
 * Resolve an alert
 */
async function resolveAlert(alertId) {
    try {
        const response = await fetch(`/api/alerts/${alertId}/resolve`, { method: 'POST' });
        const data = await response.json();

        if (data.success) {
            // Reload alerts
            await loadAlerts();
        } else {
            console.error('Failed to resolve alert:', data.message);
        }
    } catch (error) {
        console.error('Error resolving alert:', error);
    }
}

/**
 * Load health score
 */
async function loadHealthScore() {
    const deviceId = getActiveDeviceId();
    const roomId = window.currentRoomId;

    try {
        let response;
        if (deviceId && deviceId !== 'all') {
            response = await fetch(`/api/health-score/device/${deviceId}`);
        } else if (roomId && roomId !== 'all') {
            response = await fetch(`/api/health-score/room/${roomId}`);
        } else if (roomId === 'all') {
            // For "All Rooms" - try to get health score from first available device
            if (typeof getCurrentRoomDeviceIds === 'function') {
                const deviceIds = getCurrentRoomDeviceIds();
                if (deviceIds && deviceIds.length > 0) {
                    response = await fetch(`/api/health-score/device/${deviceIds[0]}`);
                } else {
                    // No devices available
                    updateHealthScoreDisplay(null, true);
                    return;
                }
            } else {
                updateHealthScoreDisplay(null, true);
                return;
            }
        } else {
            // No specific selection - show default
            updateHealthScoreDisplay(null);
            return;
        }

        const data = await response.json();

        if (data.success) {
            updateHealthScoreDisplay(data, roomId === 'all');
        } else {
            // Show the error message from the API if available
            updateHealthScoreDisplay({
                score: null,
                message: data.message || 'No data available'
            }, roomId === 'all');
        }

    } catch (error) {
        console.error('Error loading health score:', error);
        updateHealthScoreDisplay(null);
    }
}

/**
 * Update health score display
 */
function updateHealthScoreDisplay(data, isOverview = false) {
    const scoreValue = document.getElementById('healthScoreValue');
    const scorePath = document.getElementById('healthScorePath');
    const scoreLabel = document.getElementById('healthScoreLabel');
    const scoreText = document.getElementById('healthScoreText');

    // Comfort and safety elements
    const comfortValue = document.getElementById('comfortIndexValue');
    const comfortLabel = document.getElementById('comfortIndexLabel');
    const safetyValue = document.getElementById('safetyIndexValue');
    const safetyLabel = document.getElementById('safetyIndexLabel');

    if (!data || data.score === undefined || data.score === null) {
        if (scoreValue) scoreValue.textContent = '--';
        if (scorePath) scorePath.style.strokeDasharray = '0, 100';
        // Use message from API if available
        if (scoreLabel) scoreLabel.textContent = data?.message || 'No data available';
        if (scoreText) scoreText.textContent = isOverview ? 'Overview mode' : 'No sensor data';
        if (comfortValue) comfortValue.textContent = '--';
        if (comfortLabel) { comfortLabel.textContent = '--'; comfortLabel.className = 'index-badge'; }
        if (safetyValue) safetyValue.textContent = '--';
        if (safetyLabel) { safetyLabel.textContent = '--'; safetyLabel.className = 'index-badge'; }
        return;
    }

    const score = data.score;
    const color = data.color || '#22c55e';
    const label = data.label || 'Good';

    if (scoreValue) scoreValue.textContent = score;

    if (scorePath) {
        scorePath.style.strokeDasharray = `${score}, 100`;
        scorePath.style.stroke = color;
    }

    if (scoreLabel) {
        const labelSuffix = isOverview ? ' (sample)' : '';
        scoreLabel.textContent = `${label} air quality${labelSuffix}`;
    }

    if (scoreText) {
        scoreText.textContent = getHealthDescription(score);
        scoreText.style.color = color;
    }

    // Update comfort index
    if (data.comfortIndex !== undefined) {
        if (comfortValue) comfortValue.textContent = Math.round(data.comfortIndex);
        if (comfortLabel && data.comfortLabel) {
            comfortLabel.textContent = data.comfortLabel;
            comfortLabel.className = 'index-badge ' + data.comfortLabel.toLowerCase();
        }
    }

    // Update safety index
    if (data.safetyIndex !== undefined) {
        if (safetyValue) safetyValue.textContent = Math.round(data.safetyIndex);
        if (safetyLabel && data.safetyLabel) {
            safetyLabel.textContent = data.safetyLabel;
            safetyLabel.className = 'index-badge ' + data.safetyLabel.toLowerCase();
        }
    }
}

/**
 * Get health score description
 */
function getHealthDescription(score) {
    if (score >= 90) return 'Excellent conditions';
    if (score >= 75) return 'Good conditions';
    if (score >= 60) return 'Fair - some concerns';
    if (score >= 40) return 'Poor - action needed';
    return 'Critical - immediate attention';
}

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', initRealtimePanel);

// Export for external use
window.RealtimePanel = {
    loadRealtimeData,
    loadAggregatedData,
    loadExternalData,
    loadAlerts,
    loadHealthScore,
    resolveAlert,
    updateMetricCard,
    onRoomSelected,
    onAllRoomsSelected,
    getActiveDeviceId
};

// Make resolveAlert available globally for onclick
window.resolveAlert = resolveAlert;

