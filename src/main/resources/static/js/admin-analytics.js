/**
 * Admin Analytics Charts
 * Chart.js configurations for dashboard and analytics pages
 */

document.addEventListener('DOMContentLoaded', function() {
    // Chart.js global defaults
    Chart.defaults.font.family = '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif';
    Chart.defaults.color = '#757575';

    // Parse data from HTML data attributes
    const dataElement = document.getElementById('analyticsData');
    if (!dataElement) {
        return;
    }

    // Helper function to parse array from data attribute
    const parseArray = (str) => {
        if (!str || str === '[]') return [];
        const cleaned = str.replace(/[\[\]]/g, '').trim();
        if (!cleaned) return [];
        return cleaned.split(',').map(s => s.trim());
    };

    // Parse numeric arrays
    const parseNumericArray = (str) => {
        if (!str || str === '[]') return [];
        const cleaned = str.replace(/[\[\]]/g, '').trim();
        if (!cleaned) return [];
        return cleaned.split(',').map(s => parseFloat(s.trim()) || 0);
    };

    const analyticsData = {
        // Dashboard data
        incomeMonths: parseArray(dataElement.dataset.incomeMonths),
        subscriptionIncomePerMonth: parseNumericArray(dataElement.dataset.subscriptionIncome),
        productIncomePerMonth: parseNumericArray(dataElement.dataset.productIncome),
        totalIncomePerMonth: parseNumericArray(dataElement.dataset.totalIncome),
        // Analytics page data
        planNames: parseArray(dataElement.dataset.planNames),
        planSubscriberCounts: parseNumericArray(dataElement.dataset.planSubscriberCounts),
        planRevenues: parseNumericArray(dataElement.dataset.planRevenues),
        productNames: parseArray(dataElement.dataset.productNames),
        productSoldCounts: parseNumericArray(dataElement.dataset.productSoldCounts),
        productRevenues: parseNumericArray(dataElement.dataset.productRevenues)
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
        redLight: 'rgba(244, 67, 54, 0.2)',
        teal: 'rgba(0, 150, 136, 1)',
        tealLight: 'rgba(0, 150, 136, 0.2)'
    };

    const chartColors = [colors.blue, colors.green, colors.orange, colors.purple, colors.red, colors.teal];
    const chartColorsLight = [colors.blueLight, colors.greenLight, colors.orangeLight, colors.purpleLight, colors.redLight, colors.tealLight];

    // ============ DASHBOARD: Income Chart ============
    const incomeCtx = document.getElementById('incomeChart');
    if (incomeCtx && analyticsData.incomeMonths.length > 0) {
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
                    legend: { position: 'top', labels: { usePointStyle: true, padding: 15 } },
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
                        ticks: { callback: function(value) { return '€' + value; } }
                    }
                }
            }
        });
    }

    // ============ ANALYTICS: Plan Popularity Chart ============
    const planCtx = document.getElementById('planPopularityChart');
    if (planCtx && analyticsData.planNames.length > 0) {
        new Chart(planCtx, {
            type: 'bar',
            data: {
                labels: analyticsData.planNames,
                datasets: [
                    {
                        label: 'Subscribers',
                        data: analyticsData.planSubscriberCounts,
                        backgroundColor: chartColorsLight.slice(0, analyticsData.planNames.length),
                        borderColor: chartColors.slice(0, analyticsData.planNames.length),
                        borderWidth: 2,
                        borderRadius: 6,
                        yAxisID: 'y'
                    },
                    {
                        label: 'Revenue (€)',
                        data: analyticsData.planRevenues,
                        type: 'line',
                        borderColor: colors.green,
                        backgroundColor: 'transparent',
                        borderWidth: 3,
                        tension: 0.4,
                        pointBackgroundColor: colors.green,
                        pointBorderColor: '#fff',
                        pointBorderWidth: 2,
                        pointRadius: 5,
                        yAxisID: 'y1'
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: 'top', labels: { usePointStyle: true, padding: 15 } },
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
                                if (context.dataset.label === 'Revenue (€)') {
                                    return context.dataset.label + ': €' + (context.raw || 0).toFixed(2);
                                }
                                return context.dataset.label + ': ' + context.raw;
                            }
                        }
                    }
                },
                scales: {
                    x: { grid: { display: false } },
                    y: {
                        type: 'linear', display: true, position: 'left', beginAtZero: true,
                        grid: { color: 'rgba(0, 0, 0, 0.05)' },
                        title: { display: true, text: 'Subscribers' }
                    },
                    y1: {
                        type: 'linear', display: true, position: 'right', beginAtZero: true,
                        grid: { drawOnChartArea: false },
                        title: { display: true, text: 'Revenue (€)' },
                        ticks: { callback: function(value) { return '€' + value; } }
                    }
                }
            }
        });
    }

    // ============ ANALYTICS: Product Popularity Chart ============
    const productCtx = document.getElementById('productPopularityChart');
    if (productCtx && analyticsData.productNames.length > 0) {
        new Chart(productCtx, {
            type: 'bar',
            data: {
                labels: analyticsData.productNames,
                datasets: [
                    {
                        label: 'Units Sold',
                        data: analyticsData.productSoldCounts,
                        backgroundColor: chartColorsLight.slice(0, analyticsData.productNames.length),
                        borderColor: chartColors.slice(0, analyticsData.productNames.length),
                        borderWidth: 2,
                        borderRadius: 6,
                        yAxisID: 'y'
                    },
                    {
                        label: 'Revenue (€)',
                        data: analyticsData.productRevenues,
                        type: 'line',
                        borderColor: colors.orange,
                        backgroundColor: 'transparent',
                        borderWidth: 3,
                        tension: 0.4,
                        pointBackgroundColor: colors.orange,
                        pointBorderColor: '#fff',
                        pointBorderWidth: 2,
                        pointRadius: 5,
                        yAxisID: 'y1'
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { position: 'top', labels: { usePointStyle: true, padding: 15 } },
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
                                if (context.dataset.label === 'Revenue (€)') {
                                    return context.dataset.label + ': €' + (context.raw || 0).toFixed(2);
                                }
                                return context.dataset.label + ': ' + context.raw;
                            }
                        }
                    }
                },
                scales: {
                    x: { grid: { display: false } },
                    y: {
                        type: 'linear', display: true, position: 'left', beginAtZero: true,
                        grid: { color: 'rgba(0, 0, 0, 0.05)' },
                        title: { display: true, text: 'Units Sold' }
                    },
                    y1: {
                        type: 'linear', display: true, position: 'right', beginAtZero: true,
                        grid: { drawOnChartArea: false },
                        title: { display: true, text: 'Revenue (€)' },
                        ticks: { callback: function(value) { return '€' + value; } }
                    }
                }
            }
        });
    }
});
