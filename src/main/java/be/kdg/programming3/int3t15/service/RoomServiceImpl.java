package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Location;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.LocationRepository;
import be.kdg.programming3.int3t15.repository.RoomRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of RoomService
 */
@Service
@Slf4j
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final LocationRepository locationRepository;

    public RoomServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository) {
        this.roomRepository = roomRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Room> getRoomById(Long id) {
        return roomRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getRoomsByLocation(Long locationId) {
        return roomRepository.findByLocationId(locationId);
    }

    @Override
    public Room createRoom(String roomNumber, int floor, int capacity, Location location, User user) {
        log.info("Creating new room: {} for user: {}", roomNumber, user.getId());

        Room room = new Room();
        room.setRoomNumber(roomNumber);
        room.setFloor(floor);
        room.setCapacity(capacity);
        room.setLocation(location);
        room.setUser(user);

        return roomRepository.save(room);
    }

    @Override
    public Room updateRoom(Long roomId, String roomNumber, int floor, int capacity, Long locationId) {
        log.info("Updating room: {}", roomId);

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + roomId));

        // Check if room number is changing and if new number already exists
        if (!room.getRoomNumber().equals(roomNumber) && roomRepository.existsByRoomNumber(roomNumber)) {
            throw new IllegalArgumentException("Room with number " + roomNumber + " already exists");
        }

        room.setRoomNumber(roomNumber);
        room.setFloor(floor);
        room.setCapacity(capacity);

        if (locationId != null) {
            Location location = locationRepository.findById(locationId)
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + locationId));
            room.setLocation(location);
        }

        return roomRepository.save(room);
    }

    @Override
    public void deleteRoom(Long id) {
        log.info("Deleting room: {}", id);
        roomRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getRoomsWithDevicesByUserId(Long userId) {
        return roomRepository.findRoomsWithDevicesByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getRoomsWithDevices() {
        return roomRepository.findRoomsWithDevices();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getRoomsByUserId(Long userId) {
        return roomRepository.findByUserId(userId);
    }
}

