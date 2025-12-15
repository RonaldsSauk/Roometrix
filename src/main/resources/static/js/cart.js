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
