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
