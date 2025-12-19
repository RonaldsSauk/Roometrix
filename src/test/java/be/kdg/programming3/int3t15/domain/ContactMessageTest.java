package be.kdg.programming3.int3t15.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ContactMessage domain class.
 * Tests for contact form submission data handling.
 *
 * Based on User Story:
 * - Contact with customer department through a form
 */
@DisplayName("ContactMessage Tests")
class ContactMessageTest {

    @Nested
    @DisplayName("ContactMessage Creation Tests")
    class ContactMessageCreationTests {

        @Test
        @DisplayName("Should create ContactMessage with all fields")
        void shouldCreateContactMessageWithAllFields() {
            LocalDateTime time = LocalDateTime.now();
            ContactMessage message = new ContactMessage(
                    "John Doe",
                    "john@example.com",
                    "Product Inquiry",
                    "I would like to know more about your products.",
                    time
            );

            assertEquals("John Doe", message.getFullName());
            assertEquals("john@example.com", message.getEmail());
            assertEquals("Product Inquiry", message.getSubject());
            assertEquals("I would like to know more about your products.", message.getMessage());
            assertEquals(time, message.getSubmittedAt());
        }

        @Test
        @DisplayName("Should create ContactMessage with auto timestamp")
        void shouldCreateContactMessageWithAutoTimestamp() {
            LocalDateTime before = LocalDateTime.now();

            ContactMessage message = new ContactMessage(
                    "Jane Doe",
                    "jane@example.com",
                    "Support Request",
                    "Need help with setup."
            );

            LocalDateTime after = LocalDateTime.now();

            assertNotNull(message.getSubmittedAt());
            assertTrue(message.getSubmittedAt().isAfter(before.minusSeconds(1)));
            assertTrue(message.getSubmittedAt().isBefore(after.plusSeconds(1)));
        }

        @Test
        @DisplayName("Should create empty ContactMessage with default constructor")
        void shouldCreateEmptyContactMessage() {
            ContactMessage message = new ContactMessage();

            assertNull(message.getFullName());
            assertNull(message.getEmail());
            assertNull(message.getSubject());
            assertNull(message.getMessage());
            assertNull(message.getSubmittedAt());
        }
    }

    @Nested
    @DisplayName("ContactMessage Setters Tests")
    class ContactMessageSettersTests {

        @Test
        @DisplayName("Should update all fields via setters")
        void shouldUpdateAllFields() {
            ContactMessage message = new ContactMessage();
            LocalDateTime time = LocalDateTime.now();

            message.setFullName("Updated Name");
            message.setEmail("updated@example.com");
            message.setSubject("Updated Subject");
            message.setMessage("Updated message content.");
            message.setSubmittedAt(time);

            assertEquals("Updated Name", message.getFullName());
            assertEquals("updated@example.com", message.getEmail());
            assertEquals("Updated Subject", message.getSubject());
            assertEquals("Updated message content.", message.getMessage());
            assertEquals(time, message.getSubmittedAt());
        }
    }

    @Nested
    @DisplayName("ContactMessage Validation Tests")
    class ContactMessageValidationTests {

        @Test
        @DisplayName("Should handle empty strings")
        void shouldHandleEmptyStrings() {
            ContactMessage message = new ContactMessage("", "", "", "");

            assertEquals("", message.getFullName());
            assertEquals("", message.getEmail());
            assertEquals("", message.getSubject());
            assertEquals("", message.getMessage());
        }

        @Test
        @DisplayName("Should handle long messages")
        void shouldHandleLongMessages() {
            String longMessage = "A".repeat(10000);
            ContactMessage message = new ContactMessage(
                    "Test User",
                    "test@example.com",
                    "Long Message Test",
                    longMessage
            );

            assertEquals(10000, message.getMessage().length());
        }

        @Test
        @DisplayName("Should handle special characters")
        void shouldHandleSpecialCharacters() {
            ContactMessage message = new ContactMessage(
                    "José García-Márquez",
                    "jose@exämple.com",
                    "Spëcial Chàracters",
                    "Message with émojis 🎉 and symbols ★★★"
            );

            assertEquals("José García-Márquez", message.getFullName());
            assertTrue(message.getMessage().contains("🎉"));
        }
    }
}

