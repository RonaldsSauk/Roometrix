/**
 * Room Selector Component JavaScript
 */

let userRooms = [];
let currentRoomId = null;

// Initialize room selector
document.addEventListener('DOMContentLoaded', function() {
    loadUserRooms();
});

// Load user's rooms
function loadUserRooms() {
    fetch('/api/user/rooms')
        .then(response => response.json())
        .then(data => {
            if (data.success && data.rooms) {
                userRooms = data.rooms;
                populateRoomSelector(data.rooms);
            } else {
                showNoRoomsMessage();
            }
        })
        .catch(error => {
            console.error('Error loading rooms:', error);
            showNoRoomsMessage();
        });
}

// Populate the room selector dropdown
function populateRoomSelector(rooms) {
    const selector = document.getElementById('roomSelector');
    if (!selector) return;

    selector.innerHTML = '';

    if (rooms.length === 0) {
        selector.innerHTML = '<option value="">No rooms with devices</option>';
        return;
    }

    // Check if "All Rooms" option should be hidden (set by page-specific JS)
    const hideAllRooms = window.hideAllRoomsOption === true;

    // Add "All Rooms" option if there are multiple rooms and not disabled
    if (rooms.length > 1 && !hideAllRooms) {
        const allOption = document.createElement('option');
        allOption.value = 'all';
        allOption.textContent = '📊 All Rooms (Overview)';
        selector.appendChild(allOption);
    }

    // Add individual rooms
    rooms.forEach(room => {
        const option = document.createElement('option');
        option.value = room.id;
        const locationText = room.locationName ? ` - ${room.locationName}` : '';
        option.textContent = `${room.roomNumber}${locationText}`;
        option.dataset.floor = room.floor;
        option.dataset.capacity = room.capacity;
        option.dataset.deviceCount = room.deviceCount;
        selector.appendChild(option);
    });

    // Select first room by default (or 'all' if available and not hidden)
    if (rooms.length > 0) {
        const defaultValue = (rooms.length > 1 && !hideAllRooms) ? 'all' : rooms[0].id;
        selector.value = defaultValue;
        onRoomChange(defaultValue);
    }
}

// Show no rooms message
function showNoRoomsMessage() {
    const selector = document.getElementById('roomSelector');
    if (selector) {
        selector.innerHTML = '<option value="">No rooms available</option>';
    }
    const roomInfo = document.getElementById('roomInfo');
    if (roomInfo) {
        roomInfo.style.display = 'none';
    }
}

// Handle room selection change
async function onRoomChange(roomId) {
    currentRoomId = roomId;
    window.currentRoomId = roomId;

    if (roomId === 'all') {
        // Show overview for all rooms
        const roomInfo = document.getElementById('roomInfo');
        if (roomInfo) {
            roomInfo.style.display = 'none';
        }
        if (typeof onAllRoomsSelected === 'function') {
            showRoomLoading(true);
            try {
                await onAllRoomsSelected();
            } finally {
                showRoomLoading(false);
            }
        }
    } else if (roomId) {
        // Update room info display
        updateRoomInfo(roomId);

        // Trigger data refresh - this function should be defined in each dashboard page
        if (typeof onRoomSelected === 'function') {
            showRoomLoading(true);
            try {
                await onRoomSelected(roomId);
            } finally {
                showRoomLoading(false);
            }
        }
    }
}

// Update room info display
function updateRoomInfo(roomId) {
    const room = userRooms.find(r => r.id == roomId);
    if (room) {
        const roomInfo = document.getElementById('roomInfo');
        if (roomInfo) {
            roomInfo.style.display = 'flex';
        }

        const deviceCount = document.getElementById('roomDeviceCount');
        if (deviceCount) {
            deviceCount.querySelector('span').textContent =
                `${room.deviceCount} device${room.deviceCount !== 1 ? 's' : ''}`;
        }

        const roomFloor = document.getElementById('roomFloor');
        if (roomFloor) {
            roomFloor.querySelector('span').textContent = `Floor ${room.floor}`;
        }

        const roomCapacity = document.getElementById('roomCapacity');
        if (roomCapacity) {
            roomCapacity.querySelector('span').textContent = `Capacity: ${room.capacity}`;
        }
    }
}

// Show/hide loading indicator
function showRoomLoading(show) {
    const loading = document.getElementById('roomLoading');
    if (loading) {
        loading.classList.toggle('active', show);
    }
}

// Get current room's device IDs
function getCurrentRoomDeviceIds() {
    if (currentRoomId === 'all') {
        return userRooms.flatMap(r => r.deviceIds || []);
    }
    const room = userRooms.find(r => r.id == currentRoomId);
    return room ? (room.deviceIds || []) : [];
}

/**
 * Select the first room (skipping "All Rooms" option)
 * Used by pages that don't support "All Rooms" view
 */
function selectFirstRoom() {
    if (userRooms.length > 0) {
        const firstRoom = userRooms[0];
        const selector = document.getElementById('roomSelector');
        if (selector) {
            selector.value = firstRoom.id;
        }
        onRoomChange(firstRoom.id);
    }
}
