/**
 * Admin Management - Universal JavaScript
 * Handles CRUD operations and bullet points management for products and subscription plans
 * Used by: admin/products.html, admin/admin-subscription-plans.html
 *
 * Configuration via data attributes:
 * - data-entity-type: 'product' or 'plan'
 * - Automatically adapts to the entity type
 */

(function() {
    'use strict';

    // Configuration - automatically detected from page
    let config = null;
    let currentEntityId = null;

    /**
     * Initialize configuration based on page context
     */
    function initConfig() {
        // Detect if this is products or subscription plans page
        if (document.querySelector('.edit-product-btn')) {
            config = {
                type: 'product',
                editBtnClass: '.edit-product-btn',
                deleteBtnClass: '.delete-product-btn',
                entityIdAttr: 'data-product-id',
                entityTitleAttr: 'data-product-title',
                entityPriceAttr: 'data-product-price',
                entityDescriptionAttr: 'data-product-description',
                entityDiscountAttr: 'data-product-discount',
                entityActiveAttr: 'data-product-active',
                entityBulletPointsAttr: 'data-product-bullet-points',
                editIdField: 'editProductId',
                editTitleField: 'editTitle',
                editPriceField: 'editPrice',
                editDescriptionField: 'editDescription',
                editDiscountField: 'editDiscount',
                editActiveField: 'editActive',
                bulletPointsListId: 'bulletPointsList',
                newBulletPointTextId: 'newBulletPointText',
                deleteFormId: 'deleteProductForm',
                deleteIdField: 'deleteProductId',
                apiAddUrl: '/admin/products/bullet-points/add',
                apiDeleteUrl: '/admin/products/bullet-points/delete',
                entityParam: 'productId'
            };
        } else if (document.querySelector('.edit-plan-btn')) {
            config = {
                type: 'plan',
                editBtnClass: '.edit-plan-btn',
                deleteBtnClass: '.delete-plan-btn',
                entityIdAttr: 'data-plan-id',
                entityTitleAttr: 'data-plan-title',
                entityPriceAttr: 'data-plan-price',
                entityDescriptionAttr: 'data-plan-description',
                entityDiscountAttr: 'data-plan-discount',
                entityActiveAttr: 'data-plan-active',
                entityBulletPointsAttr: 'data-plan-bullet-points',
                editIdField: 'editPlanId',
                editTitleField: 'editTitle',
                editPriceField: 'editPrice',
                editDescriptionField: 'editDescription',
                editDiscountField: 'editDiscount',
                editActiveField: 'editActive',
                bulletPointsListId: 'planBulletPointsList',
                newBulletPointTextId: 'newPlanBulletPointText',
                deleteFormId: 'deletePlanForm',
                deleteIdField: 'deletePlanId',
                apiAddUrl: '/admin/subscription-plans/bullet-points/add',
                apiDeleteUrl: '/admin/subscription-plans/bullet-points/delete',
                entityParam: 'planId'
            };
        }

        return config !== null;
    }

    /**
     * Initialize edit button handlers
     */
    function initEditButtons() {
        document.querySelectorAll(config.editBtnClass).forEach(function(button) {
            button.addEventListener('click', function() {
                const id = this.getAttribute(config.entityIdAttr);
                const title = this.getAttribute(config.entityTitleAttr);
                const price = this.getAttribute(config.entityPriceAttr);
                const description = this.getAttribute(config.entityDescriptionAttr);
                const discount = this.getAttribute(config.entityDiscountAttr);
                const active = this.getAttribute(config.entityActiveAttr) === 'true';
                const bulletPointsData = this.getAttribute(config.entityBulletPointsAttr);

                // Populate modal
                document.getElementById(config.editIdField).value = id;
                document.getElementById(config.editTitleField).value = title;
                document.getElementById(config.editPriceField).value = price;
                document.getElementById(config.editDescriptionField).value = description || '';
                document.getElementById(config.editDiscountField).value = discount || '0';
                document.getElementById(config.editActiveField).checked = active;

                // Store current entity ID
                currentEntityId = id;

                // Load bullet points from data attribute
                loadBulletPoints(bulletPointsData);
            });
        });
    }

    /**
     * Load bullet points from data attribute
     * @param {string} bulletPointsData - Serialized bullet points data
     */
    function loadBulletPoints(bulletPointsData) {
        const bulletPointsList = document.getElementById(config.bulletPointsListId);
        bulletPointsList.innerHTML = '';

        if (bulletPointsData && bulletPointsData.trim() !== '') {
            // Parse bullet points data (format: "id###text|||id###text|||...")
            const bulletPoints = bulletPointsData.split('|||');
            bulletPoints.forEach(function(bpData) {
                if (bpData.trim()) {
                    const parts = bpData.split('###');
                    if (parts.length === 2) {
                        const bpId = parts[0];
                        const bpText = parts[1];
                        addBulletPointToList(bpId, bpText);
                    }
                }
            });
        }
    }

    /**
     * Add bullet point to the display list
     * @param {string} bulletPointId - ID of the bullet point
     * @param {string} text - Text content of the bullet point
     */
    function addBulletPointToList(bulletPointId, text) {
        // Validation to prevent undefined values
        if (!bulletPointId || !text || text === 'undefined') {
            console.warn('Skipping invalid bullet point:', bulletPointId, text);
            return;
        }

        const bulletPointsList = document.getElementById(config.bulletPointsListId);
        const div = document.createElement('div');
        div.className = 'd-flex justify-content-between align-items-center mb-2 p-2 border rounded';
        div.innerHTML = `
            <span>✓ ${text}</span>
            <button type="button" class="btn btn-sm btn-danger" onclick="AdminManagement.deleteBulletPoint(${bulletPointId})">
                <i class="bi bi-trash"></i>
            </button>
        `;
        bulletPointsList.appendChild(div);
    }

    /**
     * Add new bullet point
     * Sends AJAX request to backend and reloads page on success
     */
    function addBulletPoint() {
        const text = document.getElementById(config.newBulletPointTextId).value.trim();
        if (!text) {
            alert('Please enter bullet point text');
            return;
        }
        if (!currentEntityId) {
            alert('No ' + config.type + ' selected');
            return;
        }

        // Send to server
        const form = new FormData();
        form.append(config.entityParam, currentEntityId);
        form.append('text', text);
        form.append('displayOrder', 0);

        fetch(config.apiAddUrl, {
            method: 'POST',
            body: form
        })
        .then(response => {
            if (response.redirected) {
                // Success - reload page to see changes
                window.location.href = response.url;
            } else {
                // Handle error
                alert('Failed to add bullet point');
            }
        })
        .catch(error => {
            console.error('Error adding bullet point:', error);
            alert('Failed to add bullet point');
        });
    }

    /**
     * Delete bullet point
     * Sends AJAX request to backend and reloads page on success
     * @param {number} bulletPointId - ID of the bullet point to delete
     */
    function deleteBulletPoint(bulletPointId) {
        if (!confirm('Delete this bullet point?')) {
            return;
        }

        const form = new FormData();
        form.append('bulletPointId', bulletPointId);

        fetch(config.apiDeleteUrl, {
            method: 'POST',
            body: form
        })
        .then(response => {
            if (response.redirected) {
                // Success - reload page to see changes
                window.location.href = response.url;
            }
        })
        .catch(error => {
            console.error('Error deleting bullet point:', error);
            alert('Failed to delete bullet point');
        });
    }

    /**
     * Initialize delete button handlers
     */
    function initDeleteButtons() {
        document.querySelectorAll(config.deleteBtnClass).forEach(function(button) {
            button.addEventListener('click', function() {
                const id = this.getAttribute(config.entityIdAttr);
                const title = this.getAttribute(config.entityTitleAttr);
                const entityName = config.type === 'product' ? 'product' : 'subscription plan';

                if (confirm('Are you sure you want to delete the ' + entityName + ' "' + title + '"?\n\nThis action cannot be undone.')) {
                    document.getElementById(config.deleteIdField).value = id;
                    document.getElementById(config.deleteFormId).submit();
                }
            });
        });
    }

    /**
     * Initialize on DOM ready
     */
    document.addEventListener('DOMContentLoaded', function() {
        if (!initConfig()) {
            console.warn('Admin Management: Unable to detect entity type (product/plan)');
            return;
        }

        console.log('Admin Management initialized for:', config.type);

        initEditButtons();
        initDeleteButtons();
    });

    // Export public API for onclick handlers
    window.AdminManagement = {
        addBulletPoint: addBulletPoint,
        deleteBulletPoint: deleteBulletPoint
    };

})();

