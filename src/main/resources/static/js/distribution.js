/**
 * Distribution Analysis Page JavaScript
 * Handlers for room selection on the distribution dashboard
 */

function onRoomSelected(roomId) {
    console.log('Room selected for distribution:', roomId);
    showRoomLoading(false);
    // Distribution charts will be updated here when room-specific data is implemented
}

function onAllRoomsSelected() {
    console.log('All rooms selected for distribution');
    showRoomLoading(false);
    // Distribution charts will show aggregated data for all rooms
}

