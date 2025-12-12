package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Device;
import be.kdg.programming3.int3t15.domain.Plan;
import be.kdg.programming3.int3t15.domain.Room;
import be.kdg.programming3.int3t15.domain.SensorData;
import be.kdg.programming3.int3t15.domain.Subscription;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.domain.Enums.SubscriptionStatus;
import be.kdg.programming3.int3t15.exception.DeviceRegistrationException;
import be.kdg.programming3.int3t15.exception.ResourceNotFoundException;
import be.kdg.programming3.int3t15.exception.ValidationException;
import be.kdg.programming3.int3t15.repository.DeviceRepository;
import be.kdg.programming3.int3t15.repository.PlanRepository;
import be.kdg.programming3.int3t15.repository.RoomRepository;
import be.kdg.programming3.int3t15.repository.SensorDataRepository;
import be.kdg.programming3.int3t15.repository.SubscriptionRepository;
import be.kdg.programming3.int3t15.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final PlanRepository planRepository;
    private final SensorDataRepository sensorDataRepository;

    public DeviceServiceImpl(DeviceRepository deviceRepository,
                             RoomRepository roomRepository,
                             SerialNumberService serialNumberService,
                             SubscriptionRepository subscriptionRepository,
                             UserRepository userRepository,
                             PlanRepository planRepository,
                             SensorDataRepository sensorDataRepository) {
        this.deviceRepository = deviceRepository;
        this.roomRepository = roomRepository;
        this.serialNumberService = serialNumberService;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.sensorDataRepository = sensorDataRepository;
    }

    /**
     * Get or create a subscription for a user.
     * If user has no subscription, creates a FREE subscription.
     */
    @Override
    public Subscription getOrCreateSubscriptionForUser(User user) {
        Optional<Subscription> existingSubscription = subscriptionRepository.findFirstByUserIdOrderByEndDateDesc(user.getId());

        if (existingSubscription.isPresent()) {
            return existingSubscription.get();
        }

        // Create FREE subscription for the user
        log.info("Creating FREE subscription for user {}", user.getId());

        // Find FREE plan (try different possible names)
        Plan freePlan = planRepository.findByName("FREE")
                .or(() -> planRepository.findByName("Free"))
                .or(() -> planRepository.findByName("Freemium"))
                .or(() -> planRepository.findByName("Basic"))
                .orElseGet(() -> {
                    // If no free plan exists, get the first/cheapest plan
                    List<Plan> plans = planRepository.findAllByOrderByPriceAsc();
                    if (!plans.isEmpty()) {
                        return plans.getFirst();
                    }
                    throw new IllegalStateException("No plans available in the system");
                });

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(freePlan);
        subscription.setPlanCode(freePlan.getName().toUpperCase());
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusYears(100)); // Freemium doesn't expire
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setBillingCycle("NONE");

        Subscription saved = subscriptionRepository.save(subscription);
        log.info("Created FREE subscription {} for user {}", saved.getId(), user.getId());

        return saved;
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
            throw new DeviceRegistrationException(serialNumber, null,
                    DeviceRegistrationException.RegistrationFailureReason.INVALID_SERIAL_NUMBER);
        }

        if (deviceRepository.findBySerialNumber(serialNumber).isPresent()) {
            throw new DeviceRegistrationException(serialNumber, null,
                    DeviceRegistrationException.RegistrationFailureReason.ALREADY_REGISTERED);
        }

        // Extract device ID from serial number
        int deviceId = serialNumberService.extractDeviceId(serialNumber);

        // Check if device with this ID already exists
        if (deviceRepository.findById((long) deviceId).isPresent()) {
            throw new DeviceRegistrationException(serialNumber, (long) deviceId,
                    DeviceRegistrationException.RegistrationFailureReason.ALREADY_REGISTERED);
        }

        Device device = new Device(serialNumber, deviceType, room);
        device.setId((long) deviceId);
        return deviceRepository.save(device);
    }

    @Override
    public Device createDeviceForUser(String serialNumber, String deviceType, Room room, Long userId) {
        log.info("Creating new device with serial number: {} for user: {}", serialNumber, userId);

        // Validate serial number format
        if (!serialNumberService.isValidSerialNumberFormat(serialNumber)) {
            throw new DeviceRegistrationException(serialNumber, null,
                    DeviceRegistrationException.RegistrationFailureReason.INVALID_SERIAL_NUMBER);
        }

        if (deviceRepository.findBySerialNumber(serialNumber).isPresent()) {
            throw new DeviceRegistrationException(serialNumber, null,
                    DeviceRegistrationException.RegistrationFailureReason.ALREADY_REGISTERED);
        }


        // Extract device ID from serial number
        int deviceId = serialNumberService.extractDeviceId(serialNumber);

        // Check if device with this ID already exists
        if (deviceRepository.findById((long) deviceId).isPresent()) {
            throw new DeviceRegistrationException(serialNumber, (long) deviceId,
                    DeviceRegistrationException.RegistrationFailureReason.ALREADY_REGISTERED);
        }

        Device device = new Device(serialNumber, deviceType, room);
        device.setId((long) deviceId);

        // Find or create user's subscription and assign device to it
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Subscription subscription = getOrCreateSubscriptionForUser(user);
        device.setSubscription(subscription);
        log.info("Assigned device {} to subscription {} for user {}", deviceId, subscription.getId(), userId);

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
                throw new ValidationException("deviceId", "Device ID must be between 1 and 999999", deviceId);
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("deviceId", "Device ID must be a number between 1 and 999999", deviceId);
        }

        // Validate that serial number matches device ID
        if (!serialNumberService.validateSerialNumber(deviceIdNum, serialNumber)) {
            throw new DeviceRegistrationException(serialNumber, (long) deviceIdNum,
                    DeviceRegistrationException.RegistrationFailureReason.SERIAL_DEVICE_MISMATCH);
        }

        if (deviceRepository.findBySerialNumber(serialNumber).isPresent()) {
            throw new DeviceRegistrationException(serialNumber, (long) deviceIdNum,
                    DeviceRegistrationException.RegistrationFailureReason.ALREADY_REGISTERED);
        }

        // Check if device with this ID already exists
        if (deviceRepository.findById((long) deviceIdNum).isPresent()) {
            throw new DeviceRegistrationException(serialNumber, (long) deviceIdNum,
                    DeviceRegistrationException.RegistrationFailureReason.ALREADY_REGISTERED);
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", roomId));

        Device device = new Device();
        device.setId((long) deviceIdNum);  // Set the device ID from the label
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

    @Override
    @Transactional(readOnly = true)
    public List<Device> getDevicesByUserId(Long userId) {
        return deviceRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getDeviceIdsByUserId(Long userId) {
        return deviceRepository.findDeviceIdsByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getDeviceIdsByRoomAndUser(Long roomId, Long userId) {
        return deviceRepository.findDeviceIdsByRoomIdAndUserId(roomId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getDeviceIdsByRoom(Long roomId) {
        return deviceRepository.findDeviceIdsByRoomId(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getAllDeviceIds() {
        return deviceRepository.findAllDeviceIds();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getRegisteredDevices() {
        return deviceRepository.findByStatusNot("ToRegister");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Device> getRegisteredDevicesByUserId(Long userId) {
        return deviceRepository.findByUserIdAndStatusNot(userId, "ToRegister");
    }

    @Override
    public Device registerExistingDevice(String serialNumber, Room room, Long userId) {
        log.info("Registering existing device with serial number: {} for user: {}", serialNumber, userId);

        Device device = deviceRepository.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new IllegalArgumentException("Device with serial number " + serialNumber + " not found"));

        // Update device with room and status
        device.setRoom(room);
        device.setStatus("offline");  // Change from ToRegister to offline

        // Find or create user's subscription and assign device to it
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Subscription subscription = getOrCreateSubscriptionForUser(user);
        device.setSubscription(subscription);
        log.info("Assigned device {} to subscription {} for user {}",
                device.getId(), subscription.getId(), userId);

        return deviceRepository.save(device);
    }

    @Override
    public void updateDeviceStatusFromSensorData(Device device, int thresholdMinutes) {
        if (device == null || device.getId() == null) {
            return;
        }

        // Skip deleted devices
        if (Device.STATUS_DELETED.equals(device.getStatus())) {
            return;
        }

        try {
            SensorData latestReading = sensorDataRepository.findTopByDeviceIdOrderByTimestampDescNative(device.getId());

            if (latestReading != null && latestReading.getTimestamp() != null) {
                LocalDateTime lastReadingTime = latestReading.getTimestamp();
                LocalDateTime threshold = LocalDateTime.now().minusMinutes(thresholdMinutes);

                // Update lastSeen
                device.setLastSeen(lastReadingTime);

                // Update status based on threshold
                if (lastReadingTime.isAfter(threshold)) {
                    device.setStatus(Device.STATUS_ONLINE);
                } else {
                    device.setStatus(Device.STATUS_OFFLINE);
                }
            } else {
                // No sensor data found - device is offline
                device.setStatus(Device.STATUS_OFFLINE);
                // Keep lastSeen as null or previous value
            }
        } catch (Exception e) {
            log.warn("Could not update status for device {}: {}", device.getId(), e.getMessage());
            device.setStatus(Device.STATUS_OFFLINE);
        }
    }

    @Override
    public void updateDevicesStatusFromSensorData(List<Device> devices, int thresholdMinutes) {
        if (devices == null || devices.isEmpty()) {
            return;
        }

        for (Device device : devices) {
            updateDeviceStatusFromSensorData(device, thresholdMinutes);
        }
    }
}
