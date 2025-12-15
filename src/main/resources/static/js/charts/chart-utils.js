/**
 * Chart Utilities Module
 * Core utilities for chart creation and management
 */

// Chart instances storage for cleanup
const chartInstances = {};

/**
 * Start subtle loop animation for chart - CSS-based glow pulse
 */
function startLoopAnimation(chart) {
    if (!chart || !chart.canvas) return;
    chart.canvas.classList.add('chart-pulse-animation');
}

/**
 * Stop loop animation for a chart
 */
function stopLoopAnimation(chart) {
    if (chart && chart.canvas) {
        chart.canvas.classList.remove('chart-pulse-animation');
    }
    if (chart && chart.loopAnimationId) {
        cancelAnimationFrame(chart.loopAnimationId);
        chart.loopAnimationId = null;
    }
}

/**
 * Destroy existing chart instance and stop animations
 */
function destroyChart(chartId) {
    if (chartInstances[chartId]) {
        stopLoopAnimation(chartInstances[chartId]);
        chartInstances[chartId].destroy();
        delete chartInstances[chartId];
    }
}

/**
 * Create a line chart
 */
function createLineChart(canvasId, labels, datasets, options = {}) {
    destroyChart(canvasId);

    const ctx = document.getElementById(canvasId);
    if (!ctx) {
        console.error(`Canvas element not found: ${canvasId}`);
        return null;
    }

    const { chartDefaults } = window.ChartConfig;

    const config = {
        type: 'line',
        data: {
            labels: labels,
            datasets: datasets
        },
        options: {
            ...chartDefaults,
            ...options
        }
    };

    const chart = new Chart(ctx, config);
    chartInstances[canvasId] = chart;

    // Start loop animation after initial animation completes
    setTimeout(() => {
        startLoopAnimation(chart);
    }, 2000);

    return chart;
}

/**
 * Get a chart instance by ID
 */
function getChartInstance(chartId) {
    return chartInstances[chartId] || null;
}

/**
 * Store a chart instance
 */
function setChartInstance(chartId, chart) {
    chartInstances[chartId] = chart;
}

// Export for use in other modules
window.ChartUtils = {
    chartInstances,
    startLoopAnimation,
    stopLoopAnimation,
    destroyChart,
    createLineChart,
    getChartInstance,
    setChartInstance
};

// Also export globally for backward compatibility
window.createLineChart = createLineChart;
window.destroyChart = destroyChart;

