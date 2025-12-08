/**
 * Admin Products - Product management functionality
 */

document.addEventListener('DOMContentLoaded', function() {

    // Edit product buttons - add click event listeners
    document.querySelectorAll('.edit-product-btn').forEach(function(button) {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-product-id');
            const title = this.getAttribute('data-product-title');
            const price = this.getAttribute('data-product-price');
            const description = this.getAttribute('data-product-description');
            const discount = this.getAttribute('data-product-discount');
            const active = this.getAttribute('data-product-active') === 'true';

            // Populate modal
            document.getElementById('editProductId').value = id;
            document.getElementById('editTitle').value = title;
            document.getElementById('editPrice').value = price;
            document.getElementById('editDescription').value = description || '';
            document.getElementById('editDiscount').value = discount || '0';
            document.getElementById('editActive').checked = active;
        });
    });

    // Delete product buttons - add click event listeners
    document.querySelectorAll('.delete-product-btn').forEach(function(button) {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-product-id');
            const title = this.getAttribute('data-product-title');

            if (confirm('Are you sure you want to delete the product "' + title + '"?\n\nThis action cannot be undone.')) {
                document.getElementById('deleteProductId').value = id;
                document.getElementById('deleteProductForm').submit();
            }
        });
    });

});

