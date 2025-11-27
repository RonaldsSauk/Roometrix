/**
 * Admin Analytics - Charts
 * Charts for sales analytics, revenue trends, subscriptions distribution, etc.
 */

// Revenue Trend Chart
const revenueTrendCtx = document.getElementById('revenueTrendChart').getContext('2d');
new Chart(revenueTrendCtx, {
    type: 'line',
    data: {
        labels: ['June', 'July', 'August', 'September', 'October', 'November'],
        datasets: [{
            label: 'Revenue (€)',
            data: [1800, 1950, 2100, 2250, 2180, 2340],
            borderColor: '#2196F3',
            backgroundColor: 'rgba(33, 150, 243, 0.1)',
            tension: 0.4,
            fill: true
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: true,
        plugins: {
            legend: {
                display: false
            }
        },
        scales: {
            y: {
                beginAtZero: true,
                ticks: {
                    callback: function(value) {
                        return '€' + value;
                    }
                }
            }
        }
    }
});

// Subscription Distribution Chart
const subscriptionDistCtx = document.getElementById('subscriptionDistributionChart').getContext('2d');
new Chart(subscriptionDistCtx, {
    type: 'doughnut',
    data: {
        labels: ['Basic', 'Professional', 'Enterprise', 'Free'],
        datasets: [{
            data: [45, 62, 28, 21],
            backgroundColor: [
                '#64B5F6',
                '#4CAF50',
                '#FF9800',
                '#BDBDBD'
            ]
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: true,
        plugins: {
            legend: {
                position: 'bottom'
            }
        }
    }
});

// User Growth Chart
const userGrowthCtx = document.getElementById('userGrowthChart').getContext('2d');
new Chart(userGrowthCtx, {
    type: 'bar',
    data: {
        labels: ['June', 'July', 'August', 'September', 'October', 'November'],
        datasets: [{
            label: 'New Users',
            data: [12, 19, 15, 22, 18, 25],
            backgroundColor: '#4CAF50'
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: true,
        scales: {
            y: {
                beginAtZero: true
            }
        }
    }
});

// Top Products Chart
const topProductsCtx = document.getElementById('topProductsChart').getContext('2d');
new Chart(topProductsCtx, {
    type: 'horizontalBar',
    data: {
        labels: ['Smart Sensor Pro', 'Climate Controller', 'Security Package', 'Starter Kit', 'Premium Bundle'],
        datasets: [{
            label: 'Units Sold',
            data: [45, 38, 32, 28, 22],
            backgroundColor: '#FF9800'
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: true,
        indexAxis: 'y',
        scales: {
            x: {
                beginAtZero: true
            }
        }
    }
});

