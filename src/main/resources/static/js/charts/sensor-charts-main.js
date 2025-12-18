/**
 * Sensor Charts Main Module for Roometrix
 * This file loads all chart sub-modules and provides backward compatibility
 *
 * Sub-modules (load in order):
 *   1. chart-config.js      - Configuration and colors
 *   2. chart-utils.js       - Core utilities (destroy, create)
 *   3. chart-statistics.js  - Statistics card updates
 *   4. chart-temperature-trends.js - Individual metric charts
 *   5. chart-combined-metrics.js - Multi-metric combined chart
 *   6. chart-threshold-events.js - Threshold exceedance bar chart
 *   7. chart-distribution.js - Distribution histograms
 *   8. chart-correlation.js  - Scatter plots and correlation matrix
 *   9. chart-predictive.js   - Comfort/safety forecasts
 *  10. chart-forecast.js     - 24h forecast charts
 *  11. chart-room-data.js    - Room-specific data fetching
 *  12. chart-page-init.js    - Page initialization and period buttons
 */

(function() {
    'use strict';

    // Track current period
    let currentPeriod = '24h';

    /**
     * Initialize charts based on the current page
     */
    async function initPageCharts() {
        // Wait for all modules to be loaded
        if (!window.ChartConfig || !window.ChartUtils) {
            console.warn('Chart modules not loaded yet, waiting...');
            setTimeout(initPageCharts, 100);
            return;
        }

        const { DEFAULT_DEVICE_ID } = window.ChartConfig;
        const deviceId = window.currentDeviceId || DEFAULT_DEVICE_ID;
        const path = window.location.pathname;

        console.log('Initializing charts for page:', path);

        let refreshFunction = null;

        // Determine which charts to initialize based on page
        if (path.includes('time-trends')) {
            await window.ChartTimeTrends.initTimeTrendsCharts(deviceId, '7d');
            currentPeriod = '7d';
            refreshFunction = () => window.ChartTimeTrends.initTimeTrendsCharts(deviceId, currentPeriod);
        } else if (path.includes('combined-metrics')) {
            await window.ChartCombinedMetrics.initCombinedMetricsChart(deviceId, '24h');
            currentPeriod = '24h';
            refreshFunction = () => window.ChartCombinedMetrics.initCombinedMetricsChart(deviceId, currentPeriod);
        } else if (path.includes('distribution')) {
            if (window.ChartDistribution) {
                await window.ChartDistribution.initDistributionCharts(deviceId);
                refreshFunction = () => window.ChartDistribution.initDistributionCharts(deviceId);
            }
        } else if (path.includes('correlation')) {
            if (window.ChartCorrelation) {
                await window.ChartCorrelation.initCorrelationCharts(deviceId);
                refreshFunction = () => window.ChartCorrelation.initCorrelationCharts(deviceId);
            }
        } else if (path.includes('predictive')) {
            if (window.ChartPredictive) {
                await window.ChartPredictive.initPredictiveCharts(deviceId);
                refreshFunction = () => window.ChartPredictive.initPredictiveCharts(deviceId);
            }
        } else if (path.includes('forecast')) {
            if (window.ChartForecast) {
                await window.ChartForecast.initForecastCharts(deviceId);
                refreshFunction = () => window.ChartForecast.initForecastCharts(deviceId);
            }
        }

        // Listen for global refresh events from live-data-status.js
        if (refreshFunction) {
            window.addEventListener('liveDataRefresh', refreshFunction);
        }

        // Handle window resize with debounce - reload charts with new responsive points
        let resizeTimeout;
        let lastWidth = window.innerWidth;

        window.addEventListener('resize', () => {
            clearTimeout(resizeTimeout);
            resizeTimeout = setTimeout(() => {
                const newWidth = window.innerWidth;
                // Only reload if width changed significantly (crossed breakpoint)
                const crossedBreakpoint =
                    (lastWidth < 768 && newWidth >= 768) ||
                    (lastWidth >= 768 && newWidth < 768) ||
                    (lastWidth < 1200 && newWidth >= 1200) ||
                    (lastWidth >= 1200 && newWidth < 1200);

                if (crossedBreakpoint && refreshFunction) {
                    console.log('Breakpoint crossed, reloading charts with new responsive points');
                    refreshFunction();
                }
                lastWidth = newWidth;
            }, 300);
        });

        // Track current period from button clicks
        document.querySelectorAll('.chart-control-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                currentPeriod = this.textContent.toLowerCase();
            });
        });
    }

    // Initialize when DOM is ready
    document.addEventListener('DOMContentLoaded', initPageCharts);

    // Export functions for external use (backward compatibility)
    window.SensorCharts = {
        // Time Trends
        initTimeTrendsCharts: (...args) => window.ChartTimeTrends?.initTimeTrendsCharts(...args),
        updateTimeTrendsWithData: (...args) => window.ChartTimeTrends?.updateTimeTrendsWithData(...args),

        // Combined Metrics
        initCombinedMetricsChart: (...args) => window.ChartCombinedMetrics?.initCombinedMetricsChart(...args),
        updateCombinedMetricsWithData: (...args) => window.ChartCombinedMetrics?.updateCombinedMetricsWithData(...args),

        // Threshold Events
        initThresholdEventsChart: (...args) => window.ChartThresholdEvents?.initThresholdEventsChart(...args),
        updateThresholdEventsChart: (...args) => window.ChartThresholdEvents?.updateThresholdEventsChart(...args),

        // Distribution
        initDistributionCharts: (...args) => window.ChartDistribution?.initDistributionCharts(...args),

        // Correlation
        initCorrelationCharts: (...args) => window.ChartCorrelation?.initCorrelationCharts(...args),

        // Predictive
        initPredictiveCharts: (...args) => window.ChartPredictive?.initPredictiveCharts(...args),

        // Forecast
        initForecastCharts: (...args) => window.ChartForecast?.initForecastCharts(...args),

        // Utils
        destroyChart: (...args) => window.ChartUtils?.destroyChart(...args),
        createLineChart: (...args) => window.ChartUtils?.createLineChart(...args),

        // Room Data
        fetchRoomDataForPeriod: (...args) => window.ChartRoomData?.fetchRoomDataForPeriod(...args),
        fetchRoomThresholdEvents: (...args) => window.ChartRoomData?.fetchRoomThresholdEvents(...args),

        // Config
        getResponsivePoints: (...args) => window.ChartConfig?.getResponsivePoints(...args),
        get chartColors() { return window.ChartConfig?.chartColors; }
    };

    // Also export globally for inline scripts (backward compatibility)
    Object.defineProperty(window, 'createLineChart', {
        get() { return window.ChartUtils?.createLineChart; }
    });
    Object.defineProperty(window, 'destroyChart', {
        get() { return window.ChartUtils?.destroyChart; }
    });

})();

