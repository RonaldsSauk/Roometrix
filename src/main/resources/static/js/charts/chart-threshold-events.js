/**
 * Threshold Events Charts Module
 * Bar chart for threshold exceedance events
 */

/**
 * Initialize threshold exceedance events bar chart
 */
async function initThresholdEventsChart(deviceId, period = '24h') {
    const { DEFAULT_DEVICE_ID, chartColors } = window.ChartConfig;
    const { destroyChart, startLoopAnimation, setChartInstance } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    console.log(`Initializing threshold events chart for device ${deviceId} with period ${period}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/threshold-events?period=${period}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch threshold events data');
            return;
        }

        const ctx = document.getElementById('thresholdEventsChart');
        if (!ctx) return;

        destroyChart('thresholdEventsChart');

        const barColors = [
            chartColors.temperature.border,
            chartColors.humidity.border,
            chartColors.co2.border,
            chartColors.noise.border,
            chartColors.occupancy.border
        ];

        const chart = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: data.labels,
                datasets: [{
                    label: 'Exceedance Events',
                    data: data.data,
                    backgroundColor: barColors,
                    borderColor: barColors,
                    borderWidth: 1,
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: {
                    duration: 1000,
                    easing: 'easeOutQuart',
                    delay: (context) => context.dataIndex * 100
                },
                plugins: {
                    legend: {
                        display: false
                    },
                    tooltip: {
                        callbacks: {
                            title: (items) => items[0].label,
                            label: (context) => {
                                const metric = context.label.toLowerCase();
                                const threshold = data.thresholds[metric] || '';
                                return [
                                    `Events: ${context.raw}`,
                                    `Threshold: ${threshold}`,
                                    `Total readings: ${data.totalReadings}`
                                ];
                            }
                        }
                    }
                },
                scales: {
                    x: {
                        grid: { display: false }
                    },
                    y: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: 'Number of Exceedances'
                        },
                        grid: {
                            color: 'rgba(0, 0, 0, 0.05)'
                        }
                    }
                }
            }
        });

        setChartInstance('thresholdEventsChart', chart);

        // Start animation after delay
        setTimeout(() => {
            startLoopAnimation(chart);
        }, 1500);

    } catch (error) {
        console.error('Error initializing threshold events chart:', error);
    }
}

/**
 * Update threshold events chart with new data
 */
function updateThresholdEventsChart(data) {
    const { chartColors } = window.ChartConfig;
    const { destroyChart, setChartInstance } = window.ChartUtils;

    const ctx = document.getElementById('thresholdEventsChart');
    if (!ctx) return;

    destroyChart('thresholdEventsChart');

    const barColors = [
        chartColors.temperature.border,
        chartColors.humidity.border,
        chartColors.co2.border,
        chartColors.noise.border,
        chartColors.occupancy.border
    ];

    const chart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: data.labels,
            datasets: [{
                label: 'Exceedance Events',
                data: data.data,
                backgroundColor: barColors,
                borderColor: barColors,
                borderWidth: 1,
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            animation: {
                duration: 1000,
                easing: 'easeOutQuart',
                delay: (context) => context.dataIndex * 100
            },
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    callbacks: {
                        title: (items) => items[0].label,
                        label: (context) => {
                            const metric = context.label.toLowerCase();
                            const threshold = data.thresholds[metric] || '';
                            return [
                                `Events: ${context.raw}`,
                                `Threshold: ${threshold}`,
                                `Total readings: ${data.totalReadings}`
                            ];
                        }
                    }
                }
            },
            scales: {
                x: {
                    grid: { display: false }
                },
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: 'Number of Exceedances'
                    },
                    grid: {
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                }
            }
        }
    });

    setChartInstance('thresholdEventsChart', chart);
}

// Export for use in other modules
window.ChartThresholdEvents = {
    initThresholdEventsChart,
    updateThresholdEventsChart
};

