package be.kdg.programming3.int3t15.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Alert domain entity.
 * Tests for alert generation and resolution.
 */
@DisplayName("Alert Entity Tests")
class AlertTest {

    @Nested
    @DisplayName("Alert Creation Tests")
    class AlertCreationTests {

        @Test
        @DisplayName("Should create alert with room and type")
        void shouldCreateAlertWithRoomAndType() {
            Room room = new Room();
            room.setRoomNumber("Conference Room");

            Alert alert = new Alert(room, "CO2");

            assertEquals(room, alert.getRoom());
            assertEquals("CO2", alert.getAlertType());
            assertNotNull(alert.getTimestamp());
            assertFalse(alert.getResolved());
        }

        @Test
        @DisplayName("Should create alert with default constructor")
        void shouldCreateAlertWithDefaultConstructor() {
            Alert alert = new Alert();

            assertNull(alert.getRoom());
            assertNull(alert.getAlertType());
            assertNull(alert.getId());
        }

        @Test
        @DisplayName("Alert should not be resolved by default")
        void alertShouldNotBeResolvedByDefault() {
            Room room = new Room();
            Alert alert = new Alert(room, "Temperature");

            assertFalse(alert.getResolved());
            assertNull(alert.getResolvedAt());
        }
    }

    @Nested
    @DisplayName("Alert Resolution Tests")
    class AlertResolutionTests {

        @Test
        @DisplayName("Should mark alert as resolved")
        void shouldMarkAlertAsResolved() {
            Room room = new Room();
            Alert alert = new Alert(room, "Humidity");
            LocalDateTime resolvedTime = LocalDateTime.now();

            alert.setResolved(true);
            alert.setResolvedAt(resolvedTime);

            assertTrue(alert.getResolved());
            assertEquals(resolvedTime, alert.getResolvedAt());
        }

        @Test
        @DisplayName("Should allow unresolving an alert")
        void shouldAllowUnresolvingAlert() {
            Room room = new Room();
            Alert alert = new Alert(room, "Noise");

            alert.setResolved(true);
            alert.setResolvedAt(LocalDateTime.now());

            // Unresolve
            alert.setResolved(false);
            alert.setResolvedAt(null);

            assertFalse(alert.getResolved());
            assertNull(alert.getResolvedAt());
        }
    }

    @Nested
    @DisplayName("Alert Type Tests")
    class AlertTypeTests {

        @Test
        @DisplayName("Should support CO2 alert type")
        void shouldSupportCO2AlertType() {
            Room room = new Room();
            Alert alert = new Alert(room, "CO2");
            assertEquals("CO2", alert.getAlertType());
        }

        @Test
        @DisplayName("Should support Temperature alert type")
        void shouldSupportTemperatureAlertType() {
            Room room = new Room();
            Alert alert = new Alert(room, "Temperature");
            assertEquals("Temperature", alert.getAlertType());
        }

        @Test
        @DisplayName("Should support Humidity alert type")
        void shouldSupportHumidityAlertType() {
            Room room = new Room();
            Alert alert = new Alert(room, "Humidity");
            assertEquals("Humidity", alert.getAlertType());
        }

        @Test
        @DisplayName("Should support Noise alert type")
        void shouldSupportNoiseAlertType() {
            Room room = new Room();
            Alert alert = new Alert(room, "Noise");
            assertEquals("Noise", alert.getAlertType());
        }

        @Test
        @DisplayName("Should support TVOC alert type")
        void shouldSupportTVOCAlertType() {
            Room room = new Room();
            Alert alert = new Alert(room, "TVOC");
            assertEquals("TVOC", alert.getAlertType());
        }

        @Test
        @DisplayName("Should support Occupancy alert type")
        void shouldSupportOccupancyAlertType() {
            Room room = new Room();
            Alert alert = new Alert(room, "Occupancy");
            assertEquals("Occupancy", alert.getAlertType());
        }
    }

    @Nested
    @DisplayName("Alert Timestamp Tests")
    class AlertTimestampTests {

        @Test
        @DisplayName("Timestamp should be set on creation")
        void timestampShouldBeSetOnCreation() {
            LocalDateTime before = LocalDateTime.now();
            Room room = new Room();
            Alert alert = new Alert(room, "CO2");
            LocalDateTime after = LocalDateTime.now();

            assertNotNull(alert.getTimestamp());
            assertTrue(alert.getTimestamp().isAfter(before.minusSeconds(1)));
            assertTrue(alert.getTimestamp().isBefore(after.plusSeconds(1)));
        }

        @Test
        @DisplayName("Should allow custom timestamp")
        void shouldAllowCustomTimestamp() {
            Room room = new Room();
            Alert alert = new Alert(room, "CO2");
            LocalDateTime customTime = LocalDateTime.of(2025, 1, 1, 12, 0);

            alert.setTimestamp(customTime);

            assertEquals(customTime, alert.getTimestamp());
        }
    }

    @Nested
    @DisplayName("Alert Setters Tests")
    class AlertSettersTests {

        @Test
        @DisplayName("Should update alert type")
        void shouldUpdateAlertType() {
            Room room = new Room();
            Alert alert = new Alert(room, "CO2");

            alert.setAlertType("Temperature");

            assertEquals("Temperature", alert.getAlertType());
        }

        @Test
        @DisplayName("Should update room")
        void shouldUpdateRoom() {
            Room room1 = new Room();
            room1.setRoomNumber("Room 1");
            Room room2 = new Room();
            room2.setRoomNumber("Room 2");

            Alert alert = new Alert(room1, "CO2");
            alert.setRoom(room2);

            assertEquals(room2, alert.getRoom());
            assertEquals("Room 2", alert.getRoom().getRoomNumber());
        }
    }
}

