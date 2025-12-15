/**
 * Correlation Charts Module
 * Scatter plots and correlation matrix visualizations
 */

/**
 * Initialize correlation placeholder charts
 */
async function initCorrelationCharts(deviceId) {
    const { DEFAULT_DEVICE_ID, chartDefaults, chartColors } = window.ChartConfig;
    const { destroyChart, setChartInstance } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    console.log(`Initializing correlation charts for device ${deviceId}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/correlation`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch correlation data');
            return;
        }

        // Temperature vs Occupancy Scatter
        if (document.getElementById('tempOccupancyChart')) {
            destroyChart('tempOccupancyChart');
            const ctx = document.getElementById('tempOccupancyChart');
            const chart = new Chart(ctx, {
                type: 'scatter',
                data: {
                    datasets: [{
                        label: 'Temperature vs Occupancy',
                        data: data.scatterData.temperatureVsOccupancy,
                        backgroundColor: chartColors.temperature.border,
                        pointRadius: 6
                    }]
                },
                options: {
                    ...chartDefaults,
                    scales: {
                        x: {
                            title: { display: true, text: 'Temperature (°C)' }
                        },
                        y: {
                            title: { display: true, text: 'Occupancy' }
                        }
                    }
                }
            });
            setChartInstance('tempOccupancyChart', chart);
        }

        // CO2 vs Occupancy Scatter
        if (document.getElementById('co2OccupancyChart')) {
            destroyChart('co2OccupancyChart');
            const ctx = document.getElementById('co2OccupancyChart');
            const chart = new Chart(ctx, {
                type: 'scatter',
                data: {
                    datasets: [{
                        label: 'CO₂ vs Occupancy',
                        data: data.scatterData.co2VsOccupancy,
                        backgroundColor: chartColors.co2.border,
                        pointRadius: 6
                    }]
                },
                options: {
                    ...chartDefaults,
                    scales: {
                        x: {
                            title: { display: true, text: 'CO₂ (ppm)' }
                        },
                        y: {
                            title: { display: true, text: 'Occupancy' }
                        }
                    }
                }
            });
            setChartInstance('co2OccupancyChart', chart);
        }

        // Correlation Matrix (using custom rendering or simplified version)
        if (document.getElementById('correlationMatrixChart')) {
            renderCorrelationMatrix('correlationMatrixChart', data.correlationMatrix);
        }

    } catch (error) {
        console.error('Error initializing correlation charts:', error);
    }
}

/**
 * Render correlation matrix as a heatmap-like display
 */
function renderCorrelationMatrix(canvasId, matrix) {
    const { chartDefaults } = window.ChartConfig;
    const { destroyChart, setChartInstance } = window.ChartUtils;

    destroyChart(canvasId);
    const ctx = document.getElementById(canvasId);
    if (!ctx) return;

    const metrics = Object.keys(matrix);
    const data = [];
    const backgroundColors = [];

    metrics.forEach((metric1, i) => {
        metrics.forEach((metric2, j) => {
            const value = matrix[metric1][metric2];
            data.push({
                x: j,
                y: i,
                v: value
            });

            // Color based on correlation strength
            const absValue = Math.abs(value);
            if (absValue > 0.7) {
                backgroundColors.push(value > 0 ? '#1565C0' : '#C62828');
            } else if (absValue > 0.3) {
                backgroundColors.push(value > 0 ? '#64B5F6' : '#EF9A9A');
            } else {
                backgroundColors.push('#E3F2FD');
            }
        });
    });

    // Simple bubble chart representation of correlation matrix
    const chart = new Chart(ctx, {
        type: 'bubble',
        data: {
            datasets: [{
                label: 'Correlation',
                data: data.map((d, i) => ({
                    x: d.x,
                    y: d.y,
                    r: Math.abs(d.v) * 20 + 5
                })),
                backgroundColor: backgroundColors
            }]
        },
        options: {
            ...chartDefaults,
            scales: {
                x: {
                    min: -0.5,
                    max: metrics.length - 0.5,
                    ticks: {
                        callback: (value) => metrics[Math.round(value)] || ''
                    }
                },
                y: {
                    min: -0.5,
                    max: metrics.length - 0.5,
                    ticks: {
                        callback: (value) => metrics[Math.round(value)] || ''
                    }
                }
            },
            plugins: {
                ...chartDefaults.plugins,
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: (context) => {
                            const dataIndex = context.dataIndex;
                            const i = Math.floor(dataIndex / metrics.length);
                            const j = dataIndex % metrics.length;
                            return `${metrics[i]} vs ${metrics[j]}: ${matrix[metrics[i]][metrics[j]].toFixed(2)}`;
                        }
                    }
                }
            }
        }
    });

    setChartInstance(canvasId, chart);
}

// Export for use in other modules
window.ChartCorrelation = {
    initCorrelationCharts,
    renderCorrelationMatrix
};

