/**
 * Admin Analytics Charts
 * Chart.js configurations for analytics dashboard
 */

document.addEventListener('DOMContentLoaded', function() {
    // Chart.js global defaults
    Chart.defaults.font.family = '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
    Chart.defaults.color = '#757575';

    // Parse data from HTML data attributes
    const dataElement = document.getElementById('analyticsData');
    if (!dataElement) {
        console.warn('Analytics data element not found');
        return;
    }

    // Helper function to parse JSON array from data attribute
    const parseJsonArray = (str) => {
        if (!str || str === '[]') return [];
        try {
            // Handle Thymeleaf's array format: [item1, item2] -> ["item1", "item2"]
            return JSON.parse(str.replace(/(\w+)/g, '"$1"').replace(/"{2,}/g, '"'));
        } catch (e) {
            // Try direct parse or split by comma
            try {
                return JSON.parse(str);
            } catch (e2) {
                // Remove brackets and split
                const cleaned = str.replace(/[\[\]]/g, '').trim();
                if (!cleaned) return [];
                return cleaned.split(',').map(s => s.trim());
            }
        }
    };

    // Parse numeric arrays
    const parseNumericArray = (str) => {
        if (!str || str === '[]') return [];
        const cleaned = str.replace(/[\[\]]/g, '').trim();
        if (!cleaned) return [];
        return cleaned.split(',').map(s => parseFloat(s.trim()) || 0);
    };

    const analyticsData = {
        userGrowthMonths: parseJsonArray(dataElement.dataset.userGrowthMonths),
        userGrowthCounts: parseNumericArray(dataElement.dataset.userGrowthCounts),
        subGrowthMonths: parseJsonArray(dataElement.dataset.subGrowthMonths),
        subGrowthCounts: parseNumericArray(dataElement.dataset.subGrowthCounts),
        incomeMonths: parseJsonArray(dataElement.dataset.incomeMonths),
        subscriptionIncomePerMonth: parseNumericArray(dataElement.dataset.subscriptionIncome),
        productIncomePerMonth: parseNumericArray(dataElement.dataset.productIncome),
        totalIncomePerMonth: parseNumericArray(dataElement.dataset.totalIncome)
    };

    // Colors
    const colors = {
        blue: 'rgba(33, 150, 243, 1)',
        blueLight: 'rgba(33, 150, 243, 0.2)',
        green: 'rgba(76, 175, 80, 1)',
        greenLight: 'rgba(76, 175, 80, 0.2)',
        orange: 'rgba(255, 152, 0, 1)',
        orangeLight: 'rgba(255, 152, 0, 0.2)',
        purple: 'rgba(156, 39, 176, 1)',
        purpleLight: 'rgba(156, 39, 176, 0.2)',
        red: 'rgba(244, 67, 54, 1)',
        redLight: 'rgba(244, 67, 54, 0.2)'
    };

    // Growth Chart (Users & Subscriptions)
    const growthCtx = document.getElementById('growthChart');
    if (growthCtx) {
        const hasData = analyticsData.userGrowthCounts.length > 0 || analyticsData.subGrowthCounts.length > 0;

        if (!hasData) {
            const container = growthCtx.parentElement;
            container.innerHTML = '<div class="analytics-empty"><div class="analytics-empty-icon">📈</div><div class="analytics-empty-text">No growth data available yet</div></div>';
        } else {
            new Chart(growthCtx, {
                type: 'line',
                data: {
                    labels: analyticsData.userGrowthMonths.length > 0 ? analyticsData.userGrowthMonths : analyticsData.subGrowthMonths,
                    datasets: [
                        {
                            label: 'New Users',
                            data: analyticsData.userGrowthCounts,
                            borderColor: colors.blue,
                            backgroundColor: colors.blueLight,
                            borderWidth: 2,
                            fill: true,
                            tension: 0.4,
                            pointBackgroundColor: colors.blue,
                            pointBorderColor: '#fff',
                            pointBorderWidth: 2,
                            pointRadius: 4
                        },
                        {
                            label: 'New Subscriptions',
                            data: analyticsData.subGrowthCounts,
                            borderColor: colors.green,
                            backgroundColor: colors.greenLight,
                            borderWidth: 2,
                            fill: true,
                            tension: 0.4,
                            pointBackgroundColor: colors.green,
                            pointBorderColor: '#fff',
                            pointBorderWidth: 2,
                            pointRadius: 4
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'top',
                            labels: { usePointStyle: true, padding: 20 }
                        },
                        tooltip: {
                            mode: 'index',
                            intersect: false,
                            backgroundColor: 'rgba(255, 255, 255, 0.95)',
                            titleColor: '#212121',
                            bodyColor: '#757575',
                            borderColor: '#E0E0E0',
                            borderWidth: 1,
                            cornerRadius: 8,
                            padding: 12
                        }
                    },
                    scales: {
                        x: { grid: { display: false } },
                        y: {
                            beginAtZero: true,
                            grid: { color: 'rgba(0, 0, 0, 0.05)' },
                            ticks: { stepSize: 1 }
                        }
                    },
                    interaction: { mode: 'nearest', axis: 'x', intersect: false }
                }
            });
        }
    }

    // Income Chart (Subscriptions, Products, Total)
    const incomeCtx = document.getElementById('incomeChart');
    if (incomeCtx) {
        const hasIncomeData = analyticsData.incomeMonths && analyticsData.incomeMonths.length > 0;

        if (!hasIncomeData) {
            const container = incomeCtx.parentElement;
            container.innerHTML = '<div class="analytics-empty"><div class="analytics-empty-icon">💰</div><div class="analytics-empty-text">No income data available yet</div></div>';
        } else {
            new Chart(incomeCtx, {
                type: 'bar',
                data: {
                    labels: analyticsData.incomeMonths,
                    datasets: [
                        {
                            label: 'Subscription Income',
                            data: analyticsData.subscriptionIncomePerMonth,
                            backgroundColor: colors.greenLight,
                            borderColor: colors.green,
                            borderWidth: 1,
                            borderRadius: 4
                        },
                        {
                            label: 'Product Income',
                            data: analyticsData.productIncomePerMonth,
                            backgroundColor: colors.orangeLight,
                            borderColor: colors.orange,
                            borderWidth: 1,
                            borderRadius: 4
                        },
                        {
                            label: 'Total Income',
                            data: analyticsData.totalIncomePerMonth,
                            type: 'line',
                            borderColor: colors.blue,
                            backgroundColor: 'transparent',
                            borderWidth: 3,
                            tension: 0.4,
                            pointBackgroundColor: colors.blue,
                            pointBorderColor: '#fff',
                            pointBorderWidth: 2,
                            pointRadius: 5
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'top',
                            labels: { usePointStyle: true, padding: 20 }
                        },
                        tooltip: {
                            mode: 'index',
                            intersect: false,
                            backgroundColor: 'rgba(255, 255, 255, 0.95)',
                            titleColor: '#212121',
                            bodyColor: '#757575',
                            borderColor: '#E0E0E0',
                            borderWidth: 1,
                            cornerRadius: 8,
                            padding: 12,
                            callbacks: {
                                label: function(context) {
                                    return context.dataset.label + ': €' + (context.raw || 0).toFixed(2);
                                }
                            }
                        }
                    },
                    scales: {
                        x: { grid: { display: false } },
                        y: {
                            beginAtZero: true,
                            grid: { color: 'rgba(0, 0, 0, 0.05)' },
                            ticks: {
                                callback: function(value) { return '€' + value; }
                            }
                        }
                    },
                    interaction: { mode: 'nearest', axis: 'x', intersect: false }
                }
            });
        }
    }
});

