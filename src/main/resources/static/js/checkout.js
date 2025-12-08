/**
 * Checkout page JavaScript
 */

/**
 * Toggle shipping form visibility based on address option
 */
function toggleShippingForm() {
    const useCustom = document.getElementById('useCustom').checked;
    const customForm = document.getElementById('customAddressForm');
    customForm.style.display = useCustom ? 'block' : 'none';

    // Toggle required attributes
    const inputs = customForm.querySelectorAll('input[type="text"], input[type="email"], select');
    inputs.forEach(input => {
        if (input.name !== 'addressLine2' && input.name !== 'phone') {
            input.required = useCustom;
        }
    });
}

