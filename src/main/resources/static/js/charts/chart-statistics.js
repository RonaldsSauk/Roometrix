/**
 * Chart Statistics Module
 * Functions for updating statistics cards with chart data
 */

/**
 * Update statistics cards with data from API
 */
function updateStatisticsCards(stats) {
    const updateCard = (metric, data) => {
        const rangeEl = document.querySelector(`[data-stat="${metric}-range"]`);
        const avgEl = document.querySelector(`[data-stat="${metric}-avg"]`);

        if (rangeEl && data) {
            rangeEl.textContent = `${data.min}${data.unit} - ${data.max}${data.unit}`;
        }
        if (avgEl && data) {
            avgEl.textContent = `${data.avg}${data.unit}`;
        }
    };

    updateCard('temperature', stats.temperature);
    updateCard('humidity', stats.humidity);
    updateCard('co2', stats.co2);
    updateCard('noise', stats.noise);
    updateCard('occupancy', stats.occupancy);
}

/**
 * Update statistics cards by calculating from raw dataset arrays
 */
function updateStatisticsCardsFromData(datasets) {
    const calcStats = (arr, unit) => {
        const valid = arr.filter(v => v !== null && v !== undefined);
        if (valid.length === 0) return { min: '--', max: '--', avg: '--', unit };
        const min = Math.min(...valid);
        const max = Math.max(...valid);
        const avg = valid.reduce((a, b) => a + b, 0) / valid.length;
        return {
            min: Math.round(min * 10) / 10,
            max: Math.round(max * 10) / 10,
            avg: Math.round(avg * 10) / 10,
            unit
        };
    };

    const stats = {
        temperature: calcStats(datasets.temperature || [], '°C'),
        humidity: calcStats(datasets.humidity || [], '%'),
        co2: calcStats(datasets.co2 || [], ' ppm'),
        noise: calcStats(datasets.noise || [], ' dB'),
        occupancy: calcStats(datasets.occupancy || [], '')
    };

    updateStatisticsCards(stats);
}

// Export for use in other modules
window.ChartStatistics = {
    updateStatisticsCards,
    updateStatisticsCardsFromData
};

