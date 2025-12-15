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
    let draggedItem = null;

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
                apiReorderUrl: '/admin/products/bullet-points/reorder',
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
                entityAccessOccupancyAttr: 'data-plan-access-occupancy',
                entityAccessAnalyticsAttr: 'data-plan-access-analytics',
                entityAccessForecastAttr: 'data-plan-access-forecast',
                entityAccessTrendsAttr: 'data-plan-access-trends',
                entityAccessCorrelationAttr: 'data-plan-access-correlation',
                entityAccessDistributionAttr: 'data-plan-access-distribution',
                entityAccessAlertsAttr: 'data-plan-access-alerts',
                editIdField: 'editPlanId',
                editTitleField: 'editTitle',
                editPriceField: 'editPrice',
                editDescriptionField: 'editDescription',
                editDiscountField: 'editDiscount',
                editActiveField: 'editActive',
                editAccessOccupancyField: 'editAccessOccupancy',
                editAccessAnalyticsField: 'editAccessAnalytics',
                editAccessForecastField: 'editAccessForecast',
                editAccessTrendsField: 'editAccessTrends',
                editAccessCorrelationField: 'editAccessCorrelation',
                editAccessDistributionField: 'editAccessDistribution',
                editAccessAlertsField: 'editAccessAlerts',
                bulletPointsListId: 'planBulletPointsList',
                newBulletPointTextId: 'newPlanBulletPointText',
                deleteFormId: 'deletePlanForm',
                deleteIdField: 'deletePlanId',
                apiAddUrl: '/admin/subscription-plans/bullet-points/add',
                apiDeleteUrl: '/admin/subscription-plans/bullet-points/delete',
                apiReorderUrl: '/admin/subscription-plans/bullet-points/reorder',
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

                // Populate feature access checkboxes (for subscription plans)
                if (config.editAccessOccupancyField) {
                    const accessOccupancy = this.getAttribute(config.entityAccessOccupancyAttr) === 'true';
                    const accessAnalytics = this.getAttribute(config.entityAccessAnalyticsAttr) === 'true';
                    const accessForecast = this.getAttribute(config.entityAccessForecastAttr) === 'true';
                    const accessTrends = this.getAttribute(config.entityAccessTrendsAttr) === 'true';
                    const accessCorrelation = this.getAttribute(config.entityAccessCorrelationAttr) === 'true';
                    const accessDistribution = this.getAttribute(config.entityAccessDistributionAttr) === 'true';
                    const accessAlerts = this.getAttribute(config.entityAccessAlertsAttr) === 'true';

                    const setCheckbox = (id, value) => {
                        const el = document.getElementById(id);
                        if (el) el.checked = value;
                    };

                    setCheckbox(config.editAccessOccupancyField, accessOccupancy);
                    setCheckbox(config.editAccessAnalyticsField, accessAnalytics);
                    setCheckbox(config.editAccessForecastField, accessForecast);
                    setCheckbox(config.editAccessTrendsField, accessTrends);
                    setCheckbox(config.editAccessCorrelationField, accessCorrelation);
                    setCheckbox(config.editAccessDistributionField, accessDistribution);
                    setCheckbox(config.editAccessAlertsField, accessAlerts);
                }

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
        div.className = 'd-flex justify-content-between align-items-center mb-2 p-2 border rounded bullet-point-item';
        div.setAttribute('draggable', 'true');
        div.setAttribute('data-bullet-id', bulletPointId);
        div.innerHTML = `
            <div class="d-flex align-items-center flex-grow-1">
                <span class="drag-handle me-2" style="cursor: grab; color: #6c757d;">☰</span>
                <span>✓ ${text}</span>
            </div>
            <button type="button" class="btn btn-sm btn-danger ms-2" onclick="AdminManagement.deleteBulletPoint(${bulletPointId})">
                <i class="bi bi-trash"></i>
            </button>
        `;

        // Add drag event listeners
        div.addEventListener('dragstart', handleDragStart);
        div.addEventListener('dragend', handleDragEnd);
        div.addEventListener('dragover', handleDragOver);
        div.addEventListener('drop', handleDrop);
        div.addEventListener('dragenter', handleDragEnter);
        div.addEventListener('dragleave', handleDragLeave);

        bulletPointsList.appendChild(div);
    }

    /**
     * Drag and Drop handlers
     */
    function handleDragStart(e) {
        draggedItem = this;
        this.classList.add('dragging');
        e.dataTransfer.effectAllowed = 'move';
        e.dataTransfer.setData('text/plain', this.getAttribute('data-bullet-id'));
    }

    function handleDragEnd(e) {
        this.classList.remove('dragging');
        document.querySelectorAll('.bullet-point-item').forEach(item => {
            item.classList.remove('drag-over');
        });
        draggedItem = null;

        // Save new order
        saveNewOrder();
    }

    function handleDragOver(e) {
        e.preventDefault();
        e.dataTransfer.dropEffect = 'move';
    }

    function handleDragEnter(e) {
        e.preventDefault();
        if (this !== draggedItem) {
            this.classList.add('drag-over');
        }
    }

    function handleDragLeave(e) {
        this.classList.remove('drag-over');
    }

    function handleDrop(e) {
        e.preventDefault();
        if (this !== draggedItem) {
            const bulletPointsList = document.getElementById(config.bulletPointsListId);
            const items = [...bulletPointsList.querySelectorAll('.bullet-point-item')];
            const draggedIndex = items.indexOf(draggedItem);
            const dropIndex = items.indexOf(this);

            if (draggedIndex < dropIndex) {
                this.parentNode.insertBefore(draggedItem, this.nextSibling);
            } else {
                this.parentNode.insertBefore(draggedItem, this);
            }
        }
        this.classList.remove('drag-over');
    }

    /**
     * Save new bullet point order to server
     */
    function saveNewOrder() {
        const bulletPointsList = document.getElementById(config.bulletPointsListId);
        const items = bulletPointsList.querySelectorAll('.bullet-point-item');

        const orderedItems = [];
        items.forEach((item, index) => {
            orderedItems.push({
                id: item.getAttribute('data-bullet-id'),
                order: index
            });
        });

        fetch(config.apiReorderUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ items: orderedItems })
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                console.log('Order saved successfully');
            } else {
                console.error('Failed to save order:', data.message);
                alert('Failed to save order. Please try again.');
            }
        })
        .catch(error => {
            console.error('Error saving order:', error);
        });
    }

    /**
     * Add new bullet point
     * Sends AJAX request to backend and updates UI without page reload
     */
    function addBulletPoint() {
        const textInput = document.getElementById(config.newBulletPointTextId);
        const text = textInput.value.trim();
        if (!text) {
            alert('Please enter bullet point text');
            return;
        }
        if (!currentEntityId) {
            alert('No ' + config.type + ' selected');
            return;
        }

        // Get current bullet points count to set display order
        const bulletPointsList = document.getElementById(config.bulletPointsListId);
        const currentCount = bulletPointsList.querySelectorAll('.bullet-point-item').length;

        // Send to server as JSON
        fetch(config.apiAddUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                entityId: currentEntityId,
                text: text,
                displayOrder: currentCount
            })
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                // Add bullet point to list without page reload
                addBulletPointToList(data.bulletPointId, text);
                // Clear input
                textInput.value = '';
                // Update data attribute on edit button for future opens
                updateEditButtonDataAttribute(currentEntityId, data.bulletPointId, text);
                console.log('Bullet point added successfully');
            } else {
                alert('Failed to add bullet point: ' + (data.message || 'Unknown error'));
            }
        })
        .catch(error => {
            console.error('Error adding bullet point:', error);
            alert('Failed to add bullet point');
        });
    }

    /**
     * Delete bullet point
     * Sends AJAX request to backend and updates UI without page reload
     * @param {number} bulletPointId - ID of the bullet point to delete
     */
    function deleteBulletPoint(bulletPointId) {
        if (!confirm('Delete this bullet point?')) {
            return;
        }

        fetch(config.apiDeleteUrl, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ bulletPointId: bulletPointId })
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                // Remove bullet point from list without page reload
                const bulletPointElement = document.querySelector(`[data-bullet-id="${bulletPointId}"]`);
                if (bulletPointElement) {
                    bulletPointElement.remove();
                }
                // Update data attribute on edit button
                removeFromEditButtonDataAttribute(currentEntityId, bulletPointId);
                console.log('Bullet point deleted successfully');
            } else {
                alert('Failed to delete bullet point: ' + (data.message || 'Unknown error'));
            }
        })
        .catch(error => {
            console.error('Error deleting bullet point:', error);
            alert('Failed to delete bullet point');
        });
    }

    /**
     * Update edit button data attribute after adding bullet point
     */
    function updateEditButtonDataAttribute(entityId, bulletPointId, text) {
        const editBtn = document.querySelector(`[${config.entityIdAttr}="${entityId}"]`);
        if (editBtn) {
            let currentData = editBtn.getAttribute(config.entityBulletPointsAttr) || '';
            if (currentData) {
                currentData += '|||';
            }
            currentData += bulletPointId + '###' + text;
            editBtn.setAttribute(config.entityBulletPointsAttr, currentData);
        }
    }

    /**
     * Remove from edit button data attribute after deleting bullet point
     */
    function removeFromEditButtonDataAttribute(entityId, bulletPointId) {
        const editBtn = document.querySelector(`[${config.entityIdAttr}="${entityId}"]`);
        if (editBtn) {
            let currentData = editBtn.getAttribute(config.entityBulletPointsAttr) || '';
            if (currentData) {
                const parts = currentData.split('|||');
                const filtered = parts.filter(part => !part.startsWith(bulletPointId + '###'));
                editBtn.setAttribute(config.entityBulletPointsAttr, filtered.join('|||'));
            }
        }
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

