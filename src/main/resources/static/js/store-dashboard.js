/**
 * Store Dashboard JavaScript
 * Handles shopping cart functionality for device store
 */

/**
 * Add product to shopping cart
 * @param {number} productId - ID of the product to add
 * @param {number} quantity - Quantity to add (default: 1)
 */
function addToCart(productId, quantity = 1) {
    console.log('Adding product to cart:', productId, 'quantity:', quantity);

    fetch('/pages/cart/add', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: `productId=${productId}&quantity=${quantity}`
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showSuccessNotification('Product added to cart!');
            updateCartBadge(data.cartItemCount);
            animateCartButton();
        } else {
            showErrorNotification(data.message || 'Failed to add product to cart');
        }
    })
    .catch(error => {
        console.error('Error adding to cart:', error);
        showErrorNotification('An error occurred. Please try again.');
    });
}

/**
 * Update cart badge counter
 * @param {number} count - Number of items in cart
 */
function updateCartBadge(count) {
    const badge = document.querySelector('.cart-badge');
    if (badge) {
        badge.textContent = count;
        badge.style.display = count > 0 ? 'flex' : 'none';
    }

    // Also update floating cart button badge
    const floatingBadge = document.querySelector('.floating-cart-badge');
    if (floatingBadge) {
        floatingBadge.textContent = count;
        floatingBadge.style.display = count > 0 ? 'flex' : 'none';
    }
}

/**
 * Animate cart button when item is added
 */
function animateCartButton() {
    const cartBtn = document.querySelector('.floating-cart-btn');
    if (cartBtn) {
        cartBtn.classList.add('cart-bounce');
        setTimeout(() => {
            cartBtn.classList.remove('cart-bounce');
        }, 600);
    }
}

/**
 * Show success notification
 * @param {string} message - Success message to display
 */
function showSuccessNotification(message) {
    showNotification(message, 'success');
}

/**
 * Show error notification
 * @param {string} message - Error message to display
 */
function showErrorNotification(message) {
    showNotification(message, 'error');
}

/**
 * Show toast notification
 * @param {string} message - Message to display
 * @param {string} type - 'success' or 'error'
 */
function showNotification(message, type = 'success') {
    // Remove existing notification
    const existing = document.querySelector('.cart-notification');
    if (existing) {
        existing.remove();
    }

    // Create notification element
    const notification = document.createElement('div');
    notification.className = `cart-notification cart-notification-${type}`;
    notification.innerHTML = `
        <span class="notification-icon">${type === 'success' ? '✓' : '✕'}</span>
        <span class="notification-message">${message}</span>
    `;

    // Add styles if not already present
    if (!document.getElementById('cart-notification-styles')) {
        const styles = document.createElement('style');
        styles.id = 'cart-notification-styles';
        styles.textContent = `
            .cart-notification {
                position: fixed;
                top: 20px;
                right: 20px;
                padding: 12px 20px;
                border-radius: 8px;
                display: flex;
                align-items: center;
                gap: 10px;
                font-weight: 500;
                z-index: 10000;
                animation: slideIn 0.3s ease, fadeOut 0.3s ease 2.7s forwards;
                box-shadow: 0 4px 12px rgba(0,0,0,0.15);
            }
            .cart-notification-success {
                background: #22c55e;
                color: white;
            }
            .cart-notification-error {
                background: #ef4444;
                color: white;
            }
            .notification-icon {
                font-size: 1.2em;
            }
            @keyframes slideIn {
                from { transform: translateX(100%); opacity: 0; }
                to { transform: translateX(0); opacity: 1; }
            }
            @keyframes fadeOut {
                from { opacity: 1; }
                to { opacity: 0; }
            }
            .cart-bounce {
                animation: bounce 0.6s ease;
            }
            @keyframes bounce {
                0%, 100% { transform: scale(1); }
                50% { transform: scale(1.2); }
            }
        `;
        document.head.appendChild(styles);
    }

    document.body.appendChild(notification);

    // Remove after animation
    setTimeout(() => {
        notification.remove();
    }, 3000);
}

