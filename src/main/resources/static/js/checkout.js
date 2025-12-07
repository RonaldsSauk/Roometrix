/**
 * Checkout page JavaScript
 */

/**
 * Toggle shipping form visibility based on address option
 */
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

/* -----------------------------------------------------
   STRIPE PAYMENT INTEGRATION
----------------------------------------------------- */

let stripe;
let elements;

/**
 * Initialize Stripe Payment Element
 */
async function initializeStripe() {
    // Get cart amount from HTML (Thymeleaf provides this)
    const totalElement = document.querySelector("#cart-total-value");

    if (!totalElement) {
        console.error("ERROR: #cart-total-value not found — Stripe cannot initialize.");
        return;
    }

    // Convert to cents
    const amountInCents = Number(totalElement.dataset.totalCents);

    if (!amountInCents || amountInCents <= 0) {
        console.error("ERROR: Invalid cart total — Stripe cannot initialize.");
        return;
    }

    // 1. Ask backend to create PaymentIntent
    const response = await fetch("/api/payments/stripe/create-payment-intent", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            subscriptionId: null,
            amount: amountInCents,
            currency: "eur"
        })
    });

    const data = await response.json();

    if (!data.clientSecret) {
        console.error("Stripe PaymentIntent error:", data);
        document.getElementById("payment-error").innerText =
            "Unable to initialize payment. Please try again.";
        document.getElementById("payment-error").style.display = "block";
        return;
    }

    // 2. Initialize Stripe.js with your publishable key
    stripe = Stripe("pk_test_51Sbp3XCPo46hf88iPEgtu0Dp5DtauSRfyFMxPv8C28Q6QdZO1wmanEGVKEIPXC8mD7xhCjAYroI9AYbKVQdvw6AS002unmolRf");

    // 3. Build elements
    elements = stripe.elements({
        clientSecret: data.clientSecret
    });

    // 4. Mount payment UI
    const paymentElement = elements.create("payment");
    paymentElement.mount("#payment-element");
}

/**
 * Handle payment confirmation
 */
async function handlePayment() {
    const { error } = await stripe.confirmPayment({
        elements,
        confirmParams: {
            return_url: window.location.origin + "/pages/realtime-panel/"

        }
    });

    if (error) {
        document.getElementById("payment-error").innerText = error.message;
        document.getElementById("payment-error").style.display = "block";
    }
}

/* -----------------------------------------------------
   PAGE INITIALIZATION
----------------------------------------------------- */

document.addEventListener("DOMContentLoaded", () => {
    // Initialize Stripe payment area
    if (document.getElementById("payment-element")) {
        initializeStripe();
    }

    // Pay button handler
    const payButton = document.getElementById("pay-button");
    if (payButton) {
        payButton.addEventListener("click", handlePayment);
    }
});


