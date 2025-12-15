/**
 * Combined Metrics Charts Module
 * Multi-line chart combining all metrics
 */

/**
 * Initialize combined metrics chart (multi-line chart)
 */
async function initCombinedMetricsChart(deviceId, period = '24h') {
    const { DEFAULT_DEVICE_ID, getResponsivePoints, chartDefaults, chartColors } = window.ChartConfig;
    const { createLineChart } = window.ChartUtils;
    const { updateStatisticsCardsFromData } = window.ChartStatistics;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    const points = getResponsivePoints(period);
    console.log(`Initializing combined metrics chart for device ${deviceId} with period ${period} (${points} points)`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/time-series?period=${period}&metric=all&points=${points}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch combined metrics data');
            return;
        }

        if (document.getElementById('combinedMetricsChart')) {
            const chartDatasets = [
                {
                    label: 'Temperature (°C)',
                    data: data.datasets.temperature,
                    borderColor: chartColors.temperature.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y'
                },
                {
                    label: 'Humidity (%)',
                    data: data.datasets.humidity,
                    borderColor: chartColors.humidity.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y'
                },
                {
                    label: 'CO₂ (ppm)',
                    data: data.datasets.co2,
                    borderColor: chartColors.co2.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y1'
                },
                {
                    label: 'Noise (dB)',
                    data: data.datasets.noise,
                    borderColor: chartColors.noise.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y'
                },
                {
                    label: 'TVOC (ppb)',
                    data: data.datasets.tvoc,
                    borderColor: chartColors.tvoc.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y1'
                },
                {
                    label: 'Occupancy',
                    data: data.datasets.occupancy,
                    borderColor: chartColors.occupancy.border,
                    backgroundColor: 'transparent',
                    fill: false,
                    yAxisID: 'y1'
                }
            ];

            createLineChart('combinedMetricsChart', data.labels, chartDatasets, {
                plugins: {
                    ...chartDefaults.plugins,
                    legend: {
                        display: false // We use custom legend
                    }
                },
                scales: {
                    x: chartDefaults.scales.x,
                    y: {
                        type: 'linear',
                        display: true,
                        position: 'left',
                        title: {
                            display: true,
                            text: 'Temp / Humidity / Noise'
                        },
                        grid: {
                            color: 'rgba(0, 0, 0, 0.05)'
                        }
                    },
                    y1: {
                        type: 'linear',
                        display: true,
                        position: 'right',
                        title: {
                            display: true,
                            text: 'CO₂ / Occupancy'
                        },
                        grid: {
                            drawOnChartArea: false
                        }
                    }
                }
            });
        }

        // Update statistics cards if present - calculate from raw data
        updateStatisticsCardsFromData(data.datasets);

        // Also load threshold events chart
        if (window.ChartThresholdEvents) {
            await window.ChartThresholdEvents.initThresholdEventsChart(deviceId, period);
        }

    } catch (error) {
        console.error('Error initializing combined metrics chart:', error);
    }
}

/**
 * Update combined metrics chart with new data
 */
function updateCombinedMetricsWithData(data) {
    const { chartDefaults, chartColors } = window.ChartConfig;
    const { destroyChart, createLineChart } = window.ChartUtils;
    const { updateStatisticsCardsFromData } = window.ChartStatistics;

    const labels = data.labels;
    const datasets = data.datasets;

    if (document.getElementById('combinedMetricsChart')) {
        destroyChart('combinedMetricsChart');

        const chartDatasets = [
            {
                label: 'Temperature (°C)',
                data: datasets.temperature,
                borderColor: chartColors.temperature.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y'
            },
            {
                label: 'Humidity (%)',
                data: datasets.humidity,
                borderColor: chartColors.humidity.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y'
            },
            {
                label: 'CO₂ (ppm)',
                data: datasets.co2,
                borderColor: chartColors.co2.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y1'
            },
            {
                label: 'Noise (dB)',
                data: datasets.noise,
                borderColor: chartColors.noise.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y'
            },
            {
                label: 'Occupancy',
                data: datasets.occupancy,
                borderColor: chartColors.occupancy.border,
                backgroundColor: 'transparent',
                fill: false,
                yAxisID: 'y1'
            }
        ];

        createLineChart('combinedMetricsChart', labels, chartDatasets, {
            plugins: {
                ...chartDefaults.plugins,
                legend: {
                    display: false
                }
            },
            scales: {
                x: chartDefaults.scales.x,
                y: {
                    type: 'linear',
                    display: true,
                    position: 'left',
                    title: {
                        display: true,
                        text: 'Temp / Humidity / Noise'
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                y1: {
                    type: 'linear',
                    display: true,
                    position: 'right',
                    title: {
                        display: true,
                        text: 'CO₂ / Occupancy'
                    },
                    grid: {
                        drawOnChartArea: false
                    }
                }
            }
        });

        // Update statistics cards if present
        updateStatisticsCardsFromData(datasets);
    }
}

// Export for use in other modules
window.ChartCombinedMetrics = {
    initCombinedMetricsChart,
    updateCombinedMetricsWithData
};

