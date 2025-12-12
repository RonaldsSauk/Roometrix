/**
 * Active Alerts JavaScript - Roometrix
 * Handles loading, filtering, and managing alerts
 */

document.addEventListener('DOMContentLoaded', function() {
    let allAlerts = [];
    let currentFilter = 'all';

    // Filter tab click handlers
    document.querySelectorAll('.filter-tab').forEach(tab => {
        tab.addEventListener('click', function() {
            document.querySelectorAll('.filter-tab').forEach(t => t.classList.remove('active'));
            this.classList.add('active');
            currentFilter = this.dataset.filter;

            if (currentFilter === 'history') {
                loadAlertHistory();
            } else {
                renderAlerts(filterAlerts(allAlerts, currentFilter));
            }
        });
    });

    // Load alerts on page load
    loadActiveAlerts();

    function loadActiveAlerts() {
        fetch('/api/alerts/active')
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    allAlerts = data.alerts;
                    updateCounts(data.counts);
                    renderAlerts(filterAlerts(allAlerts, currentFilter));
                } else {
                    showNoAlerts('Unable to load alerts');
                }
            })
            .catch(error => {
                console.error('Error loading alerts:', error);
                showNoAlerts('Error loading alerts. Please try again.');
            });
    }

    function loadAlertHistory() {
        document.getElementById('alerts-container').innerHTML = `
            <div class="alerts-loading">
                <div class="spinner-border text-primary" role="status"></div>
                <p class="mt-2">Loading alert history...</p>
            </div>
        `;

        fetch('/api/alerts/history?hours=24')
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    renderAlerts(data.alerts, true);
                } else {
                    showNoAlerts('Unable to load alert history');
                }
            })
            .catch(error => {
                console.error('Error loading history:', error);
                showNoAlerts('Error loading alert history');
            });
    }

    function updateCounts(counts) {
        document.getElementById('critical-count').textContent = counts.critical || 0;
        document.getElementById('warning-count').textContent = counts.warning || 0;
        document.getElementById('info-count').textContent = counts.info || 0;
    }

    function filterAlerts(alerts, filter) {
        if (filter === 'all' || filter === 'history') return alerts;
        return alerts.filter(a => a.severity === filter);
    }

    function renderAlerts(alerts, showResolved = false) {
        const container = document.getElementById('alerts-container');

        if (!alerts || alerts.length === 0) {
            showNoAlerts(showResolved ? 'No alerts in the last 24 hours' : 'No active alerts - All systems operating normally! ✅');
            return;
        }

        // Group alerts by severity
        const critical = alerts.filter(a => a.severity === 'critical' && !a.resolved);
        const warning = alerts.filter(a => a.severity === 'warning' && !a.resolved);
        const info = alerts.filter(a => a.severity === 'info' && !a.resolved);
        const resolved = alerts.filter(a => a.resolved);

        let html = '';

        if (critical.length > 0) {
            html += `<div class="mb-4"><h4 class="mb-3">🔴 Critical Alerts (${critical.length})</h4>`;
            html += critical.map(a => renderAlertCard(a)).join('');
            html += '</div>';
        }

        if (warning.length > 0) {
            html += `<div class="mb-4"><h4 class="mb-3">⚠️ Warning Alerts (${warning.length})</h4>`;
            html += warning.map(a => renderAlertCard(a)).join('');
            html += '</div>';
        }

        if (info.length > 0) {
            html += `<div class="mb-4"><h4 class="mb-3">ℹ️ Informational Alerts (${info.length})</h4>`;
            html += info.map(a => renderAlertCard(a)).join('');
            html += '</div>';
        }

        if (showResolved && resolved.length > 0) {
            html += `<div class="mb-4"><h4 class="mb-3">✅ Resolved Alerts (${resolved.length})</h4>`;
            html += resolved.map(a => renderAlertCard(a, true)).join('');
            html += '</div>';
        }

        if (html === '') {
            showNoAlerts('No alerts match the current filter');
            return;
        }

        container.innerHTML = html;

        // Add click handlers for resolve buttons
        container.querySelectorAll('.resolve-alert-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                resolveAlert(this.dataset.alertId);
            });
        });
    }

    function renderAlertCard(alert, isResolved = false) {
        const cardClass = isResolved ? 'resolved' : alert.severity;
        return `
            <div class="alert-card ${cardClass}" data-alert-id="${alert.id}">
                <div class="alert-card-header">
                    <div>
                        <span class="severity-badge ${alert.severity}">${alert.severity}</span>
                        <span class="alert-card-title ms-2">${escapeHtml(alert.displayName)}</span>
                    </div>
                    <div class="alert-card-time">${escapeHtml(alert.timeAgo)}</div>
                </div>
                <div class="alert-card-room">📍 Room ${escapeHtml(alert.roomNumber)} (Floor ${alert.roomFloor})</div>
                <div class="alert-card-body">${escapeHtml(alert.message)}</div>
                <div class="alert-card-footer">
                    ${!isResolved ? `
                        <button class="alert-action-btn primary resolve-alert-btn" data-alert-id="${alert.id}">
                            ✓ Resolve
                        </button>
                    ` : `
                        <span class="text-success">✓ Resolved</span>
                    `}
                </div>
            </div>
        `;
    }

    function resolveAlert(alertId) {
        fetch(`/api/alerts/${alertId}/resolve`, { method: 'POST' })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    // Refresh alerts
                    loadActiveAlerts();
                } else {
                    alert('Failed to resolve alert: ' + (data.message || 'Unknown error'));
                }
            })
            .catch(error => {
                console.error('Error resolving alert:', error);
                alert('Error resolving alert');
            });
    }

    function showNoAlerts(message) {
        document.getElementById('alerts-container').innerHTML = `
            <div class="no-alerts-message">
                <i>🔔</i>
                <h5>${escapeHtml(message)}</h5>
            </div>
        `;
    }

    function escapeHtml(text) {
        if (!text) return '';
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    // Auto-refresh every 30 seconds
    setInterval(() => {
        if (currentFilter !== 'history') {
            loadActiveAlerts();
        }
    }, 30000);
});

