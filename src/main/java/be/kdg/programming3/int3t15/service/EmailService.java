package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.ContactMessage;
import be.kdg.programming3.int3t15.dto.InvoiceData;

/**
 * Service interface for sending emails to users.
 * Provides methods for sending account-related emails such as
 * welcome emails and password reset notifications.
 *
 * @author Paweł Ryfiak
 */
public interface EmailService {

    /**
     * Sends a welcome email to a newly registered user.
     * The email contains a personalized greeting and account confirmation.
     *
     * @param to the recipient's email address
     * @param username the username of the newly created account
     * @throws IllegalArgumentException if email or username is null or empty
     */
    void sendAccountCreationEmail(String to, String username);

    /**
     * Sends a password reset email with a unique token to the user.
     * The email contains instructions for resetting the password and the reset token.
     *
     * @param to the recipient's email address
     * @param username the username associated with the account
     * @param resetToken the unique token for password reset verification
     * @throws IllegalArgumentException if any parameter is null or empty
     */
    void sendPasswordResetEmail(String to, String username, String resetToken);

    /**
     * Sends a contact form notification email to the admin.
     * The email contains all the details submitted by the customer.
     *
     * @param contactMessage the contact message containing all form data
     */
    void sendContactFormToAdmin(ContactMessage contactMessage);

    /**
     * Sends a confirmation email to the customer after submitting a contact form.
     * The email confirms receipt and informs that someone will respond soon.
     *
     * @param contactMessage the contact message containing customer's data
     */
    void sendContactConfirmationToCustomer(ContactMessage contactMessage);

    /**
     * Sends invoice emails - one to customer and one to admin.
     * Both emails include PDF invoice attachment.
     * Customer gets thank you message, admin gets new order notification.
     *
     * @param invoiceData the invoice data containing all order information
     * @param pdfInvoice the PDF invoice as byte array
     */
    void sendInvoiceEmails(InvoiceData invoiceData, byte[] pdfInvoice);

    /**
     * Sends a generic email with subject and message.
     * Used for admin notifications and marketing emails.
     *
     * @param to the recipient's email address
     * @param subject the email subject
     * @param message the email body (plain text)
     */
    void sendEmail(String to, String subject, String message);
}

