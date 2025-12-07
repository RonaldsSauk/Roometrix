package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.repository.DeviceRepository;
import be.kdg.programming3.int3t15.repository.RoomRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of DeviceService
 */
@Service
@Slf4j
@Transactional
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;
    private final SerialNumberService serialNumberService;

    public DeviceServiceImpl(DeviceRepository deviceRepository,
                             RoomRepository roomRepository,
                             SerialNumberService serialNumberService) {
        this.deviceRepository = deviceRepository;
        this.roomRepository = roomRepository;
        this.serialNumberService = serialNumberService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getAllDevices() {
        return deviceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Device> getDeviceById(Long id) {
        return deviceRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Device> getDeviceBySerialNumber(String serialNumber) {
        return deviceRepository.findBySerialNumber(serialNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesByRoom(Long roomId) {
        return deviceRepository.findByRoomId(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesBySubscription(Long subscriptionId) {
        return deviceRepository.findBySubscriptionId(subscriptionId);
    }

    @Override
    public Device createDevice(String serialNumber, String deviceType, Room room) {
        log.info("Creating new device with serial number: {}", serialNumber);

        // Validate serial number format
        if (!serialNumberService.isValidSerialNumberFormat(serialNumber)) {
            throw new IllegalArgumentException("Invalid serial number format. Expected format: RM-XXXXXX-YYYY");
        }

        if (deviceRepository.findBySerialNumber(serialNumber).isPresent()) {
            throw new IllegalArgumentException("Device with serial number " + serialNumber + " already exists");
        }

        Device device = new Device(serialNumber, deviceType, room);
        return deviceRepository.save(device);
    }

    @Override
    public Device registerDevice(String deviceId, String serialNumber, Long roomId) {
        log.info("Registering device: deviceId={}, serialNumber={}, roomId={}", deviceId, serialNumber, roomId);

        // Validate device ID format (must be 1-999999)
        int deviceIdNum;
        try {
            deviceIdNum = Integer.parseInt(deviceId);
            if (deviceIdNum < 1 || deviceIdNum > 999999) {
                throw new IllegalArgumentException("Device ID must be between 1 and 999999");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Device ID must be a number between 1 and 999999");
        }

        // Validate that serial number matches device ID
        if (!serialNumberService.validateSerialNumber(deviceIdNum, serialNumber)) {
            throw new IllegalArgumentException("Serial number does not match the device ID. Please check your device documentation.");
        }

        if (deviceRepository.findBySerialNumber(serialNumber).isPresent()) {
            throw new IllegalArgumentException("Device with serial number " + serialNumber + " already exists");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + roomId));

        Device device = new Device();
        device.setSerialNumber(serialNumber);
        device.setDeviceType("Roometrix Sensor"); // Default type
        device.setRoom(room);
        device.setStatus("offline");

        return deviceRepository.save(device);
    }

    @Override
    public Device updateDevice(Device device) {
        log.info("Updating device: {}", device.getId());
        return deviceRepository.save(device);
    }

    @Override
    public void deleteDevice(Long id) {
        log.info("Deleting device: {}", id);
        deviceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean serialNumberExists(String serialNumber) {
        return deviceRepository.findBySerialNumber(serialNumber).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean validateDeviceCredentials(String deviceId, String serialNumber) {
        try {
            int deviceIdNum = Integer.parseInt(deviceId);
            return serialNumberService.validateSerialNumber(deviceIdNum, serialNumber);
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

