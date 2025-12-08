/**
 * Device Management JavaScript - Roometrix
 * Handles tab switching, modals, and device validation
 */

// ===========================================
// TAB SWITCHING
// ===========================================
function switchTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content-section').forEach(tab => {
        tab.classList.remove('active');
    });
    document.querySelectorAll('.management-tab').forEach(btn => {
        btn.classList.remove('active');
    });

    // Show selected tab
    document.getElementById(tabName + '-tab').classList.add('active');
    event.target.classList.add('active');
}

// ===========================================
// MODAL FUNCTIONS
// ===========================================
function openModal(modalId) {
    document.getElementById(modalId).classList.add('show');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
}

// ===========================================
// DEVICE MODALS
// ===========================================
function openAddDeviceModal() {
    // Reset form
    const form = document.getElementById('addDeviceForm');
    if (form) form.reset();

    const messageDiv = document.getElementById('validationMessage');
    if (messageDiv) messageDiv.style.display = 'none';

    openModal('addDeviceModal');
}

function openEditDeviceModal(btn) {
    const data = btn.dataset;
    document.getElementById('editDeviceId').value = data.deviceId;
    document.getElementById('editDeviceSerial').value = data.serialNumber;
    if (data.roomId) {
        document.getElementById('editDeviceRoom').value = data.roomId;
    }
    openModal('editDeviceModal');
}

// ===========================================
// ROOM MODALS
// ===========================================
function openAddRoomModal() {
    // Reset form
    const form = document.querySelector('#addRoomModal form');
    if (form) form.reset();

    openModal('addRoomModal');
}

function openEditRoomModal(btn) {
    const data = btn.dataset;
    document.getElementById('editRoomId').value = data.roomId;
    document.getElementById('editRoomNumber').value = data.roomNumber;
    document.getElementById('editRoomFloor').value = data.floor;
    document.getElementById('editRoomCapacity').value = data.capacity;
    if (data.locationId) {
        document.getElementById('editRoomLocation').value = data.locationId;
    }
    openModal('editRoomModal');
}

// ===========================================
// LOCATION MODALS
// ===========================================
function openAddLocationModal() {
    // Reset form
    const form = document.querySelector('#addLocationModal form');
    if (form) form.reset();

    openModal('addLocationModal');
}

function openEditLocationModal(btn) {
    const data = btn.dataset;
    document.getElementById('editLocationId').value = data.locationId;
    document.getElementById('editLocationCode').value = data.locationCode;
    document.getElementById('editLocationName').value = data.locationName;
    document.getElementById('editLocationLat').value = data.lat || '';
    document.getElementById('editLocationLon').value = data.lon || '';
    openModal('editLocationModal');
}

// ===========================================
// MODAL EVENT HANDLERS
// ===========================================

// Close modal when clicking outside
document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('.modal-custom-overlay').forEach(modal => {
        modal.addEventListener('click', function(e) {
            if (e.target === this) {
                this.classList.remove('show');
            }
        });
    });
});

// Close modal with Escape key
document.addEventListener('keydown', function(e) {
    if (e.key === 'Escape') {
        document.querySelectorAll('.modal-custom-overlay.show').forEach(modal => {
            modal.classList.remove('show');
        });
    }
});

// ===========================================
// DEVICE VALIDATION
// ===========================================
let validationTimeout;

function validateDeviceInputs() {
    const deviceIdInput = document.getElementById('addDeviceId');
    const serialNumberInput = document.getElementById('addSerialNumber');
    const messageDiv = document.getElementById('validationMessage');
    const submitBtn = document.querySelector('#addDeviceForm .btn-submit');

    if (!deviceIdInput || !serialNumberInput || !messageDiv || !submitBtn) {
        return;
    }

    const deviceId = deviceIdInput.value;
    const serialNumber = serialNumberInput.value;

    // Clear previous timeout
    clearTimeout(validationTimeout);

    // Reset state
    messageDiv.style.display = 'none';
    submitBtn.disabled = false;

    // Only validate if both fields have values
    if (deviceId.length >= 1 && serialNumber.length >= 12) {
        messageDiv.innerHTML = '<span style="color: #6c757d;">⏳ Validating...</span>';
        messageDiv.style.display = 'block';

        // Debounce the API call
        validationTimeout = setTimeout(() => {
            fetch(`/pages/api/validate-device?deviceId=${encodeURIComponent(deviceId)}&serialNumber=${encodeURIComponent(serialNumber)}`)
                .then(response => response.json())
                .then(data => {
                    if (data.valid) {
                        messageDiv.innerHTML = '<span style="color: #28a745;">✅ Device ID and Serial Number match!</span>';
                        submitBtn.disabled = false;
                    } else {
                        messageDiv.innerHTML = '<span style="color: #dc3545;">❌ Invalid combination. Please check your device documentation.</span>';
                        submitBtn.disabled = true;
                    }
                    messageDiv.style.display = 'block';
                })
                .catch(error => {
                    console.error('Validation error:', error);
                    messageDiv.style.display = 'none';
                    submitBtn.disabled = false;
                });
        }, 500);
    }
}

// ===========================================
// CONFIRMATION DIALOGS
// ===========================================
// DELETE CONFIRMATION
// ===========================================
function confirmDelete(message) {
    return confirm(message || 'Are you sure you want to delete this item?');
}

// ===========================================
// MOBILE CARD TOGGLE
// ===========================================
function toggleMobileCardDetails(headerElement) {
    const card = headerElement.closest('.mobile-card');
    if (card) {
        card.classList.toggle('expanded');
    }
}

// Export for external use
window.DeviceManagement = {
    switchTab,
    openModal,
    closeModal,
    openAddDeviceModal,
    openEditDeviceModal,
    openAddRoomModal,
    openEditRoomModal,
    openAddLocationModal,
    openEditLocationModal,
    validateDeviceInputs,
    confirmDelete,
    toggleMobileCardDetails
};

// Make toggleMobileCardDetails available globally
window.toggleMobileCardDetails = toggleMobileCardDetails;

