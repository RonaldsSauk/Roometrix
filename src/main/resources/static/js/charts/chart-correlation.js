/**
 * Correlation Charts Module
 * Scatter plots with linear regression and correlation matrix heatmap
 */

/**
 * Calculate linear regression for a set of points
 */
function calculateLinearRegression(points) {
    if (!points || points.length < 2) return null;

    const n = points.length;
    let sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

    points.forEach(p => {
        sumX += p.x;
        sumY += p.y;
        sumXY += p.x * p.y;
        sumX2 += p.x * p.x;
    });

    const slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
    const intercept = (sumY - slope * sumX) / n;

    // Get min and max x for line endpoints
    const minX = Math.min(...points.map(p => p.x));
    const maxX = Math.max(...points.map(p => p.x));

    return {
        slope,
        intercept,
        linePoints: [
            { x: minX, y: slope * minX + intercept },
            { x: maxX, y: slope * maxX + intercept }
        ]
    };
}

/**
 * Create scatter chart with linear regression line
 */
function createScatterWithRegression(canvasId, scatterData, xLabel, yLabel, color, tooltipFormat) {
    const { chartDefaults } = window.ChartConfig;
    const { destroyChart, setChartInstance } = window.ChartUtils;

    if (!document.getElementById(canvasId)) return null;

    destroyChart(canvasId);
    const ctx = document.getElementById(canvasId);

    // Calculate regression line
    const regression = calculateLinearRegression(scatterData);

    const datasets = [{
        label: 'Data Points',
        data: scatterData,
        backgroundColor: color,
        pointRadius: 5,
        pointHoverRadius: 7,
        type: 'scatter'
    }];

    // Add regression line if we have enough data
    if (regression && regression.linePoints) {
        datasets.push({
            label: 'Trend Line',
            data: regression.linePoints,
            borderColor: color,
            borderWidth: 2,
            borderDash: [5, 5],
            pointRadius: 0,
            type: 'line',
            fill: false
        });
    }

    const chart = new Chart(ctx, {
        type: 'scatter',
        data: { datasets },
        options: {
            ...chartDefaults,
            scales: {
                x: {
                    title: { display: true, text: xLabel }
                },
                y: {
                    title: { display: true, text: yLabel },
                    beginAtZero: true
                }
            },
            plugins: {
                ...chartDefaults.plugins,
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: tooltipFormat
                    }
                }
            }
        }
    });

    setChartInstance(canvasId, chart);
    return chart;
}

/**
 * Initialize correlation charts with period support
 */
async function initCorrelationCharts(deviceId, period = '24h') {
    const { DEFAULT_DEVICE_ID, chartDefaults, chartColors } = window.ChartConfig;
    const { destroyChart, setChartInstance } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    period = period || window.currentPeriod || '24h';

    console.log(`Initializing correlation charts for device ${deviceId} with period ${period}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/correlation?period=${period}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch correlation data');
            return;
        }

        // Update correlation coefficient displays
        updateCorrelationCoefficients(data.coefficients);

        // 1. Temperature vs Occupancy Scatter with regression
        createScatterWithRegression(
            'tempOccupancyChart',
            data.scatterData.temperatureVsOccupancy || [],
            'Temperature (°C)',
            'Occupancy',
            chartColors.temperature.border,
            (ctx) => `Temp: ${ctx.parsed.x.toFixed(1)}°C, Occ: ${ctx.parsed.y}`
        );

        // 2. CO2 vs Occupancy Scatter with regression
        createScatterWithRegression(
            'co2OccupancyChart',
            data.scatterData.co2VsOccupancy || [],
            'CO₂ (ppm)',
            'Occupancy',
            chartColors.co2.border,
            (ctx) => `CO₂: ${ctx.parsed.x.toFixed(0)} ppm, Occ: ${ctx.parsed.y}`
        );

        // 3. Humidity vs Temperature Scatter with regression
        createScatterWithRegression(
            'humidityTempChart',
            data.scatterData.humidityVsTemperature || [],
            'Humidity (%)',
            'Temperature (°C)',
            chartColors.humidity.border,
            (ctx) => `Humidity: ${ctx.parsed.x.toFixed(1)}%, Temp: ${ctx.parsed.y.toFixed(1)}°C`
        );

        // 4. Noise vs Occupancy Scatter with regression
        createScatterWithRegression(
            'noiseOccupancyChart',
            data.scatterData.noiseVsOccupancy || [],
            'Noise (dB)',
            'Occupancy',
            chartColors.noise.border,
            (ctx) => `Noise: ${ctx.parsed.x.toFixed(1)} dB, Occ: ${ctx.parsed.y}`
        );

        // 5. TVOC vs Occupancy Scatter with regression
        createScatterWithRegression(
            'tvocOccupancyChart',
            data.scatterData.tvocVsOccupancy || [],
            'TVOC (ppb)',
            'Occupancy',
            chartColors.tvoc.border,
            (ctx) => `TVOC: ${ctx.parsed.x.toFixed(0)} ppb, Occ: ${ctx.parsed.y}`
        );

        // 6. Correlation Matrix Heatmap
        if (document.getElementById('correlationMatrixChart')) {
            renderCorrelationMatrix('correlationMatrixChart', data.correlationMatrix);
        }

        // 6. Update Key Findings section dynamically
        updateKeyFindings(data.correlationMatrix);

    } catch (error) {
        console.error('Error initializing correlation charts:', error);
    }
}

/**
 * Update correlation coefficient displays in the UI
 */
function updateCorrelationCoefficients(coefficients) {
    if (!coefficients) return;

    // Update subtitle text with real coefficients
    const updates = [
        { id: 'tempOccupancyChart', key: 'tempVsOccupancy' },
        { id: 'co2OccupancyChart', key: 'co2VsOccupancy' },
        { id: 'humidityTempChart', key: 'humidityVsTemp' },
        { id: 'noiseOccupancyChart', key: 'noiseVsOccupancy' },
        { id: 'tvocOccupancyChart', key: 'tvocVsOccupancy' }
    ];

    updates.forEach(({ id, key }) => {
        const subtitle = document.querySelector(`#${id}`)?.closest('.chart-container')?.querySelector('.chart-subtitle');
        if (subtitle && coefficients[key] !== undefined) {
            const r = coefficients[key].toFixed(2);
            const strength = Math.abs(coefficients[key]) > 0.7 ? 'Strong' :
                            Math.abs(coefficients[key]) > 0.3 ? 'Moderate' : 'Weak';
            subtitle.textContent = `r = ${r} (${strength})`;
        }
    });
}

/**
 * Render correlation matrix as a proper heatmap
 */
function renderCorrelationMatrix(canvasId, matrix) {
    const { destroyChart, setChartInstance } = window.ChartUtils;

    destroyChart(canvasId);
    const canvas = document.getElementById(canvasId);
    if (!canvas || !matrix) return;

    const metrics = Object.keys(matrix);
    const ctx = canvas.getContext('2d');

    // Get container size for responsive rendering
    const container = canvas.parentElement;
    const containerWidth = container.clientWidth;
    const containerHeight = container.clientHeight;

    // Set canvas size to match container (for high DPI)
    const dpr = window.devicePixelRatio || 1;
    canvas.width = containerWidth * dpr;
    canvas.height = containerHeight * dpr;
    canvas.style.width = containerWidth + 'px';
    canvas.style.height = containerHeight + 'px';
    ctx.scale(dpr, dpr);

    // Clear canvas
    ctx.clearRect(0, 0, containerWidth, containerHeight);

    // Calculate cell size based on available space with padding for labels
    const labelPadding = Math.max(80, containerWidth * 0.15);
    const availableSize = Math.min(containerWidth, containerHeight) - labelPadding;
    const cellSize = availableSize / metrics.length;
    const offsetX = labelPadding;
    const offsetY = labelPadding * 0.8;

    // Font sizes based on cell size
    const valueFontSize = Math.max(10, Math.min(14, cellSize * 0.28));
    const labelFontSize = Math.max(9, Math.min(12, cellSize * 0.22));

    // Draw cells with rounded corners
    metrics.forEach((metric1, i) => {
        metrics.forEach((metric2, j) => {
            const value = matrix[metric1][metric2];
            const x = offsetX + j * cellSize;
            const y = offsetY + i * cellSize;
            const padding = 2;

            // Draw rounded rectangle
            ctx.fillStyle = getCorrelationColor(value);
            ctx.beginPath();
            const radius = Math.min(4, cellSize * 0.08);
            ctx.roundRect(x + padding, y + padding, cellSize - padding * 2, cellSize - padding * 2, radius);
            ctx.fill();

            // Draw value text
            ctx.fillStyle = Math.abs(value) > 0.5 ? '#fff' : '#333';
            ctx.font = `bold ${valueFontSize}px Arial`;
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            ctx.fillText(value.toFixed(2), x + cellSize / 2, y + cellSize / 2);
        });
    });

    // Draw labels with better styling
    ctx.fillStyle = '#333';
    ctx.font = `${labelFontSize}px Arial`;

    // Column labels (top)
    metrics.forEach((metric, j) => {
        ctx.save();
        ctx.translate(offsetX + j * cellSize + cellSize / 2, offsetY - 8);
        ctx.rotate(-Math.PI / 4);
        ctx.textAlign = 'left';
        ctx.fillText(metric, 0, 0);
        ctx.restore();
    });

    // Row labels (left)
    ctx.textAlign = 'right';
    ctx.textBaseline = 'middle';
    metrics.forEach((metric, i) => {
        ctx.fillText(metric, offsetX - 8, offsetY + i * cellSize + cellSize / 2);
    });

    // Add resize listener for responsiveness
    if (!canvas._resizeHandler) {
        canvas._resizeHandler = () => renderCorrelationMatrix(canvasId, matrix);
        window.addEventListener('resize', debounce(canvas._resizeHandler, 250));
    }
}

// Simple debounce helper for resize events
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * Get color for correlation value
 */
function getCorrelationColor(value) {
    const absValue = Math.abs(value);

    if (value > 0) {
        // Positive: blue shades
        if (absValue > 0.7) return '#1565C0';
        if (absValue > 0.5) return '#1E88E5';
        if (absValue > 0.3) return '#64B5F6';
        return '#BBDEFB';
    } else {
        // Negative: red shades
        if (absValue > 0.7) return '#C62828';
        if (absValue > 0.5) return '#E53935';
        if (absValue > 0.3) return '#EF9A9A';
        return '#FFCDD2';
    }
}

/**
 * Mapping for user-friendly metric names and insights
 */
const metricLabels = {
    'Temperature': 'Temperature',
    'Humidity': 'Humidity',
    'CO2': 'CO₂',
    'Noise': 'Noise',
    'Occupancy': 'Occupancy',
    'Light': 'Light',
    'TVOC': 'TVOC'
};

const correlationInsights = {
    'CO2-Occupancy': 'Higher occupancy directly increases CO₂ levels',
    'Occupancy-CO2': 'Higher occupancy directly increases CO₂ levels',
    'Temperature-Occupancy': 'More people generate more heat',
    'Occupancy-Temperature': 'More people generate more heat',
    'Noise-Occupancy': 'Noise levels rise with more occupants',
    'Occupancy-Noise': 'Noise levels rise with more occupants',
    'Humidity-Temperature': 'Inverse relationship commonly observed',
    'Temperature-Humidity': 'Inverse relationship commonly observed',
    'CO2-Humidity': 'Related to ventilation and breathing patterns',
    'Humidity-CO2': 'Related to ventilation and breathing patterns',
    'Light-Occupancy': 'Room usage affects lighting needs',
    'Occupancy-Light': 'Room usage affects lighting needs',
    'TVOC-Occupancy': 'More people increase volatile organic compounds',
    'Occupancy-TVOC': 'More people increase volatile organic compounds',
    'TVOC-CO2': 'Both rise with occupancy and poor ventilation',
    'CO2-TVOC': 'Both rise with occupancy and poor ventilation',
    'TVOC-Temperature': 'Higher temps can increase VOC emissions',
    'Temperature-TVOC': 'Higher temps can increase VOC emissions',
    'TVOC-Humidity': 'Humidity affects VOC release from materials',
    'Humidity-TVOC': 'Humidity affects VOC release from materials'
};

/**
 * Update Key Findings section dynamically based on correlation matrix
 */
function updateKeyFindings(matrix) {
    const positiveList = document.getElementById('positiveCorrelations');
    const negativeList = document.getElementById('negativeCorrelations');

    if (!positiveList || !negativeList || !matrix) return;

    // Extract all correlation pairs (avoiding duplicates and self-correlations)
    const correlations = [];
    const metrics = Object.keys(matrix);

    for (let i = 0; i < metrics.length; i++) {
        for (let j = i + 1; j < metrics.length; j++) {
            const metric1 = metrics[i];
            const metric2 = metrics[j];
            const value = matrix[metric1][metric2];

            if (value !== undefined && !isNaN(value)) {
                correlations.push({
                    metric1,
                    metric2,
                    value,
                    absValue: Math.abs(value)
                });
            }
        }
    }

    // Sort by absolute correlation value
    correlations.sort((a, b) => b.absValue - a.absValue);

    // Separate positive and negative correlations
    const positive = correlations.filter(c => c.value > 0.2);
    const negative = correlations.filter(c => c.value < -0.2);

    // Generate HTML for positive correlations
    if (positive.length > 0) {
        positiveList.innerHTML = positive.slice(0, 4).map(c => {
            const label1 = metricLabels[c.metric1] || c.metric1;
            const label2 = metricLabels[c.metric2] || c.metric2;
            const key = `${c.metric1}-${c.metric2}`;
            const insight = correlationInsights[key] || getGenericInsight(c.value);
            const strength = c.absValue > 0.7 ? 'Strong' : c.absValue > 0.4 ? 'Moderate' : 'Weak';
            const strengthClass = c.absValue > 0.7 ? 'correlation-strong' : 'correlation-moderate';

            return `<li><strong>${label1} & ${label2}</strong> 
                    <span class="correlation-value ${strengthClass}">(r = ${c.value.toFixed(2)})</span>: 
                    ${insight}</li>`;
        }).join('');
    } else {
        positiveList.innerHTML = '<li class="text-muted">No significant positive correlations found</li>';
    }

    // Generate HTML for negative correlations
    if (negative.length > 0) {
        negativeList.innerHTML = negative.slice(0, 4).map(c => {
            const label1 = metricLabels[c.metric1] || c.metric1;
            const label2 = metricLabels[c.metric2] || c.metric2;
            const key = `${c.metric1}-${c.metric2}`;
            const insight = correlationInsights[key] || getGenericInsight(c.value);

            return `<li><strong>${label1} & ${label2}</strong> 
                    <span class="correlation-value correlation-negative">(r = ${c.value.toFixed(2)})</span>: 
                    ${insight}</li>`;
        }).join('');
    } else {
        negativeList.innerHTML = '<li class="text-muted">No significant negative correlations found</li>';
    }
}

/**
 * Get generic insight text based on correlation value
 */
function getGenericInsight(value) {
    const absValue = Math.abs(value);
    if (value > 0) {
        if (absValue > 0.7) return 'Strong positive relationship detected';
        if (absValue > 0.4) return 'Moderate positive relationship';
        return 'Weak positive relationship';
    } else {
        if (absValue > 0.7) return 'Strong inverse relationship detected';
        if (absValue > 0.4) return 'Moderate inverse relationship';
        return 'Weak inverse relationship';
    }
}

// Export for use in other modules
window.ChartCorrelation = {
    initCorrelationCharts,
    renderCorrelationMatrix,
    updateCorrelationCoefficients,
    updateKeyFindings,
    createScatterWithRegression,
    calculateLinearRegression
};

