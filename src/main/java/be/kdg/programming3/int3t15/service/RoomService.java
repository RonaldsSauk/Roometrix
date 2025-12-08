package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Location;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.User;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Room management
 */
public interface RoomService {

    /**
     * Get all rooms
     */
    List<Room> getAllRooms();

    /**
     * Get room by ID
     */
    Optional<Room> getRoomById(Long id);

    /**
     * Get room by room number
     */
    Optional<Room> getRoomByNumber(String roomNumber);

    /**
     * Get rooms by location
     */
    List<Room> getRoomsByLocation(Long locationId);

    /**
     * Get rooms by floor
     */
    List<Room> getRoomsByFloor(int floor);

    /**
     * Create a new room with location for a user
     */
    Room createRoom(String roomNumber, int floor, int capacity, Location location, User user);

    /**
     * Create a new room with location details for a user
     */
    Room createRoomWithLocation(String roomNumber, int floor, int capacity,
                                 String locationCode, String locationName,
                                 Double lat, Double lon, User user);

    /**
     * Update room
     */
    Room updateRoom(Room room);

    /**
     * Update room details
     */
    Room updateRoom(Long roomId, String roomNumber, int floor, int capacity, Long locationId);

    /**
     * Delete room
     */
    void deleteRoom(Long id);

    /**
     * Check if room number exists
     */
    boolean roomNumberExists(String roomNumber);

    /**
     * Get rooms that have devices belonging to the user
     */
    List<Room> getRoomsWithDevicesByUserId(Long userId);

    /**
     * Get all rooms that have at least one device
     */
    List<Room> getRoomsWithDevices();

    /**
     * Get all rooms belonging to a user
     */
    List<Room> getRoomsByUserId(Long userId);
}

