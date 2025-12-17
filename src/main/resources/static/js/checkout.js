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

    // 3. Create elements
    elements = stripe.elements({
        clientSecret: data.clientSecret,
        appearance: { theme: 'stripe' }
    });

    // 4. Mount payment element
    const paymentElement = elements.create('payment');
    paymentElement.mount('#payment-element');

    // Enable button once ready
    document.getElementById('pay-button').disabled = false;
}

/**
 * Handle payment confirmation (ONLY place confirmPayment is allowed)
 */
async function handlePayment() {
    if (!stripe || !elements) {
        showError('Payment system not ready.');
        return;
    }

    const { error } = await stripe.confirmPayment({
        elements,
        confirmParams: {
            return_url: window.location.origin + '/pages/checkout/success'
        }
    });

    if (error) {
        showError(error.message);
    }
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
});


