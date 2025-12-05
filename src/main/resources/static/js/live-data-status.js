/**
 * Live Data Status Module
 * Global module for monitoring sensor data freshness across all pages
 */

(function() {
    'use strict';

    const REFRESH_INTERVAL = 30000; // 30 seconds
    const API_ENDPOINT = '/api/sensor-data/rooms/occupancy-heatmap';

    /**
     * Update the timestamp in header
     */
    function updateTimestamp() {
        const timestampElements = document.querySelectorAll('.header-timestamp span:last-child');
        if (timestampElements.length > 0) {
            const now = new Date();
            const formatted = now.getFullYear() + '-' +
                String(now.getMonth() + 1).padStart(2, '0') + '-' +
                String(now.getDate()).padStart(2, '0') + ' ' +
                String(now.getHours()).padStart(2, '0') + ':' +
                String(now.getMinutes()).padStart(2, '0') + ':' +
                String(now.getSeconds()).padStart(2, '0');

            timestampElements.forEach(el => {
                el.textContent = formatted;
            });
        }
    }

    /**
     * Update the live data indicator status
     * @param {string} status - 'green', 'yellow', or 'red'
     * @param {object} details - { fresh, total } counts
     */
    function updateLiveIndicator(status, details) {
        const indicator = document.getElementById('liveDataIndicator');
        if (!indicator) {
            console.warn('Live data indicator element not found');
            return;
        }

        // Remove all status classes
        indicator.classList.remove('status-green', 'status-yellow', 'status-red');

        // Add appropriate status class
        indicator.classList.add('status-' + status);

        // Update text based on status
        const statusTexts = {
            green: 'Live Data',
            yellow: 'Data Delayed',
            red: 'Offline'
        };

        indicator.textContent = statusTexts[status] || 'Offline';

        if (details) {
            indicator.title = `${details.fresh}/${details.total} sensors current`;
        } else {
            indicator.title = 'Unable to fetch sensor status';
        }

        console.log(`Live data status updated: ${status}`);
    }

    /**
     * Fetch data status from API
     */
    async function fetchDataStatus() {
        try {
            const response = await fetch(API_ENDPOINT);

            if (!response.ok) {
                console.error('API response not ok:', response.status);
                updateLiveIndicator('red', null);
                return;
            }

            const data = await response.json();

            if (data.success && data.dataStatus) {
                updateLiveIndicator(data.dataStatus.overall, {
                    fresh: data.dataStatus.fresh,
                    total: data.dataStatus.total
                });
            } else {
                console.warn('No dataStatus in API response');
                updateLiveIndicator('red', null);
            }
        } catch (error) {
            console.error('Error fetching data status:', error);
            updateLiveIndicator('red', null);
        }
    }

    /**
     * Refresh all data - updates timestamp and fetches fresh data status
     */
    function refreshAllData() {
        updateTimestamp();
        fetchDataStatus();

        // Dispatch custom event for page-specific refresh handlers
        window.dispatchEvent(new CustomEvent('liveDataRefresh'));
    }

    /**
     * Initialize the live data monitoring
     */
    function init() {
        console.log('Initializing live data status monitoring...');

        // Initial update
        refreshAllData();

        // Set up interval for periodic refresh
        setInterval(refreshAllData, REFRESH_INTERVAL);

        console.log('Live data monitoring initialized (30s refresh interval)');
    }

    // Initialize when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

    // Export for external use
    window.LiveDataStatus = {
        refresh: refreshAllData,
        updateIndicator: updateLiveIndicator,
        updateTimestamp: updateTimestamp
    };

})();

