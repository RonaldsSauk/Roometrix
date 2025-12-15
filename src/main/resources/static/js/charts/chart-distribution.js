/**
 * Distribution Charts Module
 * Bar charts showing data distribution
 */

/**
 * Initialize distribution placeholder charts
 */
async function initDistributionCharts(deviceId) {
    const { DEFAULT_DEVICE_ID, chartDefaults, chartColors } = window.ChartConfig;
    const { destroyChart, setChartInstance } = window.ChartUtils;

    deviceId = deviceId || DEFAULT_DEVICE_ID;
    console.log(`Initializing distribution charts for device ${deviceId}`);

    try {
        const response = await fetch(`/api/sensor-data/${deviceId}/distribution`);
        const data = await response.json();

        if (!data.success) {
            console.error('Failed to fetch distribution data');
            return;
        }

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
                        legend: { display: false }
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
                    }
                }
            });
            setChartInstance('noiseDistChart', chart);
        }

    } catch (error) {
        console.error('Error initializing distribution charts:', error);
    }
}

// Export for use in other modules
window.ChartDistribution = {
    initDistributionCharts
};

