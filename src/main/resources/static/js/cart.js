/**
 * Cart operations - Shopping Cart functionality
 */

function removeUpgrade() {
    fetch('/api/cart/remove-upgrade', {
        method: 'DELETE'
    })
    .then(response => response.json())
    .then(data => {
        location.reload();
    })
    .catch(error => {
        console.error('Error:', error);
        location.reload();
    });
}

function removeSubscription() {
    fetch('/api/cart/remove-subscription', {
        method: 'DELETE'
    })
    .then(response => response.json())
    .then(data => {
        location.reload();
    })
    .catch(error => {
        console.error('Error:', error);
        location.reload();
    });
}

function updateQuantity(productId, quantity) {
    fetch('/api/cart/update', {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ productId: productId, quantity: quantity })
    })
    .then(response => response.json())
    .then(data => {
        location.reload();
    })
    .catch(error => console.error('Error:', error));
}

function removeItem(productId) {
    fetch('/api/cart/remove/' + productId, {
        method: 'DELETE'
    })
    .then(response => response.json())
    .then(data => {
        location.reload();
    })
    .catch(error => console.error('Error:', error));
}

function clearCart() {
    fetch('/api/cart/clear', {
        method: 'DELETE'
    })
    .then(response => response.json())
    .then(data => {
        location.reload();
    })
    .catch(error => console.error('Error:', error));
}

