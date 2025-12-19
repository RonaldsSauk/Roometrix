/**
 * Distribution Charts Module
 * Bar charts showing data distribution
 */

/**
 * Initialize distribution charts with period support
 */
async function initDistributionCharts(deviceId, period = '24h') {
    const { DEFAULT_DEVICE_ID, chartDefaults, chartColors } = window.ChartConfig;
    const { destroyChart, setChartInstance } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    period = period || window.currentPeriod || '24h';

    console.log(`Initializing distribution charts for device ${deviceId} with period ${period}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/distribution?period=${period}`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch distribution data');
            return;
        }

        // Update data points info
        if (typeof updatePeriodDataInfo === 'function') {
            updatePeriodDataInfo(data.dataPoints);
        }

        // Update insights cards
        updateDistributionInsights(data.statistics);

        // Temperature Distribution (Bar Chart)
        if (document.getElementById('temperatureDistChart')) {
            destroyChart('temperatureDistChart');
            const ctx = document.getElementById('temperatureDistChart');
            const chart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.temperatureDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.temperatureDistribution.data,
                        backgroundColor: chartColors.temperature.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false },
                        title: { display: false }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: { display: true, text: 'Frequency' }
                        },
                        x: {
                            title: { display: true, text: 'Temperature (°C)' }
                        }
                    }
                }
            });
            setChartInstance('temperatureDistChart', chart);
        }

        // Humidity Distribution
        if (document.getElementById('humidityDistChart')) {
            destroyChart('humidityDistChart');
            const ctx = document.getElementById('humidityDistChart');
            const chart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.humidityDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.humidityDistribution.data,
                        backgroundColor: chartColors.humidity.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: { display: true, text: 'Frequency' }
                        },
                        x: {
                            title: { display: true, text: 'Humidity (%)' }
                        }
                    }
                }
            });
            setChartInstance('humidityDistChart', chart);
        }

        // CO2 Distribution
        if (document.getElementById('co2DistChart')) {
            destroyChart('co2DistChart');
            const ctx = document.getElementById('co2DistChart');
            const chart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.co2Distribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.co2Distribution.data,
                        backgroundColor: chartColors.co2.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: { display: true, text: 'Frequency' }
                        },
                        x: {
                            title: { display: true, text: 'CO₂ (ppm)' }
                        }
                    }
                }
            });
            setChartInstance('co2DistChart', chart);
        }

        // Noise Distribution
        if (document.getElementById('noiseDistChart')) {
            destroyChart('noiseDistChart');
            const ctx = document.getElementById('noiseDistChart');
            const chart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.noiseDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.noiseDistribution.data,
                        backgroundColor: chartColors.noise.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: { display: true, text: 'Frequency' }
                        },
                        x: {
                            title: { display: true, text: 'Noise (dB)' }
                        }
                    }
                }
            });
            setChartInstance('noiseDistChart', chart);
        }

        // Occupancy Distribution
        if (document.getElementById('occupancyDistChart') && data.occupancyDistribution) {
            destroyChart('occupancyDistChart');
            const ctx = document.getElementById('occupancyDistChart');
            const chart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.occupancyDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.occupancyDistribution.data,
                        backgroundColor: chartColors.occupancy.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: { display: true, text: 'Frequency' }
                        },
                        x: {
                            title: { display: true, text: 'Occupancy (people)' }
                        }
                    }
                }
            });
            setChartInstance('occupancyDistChart', chart);
        }

        // TVOC Distribution
        if (document.getElementById('tvocDistChart') && data.tvocDistribution) {
            destroyChart('tvocDistChart');
            const ctx = document.getElementById('tvocDistChart');
            const chart = new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: data.tvocDistribution.labels,
                    datasets: [{
                        label: 'Frequency',
                        data: data.tvocDistribution.data,
                        backgroundColor: chartColors.tvoc.border,
                        borderRadius: 4
                    }]
                },
                options: {
                    ...chartDefaults,
                    plugins: {
                        ...chartDefaults.plugins,
                        legend: { display: false }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            title: { display: true, text: 'Frequency' }
                        },
                        x: {
                            title: { display: true, text: 'TVOC (ppb)' }
                        }
                    }
                }
            });
            setChartInstance('tvocDistChart', chart);
        }

    } catch (error) {
        console.error('Error initializing distribution charts:', error);
    }
}

/**
 * Update distribution insights cards with real statistics
 */
function updateDistributionInsights(stats) {
    if (!stats) return;

    // Temperature
    if (stats.temperature) {
        updateElement('temp-avg', `${stats.temperature.avg}°C`);
        updateElement('temp-median', `${stats.temperature.median}°C`);
        updateElement('temp-range', `${stats.temperature.min} / ${stats.temperature.max}°C`);
        updateElement('temp-stddev', `${stats.temperature.stdDev}°C`);
    }

    // Humidity
    if (stats.humidity) {
        updateElement('hum-avg', `${stats.humidity.avg}%`);
        updateElement('hum-median', `${stats.humidity.median}%`);
        updateElement('hum-range', `${stats.humidity.min} / ${stats.humidity.max}%`);
        updateElement('hum-stddev', `${stats.humidity.stdDev}%`);
    }

    // CO2
    if (stats.co2) {
        updateElement('co2-avg', `${stats.co2.avg} ppm`);
        updateElement('co2-median', `${stats.co2.median} ppm`);
        updateElement('co2-range', `${stats.co2.min} / ${stats.co2.max} ppm`);
        updateElement('co2-stddev', `${stats.co2.stdDev} ppm`);
    }

    // Noise
    if (stats.noise) {
        updateElement('noise-avg', `${stats.noise.avg} dB`);
        updateElement('noise-median', `${stats.noise.median} dB`);
        updateElement('noise-range', `${stats.noise.min} / ${stats.noise.max} dB`);
        updateElement('noise-stddev', `${stats.noise.stdDev} dB`);
    }

    // Occupancy
    if (stats.occupancy) {
        updateElement('occ-avg', `${stats.occupancy.avg}`);
        updateElement('occ-median', `${stats.occupancy.median}`);
        updateElement('occ-range', `${stats.occupancy.min} / ${stats.occupancy.max}`);
        updateElement('occ-stddev', `${stats.occupancy.stdDev}`);
    }

    // TVOC
    if (stats.tvoc) {
        updateElement('tvoc-avg', `${stats.tvoc.avg} ppb`);
        updateElement('tvoc-median', `${stats.tvoc.median} ppb`);
        updateElement('tvoc-range', `${stats.tvoc.min} / ${stats.tvoc.max} ppb`);
        updateElement('tvoc-stddev', `${stats.tvoc.stdDev} ppb`);
    }
}

function updateElement(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
}

// Export for use in other modules
window.ChartDistribution = {
    initDistributionCharts,
    updateDistributionInsights
};

