package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.ContactMessage;

/**
 * Service interface for handling contact form submissions.
 * Provides methods for processing customer contact requests.
 *
 * @author Roometrix Team
 */
public interface ContactService {
    
    /**
     * Processes a contact form submission by sending appropriate emails.
     * This method will:
     * 1. Send the contact details to the admin email
     * 2. Send a confirmation email to the customer
     *
     * @param contactMessage the contact message containing form data
     * @throws RuntimeException if the admin notification fails to send
     */
    void processContactForm(ContactMessage contactMessage);
}

