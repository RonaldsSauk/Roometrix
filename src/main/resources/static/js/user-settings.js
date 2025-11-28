/**
 * User Settings Page JavaScript
 * Handles billing payment method toggles and device management
 */

// ============================================================================
// BILLING PAYMENT METHOD TOGGLE
// ============================================================================

/**
 * Toggle visibility of payment method fields based on selected payment method
 */
function toggleBillingPaymentFields() {
    const paymentMethod = document.getElementById('paymentMethodSelectSettings').value;
    const cardFields = document.getElementById('cardFieldsSettings');
    const paypalFields = document.getElementById('paypalFieldsSettings');
    const bancontactFields = document.getElementById('bancontactFieldsSettings');

    // Hide all fields first
    cardFields.style.display = 'none';
    paypalFields.style.display = 'none';
    bancontactFields.style.display = 'none';

    // Show relevant fields based on selection
    if (paymentMethod === 'CARD') {
        cardFields.style.display = 'block';
    } else if (paymentMethod === 'PAYPAL') {
        paypalFields.style.display = 'block';
    } else if (paymentMethod === 'BANCONTACT') {
        bancontactFields.style.display = 'block';
    }
}

// Show payment fields on page load if method is already selected
document.addEventListener('DOMContentLoaded', function() {
    toggleBillingPaymentFields();
});

// ============================================================================
// DEVICE MANAGEMENT
// ============================================================================

/**
 * View device details
 * @param {string} deviceId - The ID of the device to view
 */
function viewDevice(deviceId) {
    alert('Viewing device: ' + deviceId + '\nThis will redirect to device details page.');
    // TODO: Implement navigation to device details
    // window.location.href = '/pages/device-details?id=' + deviceId;
}

/**
 * Remove a device after confirmation
 * @param {string} deviceId - The ID of the device to remove
 */
function removeDevice(deviceId) {
    if (confirm('Are you sure you want to remove this device?\nDevice ID: ' + deviceId)) {
        alert('Device removed successfully');
        // TODO: Implement actual device removal via AJAX/API
        /*
        fetch('/api/devices/' + deviceId, {
            method: 'DELETE'
        }).then(response => {
            if (response.ok) {
                location.reload();
            }
        });
        */
    }
}

/**
 * Add a new device from the modal form
 */
function addDevice() {
    const deviceName = document.getElementById('deviceName').value;
    const deviceLocation = document.getElementById('deviceLocation').value;

    if (deviceName && deviceLocation) {
        alert('Device added successfully!\nName: ' + deviceName + '\nLocation: ' + deviceLocation);
        // Close modal
        const modal = bootstrap.Modal.getInstance(document.getElementById('addDeviceModal'));
        modal.hide();
        // TODO: Implement actual device addition via AJAX/API
        /*
        fetch('/api/devices', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                name: deviceName,
                location: deviceLocation
            })
        }).then(response => {
            if (response.ok) {
                location.reload();
            }
        });
        */
    } else {
        alert('Please fill in all required fields');
    }
}

