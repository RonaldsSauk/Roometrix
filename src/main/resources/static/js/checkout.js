/**
 * Checkout page JavaScript
 */

/* -------------------------------------------------
   SHIPPING ADDRESS TOGGLE (UNCHANGED)
------------------------------------------------- */
function toggleShippingForm() {
    const useCustom = document.getElementById('useCustom')?.checked;
    const customForm = document.getElementById('customAddressForm');

    if (!customForm) return;

    customForm.style.display = useCustom ? 'block' : 'none';

    const inputs = customForm.querySelectorAll(
        'input[type="text"], input[type="email"], select'
    );

    inputs.forEach(input => {
        if (input.name !== 'addressLine2' && input.name !== 'phone') {
            input.required = useCustom;
        }
    });
}

/* -------------------------------------------------
   STRIPE INTEGRATION
------------------------------------------------- */

let stripe;
let elements;

/**
 * Map of country names to ISO 2-letter codes
 */
const countryNameToCode = {
    'belgium': 'BE',
    'netherlands': 'NL',
    'germany': 'DE',
    'france': 'FR',
    'united kingdom': 'GB',
    'uk': 'GB',
    'luxembourg': 'LU',
    'austria': 'AT',
    'italy': 'IT',
    'spain': 'ES',
    'portugal': 'PT',
    'ireland': 'IE',
    'poland': 'PL',
    'switzerland': 'CH',
    'sweden': 'SE',
    'denmark': 'DK',
    'norway': 'NO',
    'finland': 'FI'
};

/**
 * Convert country name to ISO code (or return as-is if already a code)
 */
function getCountryCode(country) {
    if (!country) return 'BE';

    // If it's already a 2-letter code, return it
    if (country.length === 2) return country.toUpperCase();

    // Try to find in map
    const code = countryNameToCode[country.toLowerCase()];
    return code || 'BE'; // Default to Belgium if not found
}

/**
 * Initialize Stripe Payment Element
 */
async function initializeStripe() {
    const totalEl = document.getElementById('cart-total-value');

    if (!totalEl) {
        console.error('Stripe init failed: cart total not found');
        return;
    }

    const amount = Number(totalEl.dataset.totalCents);

    if (!amount || amount <= 0) {
        console.error('Stripe init failed: invalid amount');
        return;
    }

    // 1. Create PaymentIntent
    const response = await fetch('/api/payments/stripe/create-payment-intent', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            amount: amount,
            currency: 'eur',
            subscriptionId: null
        })
    });

    const data = await response.json();

    if (!data.clientSecret) {
        console.error('PaymentIntent error', data);
        showError('Unable to initialize payment.');
        return;
    }

    // 2. Initialize Stripe (publishable key)
    stripe = Stripe('pk_test_51Sbp3XCPo46hf88iPEgtu0Dp5DtauSRfyFMxPv8C28Q6QdZO1wmanEGVKEIPXC8mD7xhCjAYroI9AYbKVQdvw6AS002unmolRf');

    // 3. Create elements with appearance and payment method options
    elements = stripe.elements({
        clientSecret: data.clientSecret,
        appearance: {
            theme: 'stripe',
            variables: {
                colorPrimary: '#1a73e8'
            }
        }
    });

    // 4. Mount payment element with payment method configuration
    const paymentElement = elements.create('payment', {
        layout: 'tabs',
        paymentMethodOrder: ['card', 'klarna', 'ideal', 'bancontact'],
        defaultValues: {
            billingDetails: getBillingDetails()
        }
    });
    paymentElement.mount('#payment-element');

    // Enable button once ready
    paymentElement.on('ready', () => {
        document.getElementById('pay-button').disabled = false;
    });

    // Handle payment element errors
    paymentElement.on('change', (event) => {
        if (event.error) {
            showError(event.error.message);
        } else {
            hideError();
        }
    });
}

/**
 * Get billing details from the form for payment methods that require them (like Klarna)
 */
function getBillingDetails() {
    const useProfile = document.getElementById('useProfile')?.checked;

    if (useProfile) {
        // Get from profile data attributes if available
        const profileSection = document.getElementById('profileAddressSection');
        if (profileSection) {
            const firstName = profileSection.dataset.firstName || '';
            const lastName = profileSection.dataset.lastName || '';
            const country = getCountryCode(profileSection.dataset.country);
            return {
                name: `${firstName} ${lastName}`.trim() || undefined,
                email: profileSection.dataset.email || undefined,
                phone: profileSection.dataset.phone || undefined,
                address: {
                    line1: profileSection.dataset.address || undefined,
                    city: profileSection.dataset.city || undefined,
                    postal_code: profileSection.dataset.postalCode || undefined,
                    country: country
                }
            };
        }
    }

    // Get from custom form
    const firstName = document.querySelector('input[name="firstName"]')?.value || '';
    const lastName = document.querySelector('input[name="lastName"]')?.value || '';
    const email = document.querySelector('input[name="email"]')?.value || '';
    const phone = document.querySelector('input[name="phone"]')?.value || '';
    const addressLine1 = document.querySelector('input[name="addressLine1"]')?.value || '';
    const city = document.querySelector('input[name="city"]')?.value || '';
    const postalCode = document.querySelector('input[name="postalCode"]')?.value || '';
    const countryRaw = document.querySelector('select[name="country"]')?.value ||
                       document.querySelector('input[name="country"]')?.value || 'BE';
    const country = getCountryCode(countryRaw);

    return {
        name: `${firstName} ${lastName}`.trim() || undefined,
        email: email || undefined,
        phone: phone || undefined,
        address: {
            line1: addressLine1 || undefined,
            city: city || undefined,
            postal_code: postalCode || undefined,
            country: country
        }
    };
}

/**
 * Hide error message
 */
function hideError() {
    const el = document.getElementById('payment-error');
    if (el) {
        el.style.display = 'none';
    }
}

/**
 * Handle payment confirmation (ONLY place confirmPayment is allowed)
 */
async function handlePayment() {
    if (!stripe || !elements) {
        showError('Payment system not ready.');
        return;
    }

    const payBtn = document.getElementById('pay-button');
    if (payBtn) {
        payBtn.disabled = true;
        payBtn.textContent = 'Processing...';
    }

    // Save shipping details to session before Stripe redirect
    const shippingData = collectShippingData();

    try {
        const saveResponse = await fetch('/api/payments/stripe/save-shipping', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(shippingData)
        });

        if (!saveResponse.ok) {
            showError('Failed to save shipping details. Please try again.');
            resetPayButton();
            return;
        }
    } catch (err) {
        console.error('Failed to save shipping details:', err);
        showError('Failed to save shipping details. Please try again.');
        resetPayButton();
        return;
    }

    // Get billing details for payment methods that require them (Klarna, etc.)
    const billingDetails = getBillingDetailsForPayment();

    const { error } = await stripe.confirmPayment({
        elements,
        confirmParams: {
            return_url: window.location.origin + '/pages/checkout/success',
            payment_method_data: {
                billing_details: billingDetails
            }
        }
    });

    // This code only runs if there's an immediate error (not redirect)
    if (error) {
        if (error.type === 'card_error' || error.type === 'validation_error') {
            showError(error.message);
        } else {
            showError('An unexpected error occurred. Please try again.');
        }
        resetPayButton();
    }
}

/**
 * Get billing details for payment confirmation (required for Klarna, etc.)
 */
function getBillingDetailsForPayment() {
    const useProfile = document.getElementById('useProfile')?.checked;

    let firstName, lastName, email, phone, addressLine1, city, postalCode, countryRaw;

    if (useProfile) {
        // Get from profile data if available
        const profileSection = document.getElementById('profileAddressSection');
        if (profileSection) {
            firstName = profileSection.dataset.firstName || '';
            lastName = profileSection.dataset.lastName || '';
            email = profileSection.dataset.email || '';
            phone = profileSection.dataset.phone || '';
            addressLine1 = profileSection.dataset.address || '';
            city = profileSection.dataset.city || '';
            postalCode = profileSection.dataset.postalCode || '';
            countryRaw = profileSection.dataset.country || 'BE';
        }
    } else {
        // Get from custom form
        firstName = document.querySelector('input[name="firstName"]')?.value || '';
        lastName = document.querySelector('input[name="lastName"]')?.value || '';
        email = document.querySelector('input[name="email"]')?.value || '';
        phone = document.querySelector('input[name="phone"]')?.value || '';
        addressLine1 = document.querySelector('input[name="addressLine1"]')?.value || '';
        city = document.querySelector('input[name="city"]')?.value || '';
        postalCode = document.querySelector('input[name="postalCode"]')?.value || '';
        countryRaw = document.querySelector('select[name="country"]')?.value ||
                     document.querySelector('input[name="country"]')?.value || 'BE';
    }

    const country = getCountryCode(countryRaw);

    return {
        name: `${firstName} ${lastName}`.trim() || undefined,
        email: email || undefined,
        phone: phone || undefined,
        address: {
            line1: addressLine1 || undefined,
            city: city || undefined,
            postal_code: postalCode || undefined,
            country: country
        }
    };
}

/**
 * Reset pay button after error
 */
function resetPayButton() {
    const payBtn = document.getElementById('pay-button');
    if (payBtn) {
        payBtn.disabled = false;
        payBtn.textContent = 'Pay Now';
    }
}

/**
 * Collect shipping data from the checkout form
 */
function collectShippingData() {
    const useProfile = document.getElementById('useProfile')?.checked;

    if (useProfile) {
        return { shippingOption: 'profile' };
    }

    return {
        shippingOption: 'custom',
        firstName: document.querySelector('input[name="firstName"]')?.value || '',
        lastName: document.querySelector('input[name="lastName"]')?.value || '',
        email: document.querySelector('input[name="email"]')?.value || '',
        phone: document.querySelector('input[name="phone"]')?.value || '',
        addressLine1: document.querySelector('input[name="addressLine1"]')?.value || '',
        addressLine2: document.querySelector('input[name="addressLine2"]')?.value || '',
        city: document.querySelector('input[name="city"]')?.value || '',
        postalCode: document.querySelector('input[name="postalCode"]')?.value || '',
        country: document.querySelector('select[name="country"]')?.value || document.querySelector('input[name="country"]')?.value || ''
    };
}

/* -------------------------------------------------
   HELPERS
------------------------------------------------- */

function showError(message) {
    const el = document.getElementById('payment-error');
    if (!el) return;
    el.textContent = message;
    el.style.display = 'block';
}

/* -------------------------------------------------
   INIT ON PAGE LOAD
------------------------------------------------- */

document.addEventListener('DOMContentLoaded', () => {
    const payBtn = document.getElementById('pay-button');

    if (payBtn) {
        payBtn.disabled = true;
        payBtn.addEventListener('click', handlePayment);
    }

    if (document.getElementById('payment-element')) {
        initializeStripe();
    }

    // Check for payment errors in URL (redirect back from failed payment)
    checkForPaymentErrors();
});

/**
 * Check URL parameters for payment errors and display them
 */
function checkForPaymentErrors() {
    const urlParams = new URLSearchParams(window.location.search);
    const error = urlParams.get('error');
    const redirectStatus = urlParams.get('redirect_status');

    if (error) {
        let errorMessage = 'Payment failed. Please try again.';

        switch (error) {
            case 'payment_failed':
                errorMessage = 'Payment was not successful. Please try a different payment method.';
                break;
            case 'payment_not_confirmed':
                errorMessage = 'Payment could not be confirmed. Please try again.';
                break;
            case 'cancelled':
                errorMessage = 'Payment was cancelled.';
                break;
        }

        showError(errorMessage);

        // Clean URL without reloading (remove error params)
        const cleanUrl = window.location.pathname;
        window.history.replaceState({}, document.title, cleanUrl);
    }

    // Handle Stripe redirect_status parameter
    if (redirectStatus && redirectStatus !== 'succeeded') {
        let errorMessage = 'Payment was not successful.';

        if (redirectStatus === 'failed') {
            errorMessage = 'Payment failed. Please try a different payment method or check your payment details.';
        } else if (redirectStatus === 'processing') {
            showInfo('Payment is still processing. You will receive confirmation shortly.');
            return;
        }

        showError(errorMessage);
    }
}

/**
 * Show info message (for processing state)
 */
function showInfo(message) {
    const el = document.getElementById('payment-error');
    if (!el) return;
    el.textContent = message;
    el.style.display = 'block';
    el.style.backgroundColor = '#fef3c7';
    el.style.color = '#92400e';
    el.style.borderColor = '#f59e0b';
}


