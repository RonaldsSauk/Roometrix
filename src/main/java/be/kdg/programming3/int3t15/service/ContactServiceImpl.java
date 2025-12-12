package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.ContactMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Implementation of the ContactService interface.
 * Handles the processing of contact form submissions.
 *
 * @author Roometrix Team
 */
@Service
@Slf4j
public class ContactServiceImpl implements ContactService {

    private final EmailService emailService;

    public ContactServiceImpl(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * {@inheritDoc}
     * 
     * <p>Processes the contact form by:
     * <ol>
     *   <li>Sending the message details to the admin for review</li>
     *   <li>Sending a confirmation email to the customer</li>
     * </ol>
     * 
     * <p>The admin email is sent first as it's the priority. If that succeeds,
     * the customer confirmation is sent. If the admin email fails, an exception
     * is thrown to indicate the form submission wasn't processed successfully.
     */
    @Override
    public void processContactForm(ContactMessage contactMessage) {
        log.info("Processing contact form submission from: {} ({})", 
                contactMessage.getFullName(), contactMessage.getEmail());
        
        // First, send to admin - this is critical
        emailService.sendContactFormToAdmin(contactMessage);
        log.info("Admin notification sent successfully for contact from: {}", contactMessage.getEmail());
        
        // Then, send confirmation to customer - non-critical
        emailService.sendContactConfirmationToCustomer(contactMessage);
        log.info("Customer confirmation sent for contact from: {}", contactMessage.getEmail());
        
        log.info("Contact form processed successfully for: {}", contactMessage.getEmail());
    }
}

