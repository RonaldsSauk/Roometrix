/**
 * Chart Configuration Module
 * Contains default settings, colors, and responsive configurations
 */

// Default device ID - can be overridden
const DEFAULT_DEVICE_ID = 101;

/**
 * Get responsive data points configuration based on screen width and period
 */
function getResponsivePoints(period) {
    const width = window.innerWidth;

    // Mobile (<768px)
    if (width < 768) {
        return {
            '24h': 12,  // Every 2 hours
            '7d': 14,   // 2 per day
            '30d': 10   // Every 3 days
        }[period] || 12;
    }
    // Tablet / Wide mobile (768-1199px)
    else if (width < 1200) {
        return {
            '24h': 16,  // Every 1.5 hours
            '7d': 21,   // 3 per day
            '30d': 15   // Every 2 days
        }[period] || 16;
    }
    // Desktop (>=1200px)
    else {
        return {
            '24h': 24,  // Every hour
            '7d': 28,   // 4 per day
            '30d': 30   // Every day
        }[period] || 24;
    }
}

// Chart.js default configuration - clean style without dots
const chartDefaults = {
    responsive: true,
    maintainAspectRatio: false,
    spanGaps: true, // Connect lines across null values
    animation: {
        duration: 1500,
        easing: 'easeInOutQuart',
        x: {
            type: 'number',
            easing: 'easeOutQuart',
            duration: 1500,
            from: NaN, // the point is initially not drawn
            delay(ctx) {
                if (ctx.type !== 'data' || ctx.xStarted) return 0;
                ctx.xStarted = true;
                return ctx.index * 50;
            }
        },
        y: {
            type: 'number',
            easing: 'easeOutQuart',
            duration: 1000,
            from: (ctx) => {
                if (ctx.type === 'data') {
                    return ctx.chart.scales.y.getPixelForValue(ctx.chart.scales.y.min);
                }
            },
            delay(ctx) {
                if (ctx.type !== 'data' || ctx.yStarted) return 0;
                ctx.yStarted = true;
                return ctx.index * 50;
            }
        }
    },
    transitions: {
        active: {
            animation: {
                duration: 300
            }
        },
        show: {
            animations: {
                x: { from: 0 },
                y: { from: 0 }
            }
        },
        hide: {
            animations: {
                x: { to: 0 },
                y: { to: 0 }
            }
        }
    },
    plugins: {
        legend: {
            display: true,
            position: 'top',
            labels: {
                usePointStyle: true,
                padding: 15,
                font: {
                    size: 12
                }
            }
        },
        tooltip: {
            mode: 'index',
            intersect: false,
            backgroundColor: 'rgba(0, 0, 0, 0.8)',
            titleColor: '#fff',
            bodyColor: '#fff',
            borderColor: 'rgba(255, 255, 255, 0.1)',
            borderWidth: 1,
            padding: 12,
            displayColors: true,
            filter: function(tooltipItem) {
                // Hide tooltip for null values
                return tooltipItem.raw !== null;
            },
            callbacks: {
                title: function(tooltipItems) {
                    return tooltipItems[0].label;
                }
            }
        }
    },
    scales: {
        x: {
            display: true,
            grid: {
                display: false
            },
            ticks: {
                maxRotation: 45,
                minRotation: 0,
                autoSkip: true,
                maxTicksLimit: 12,
                font: {
                    size: 11
                }
            }
        },
        y: {
            display: true,
            beginAtZero: false,
            grid: {
                color: 'rgba(0, 0, 0, 0.05)'
            },
            ticks: {
                font: {
                    size: 11
                }
            }
        }
    },
    interaction: {
        mode: 'nearest',
        axis: 'x',
        intersect: false
    },
    elements: {
        point: {
            radius: 0,          // No dots by default
            hoverRadius: 6,     // Show dot on hover
            hitRadius: 10       // Larger hit area for tooltip
        },
        line: {
            tension: 0.4,       // Smooth curves
            borderWidth: 2.5,
            fill: true
        }
    }
};

// Color palette for charts
const chartColors = {
    temperature: { border: '#1565C0', background: 'rgba(21, 101, 192, 0.1)' },
    humidity: { border: '#2E7D32', background: 'rgba(46, 125, 50, 0.1)' },
    co2: { border: '#F57C00', background: 'rgba(245, 124, 0, 0.1)' },
    noise: { border: '#C62828', background: 'rgba(198, 40, 40, 0.1)' },
    tvoc: { border: '#7B1FA2', background: 'rgba(123, 31, 162, 0.1)' },
    occupancy: { border: '#6A1B9A', background: 'rgba(106, 27, 154, 0.1)' }
};

// Export for use in other modules
window.ChartConfig = {
    DEFAULT_DEVICE_ID,
    getResponsivePoints,
    chartDefaults,
    chartColors
};

