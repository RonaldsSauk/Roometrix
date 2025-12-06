/**
 * Cart JavaScript functionality
 * Handles cart operations and floating button
 */

document.addEventListener('DOMContentLoaded', function() {
    updateCartButton();
});

/**
 * Update the floating cart button visibility and count
 */
function updateCartButton() {
    fetch('/pages/cart/count')
        .then(response => response.json())
        .then(data => {
            const btn = document.getElementById('floatingCartBtn');
            const badge = document.getElementById('cartBadge');
            if (btn && badge) {
                if (data.count > 0) {
                    btn.style.display = 'flex';
                    badge.textContent = data.count;
                } else {
                    btn.style.display = 'none';
                }
            }
        })
        .catch(() => {});
}

/**
 * Add a product to the cart
 * @param {number} productId - The product ID to add
 */
function addToCart(productId) {
    fetch('/pages/cart/add', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: `productId=${productId}&quantity=1`
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // Update floating cart button
            const btn = document.getElementById('floatingCartBtn');
            const badge = document.getElementById('cartBadge');
            if (btn && badge) {
                btn.style.display = 'flex';
                badge.textContent = data.cartItemCount;
                btn.classList.add('pulse');
                setTimeout(() => btn.classList.remove('pulse'), 500);
            }

            // Show success toast
            showToast('Added to cart!', 'success');
        } else {
            showToast(data.message || 'Failed to add item', 'error');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showToast('Failed to add item to cart', 'error');
    });
}

/**
 * Update quantity of a cart item
 * @param {number} productId - The product ID
 * @param {number} quantity - The new quantity
 */
function updateQuantity(productId, quantity) {
    fetch('/pages/cart/update', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: `productId=${productId}&quantity=${quantity}`
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            location.reload();
        }
    });
}

/**
 * Remove an item from the cart
 * @param {number} productId - The product ID to remove
 */
function removeItem(productId) {
    fetch('/pages/cart/remove', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: `productId=${productId}`
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            location.reload();
        }
    });
}

/**
 * Remove subscription from cart
 */
function removeSubscription() {
    fetch('/pages/cart/remove-subscription', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'}
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            location.reload();
        }
    });
}

/**
 * Add subscription to cart
 * @param {number} planId - The plan ID to add
 */
function addSubscriptionToCart(planId) {
    fetch('/pages/cart/add-subscription', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: `planId=${planId}`
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // Update floating cart button
            const btn = document.getElementById('floatingCartBtn');
            const badge = document.getElementById('cartBadge');
            if (btn && badge) {
                btn.style.display = 'flex';
                const currentCount = parseInt(badge.textContent) || 0;
                badge.textContent = currentCount + 1;
                btn.classList.add('pulse');
                setTimeout(() => btn.classList.remove('pulse'), 500);
            }

            showToast('Subscription added to cart!', 'success');
        } else {
            showToast(data.message || 'Failed to add subscription', 'error');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showToast('Failed to add subscription to cart', 'error');
    });
}

/**
 * Show a toast notification
 * @param {string} message - The message to display
 * @param {string} type - 'success' or 'error'
 */
function showToast(message, type) {
    const toast = document.createElement('div');
    toast.className = `toast-notification ${type}`;
    toast.innerHTML = `
        <span>${type === 'success' ? '✓' : '✗'}</span>
        <span>${message}</span>
    `;

    document.body.appendChild(toast);

    setTimeout(() => {
        toast.classList.add('hiding');
        setTimeout(() => toast.remove(), 300);
    }, 2000);
}

