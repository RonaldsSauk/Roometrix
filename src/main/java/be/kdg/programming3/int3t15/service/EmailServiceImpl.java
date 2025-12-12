package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.ContactMessage;
import be.kdg.programming3.int3t15.dto.InvoiceData;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private static final String ADMIN_EMAIL = "roometrixcompany@gmail.com";
    private static final String FROM_EMAIL = "roometrixcompany@gmail.com";

    // Roometrix brand colors
    private static final String PRIMARY_COLOR = "#1a73e8";
    private static final String PRIMARY_DARK = "#1557b0";
    private static final String BACKGROUND_COLOR = "#f8fafc";
    private static final String TEXT_COLOR = "#1f2937";
    private static final String TEXT_MUTED = "#6b7280";

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Creates the base HTML email template with Roometrix branding.
     */
    private String buildEmailTemplate(String title, String content) {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>%s</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: %s;">
                <table role="presentation" style="width: 100%%; border-collapse: collapse;">
                    <tr>
                        <td align="center" style="padding: 40px 20px;">
                            <table role="presentation" style="width: 100%%; max-width: 600px; border-collapse: collapse;">
                                <!-- Header -->
                                <tr>
                                    <td style="background: linear-gradient(135deg, %s 0%%, %s 100%%); padding: 30px 40px; border-radius: 12px 12px 0 0; text-align: center;">
                                        <h1 style="margin: 0; color: #ffffff; font-size: 28px; font-weight: 700; letter-spacing: -0.5px;">
                                            🏠 Roometrix
                                        </h1>
                                        <p style="margin: 8px 0 0 0; color: rgba(255,255,255,0.9); font-size: 14px;">
                                            Smart Room Monitoring Solutions
                                        </p>
                                    </td>
                                </tr>
                                <!-- Content -->
                                <tr>
                                    <td style="background-color: #ffffff; padding: 40px; border-left: 1px solid #e5e7eb; border-right: 1px solid #e5e7eb;">
                                        %s
                                    </td>
                                </tr>
                                <!-- Footer -->
                                <tr>
                                    <td style="background-color: #f9fafb; padding: 30px 40px; border-radius: 0 0 12px 12px; border: 1px solid #e5e7eb; border-top: none; text-align: center;">
                                        <p style="margin: 0 0 10px 0; color: %s; font-size: 14px;">
                                            Need help? Contact us at <a href="mailto:info@roometrix.com" style="color: %s; text-decoration: none;">info@roometrix.com</a>
                                        </p>
                                        <p style="margin: 0; color: %s; font-size: 12px;">
                                            © 2025 Roometrix. All rights reserved.<br>
                                            Groenenborgerlaan 171, 2020 Antwerp, Belgium
                                        </p>
                                        <div style="margin-top: 20px;">
                                            <a href="#" style="display: inline-block; margin: 0 8px; color: %s; text-decoration: none; font-size: 13px;">Privacy Policy</a>
                                            <span style="color: #d1d5db;">|</span>
                                            <a href="#" style="display: inline-block; margin: 0 8px; color: %s; text-decoration: none; font-size: 13px;">Terms of Service</a>
                                        </div>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """.formatted(title, BACKGROUND_COLOR, PRIMARY_COLOR, PRIMARY_DARK, content,
                         TEXT_MUTED, PRIMARY_COLOR, TEXT_MUTED, PRIMARY_COLOR, PRIMARY_COLOR);
    }

    /**
     * Creates a styled button for emails.
     */
    private String buildButton(String text, String url) {
        return """
            <table role="presentation" style="margin: 30px auto;">
                <tr>
                    <td style="border-radius: 8px; background: linear-gradient(135deg, %s 0%%, %s 100%%);">
                        <a href="%s" target="_blank" style="display: inline-block; padding: 14px 32px; color: #ffffff; text-decoration: none; font-weight: 600; font-size: 16px;">
                            %s
                        </a>
                    </td>
                </tr>
            </table>
            """.formatted(PRIMARY_COLOR, PRIMARY_DARK, url, text);
    }

    /**
     * Creates an info box for highlighting important information.
     */
    private String buildInfoBox(String content) {
        return """
            <div style="background-color: #eff6ff; border-left: 4px solid %s; padding: 16px 20px; margin: 20px 0; border-radius: 0 8px 8px 0;">
                %s
            </div>
            """.formatted(PRIMARY_COLOR, content);
    }

    @Override
    public void sendAccountCreationEmail(String to, String username) {
        try {
            String content = """
                <h2 style="margin: 0 0 20px 0; color: %s; font-size: 24px; font-weight: 600;">
                    Welcome to Roometrix! 🎉
                </h2>
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    Hello <strong>%s</strong>,
                </p>
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    We're thrilled to have you on board! Your Roometrix account has been successfully created and you're now ready to start monitoring your rooms with our smart sensors.
                </p>
                %s
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    Here's what you can do next:
                </p>
                <ul style="margin: 0 0 20px 0; padding-left: 20px; color: %s; font-size: 15px; line-height: 1.8;">
                    <li>Set up your first room and sensors</li>
                    <li>Customize your dashboard preferences</li>
                    <li>Explore our monitoring features</li>
                    <li>Check out our documentation for tips</li>
                </ul>
                %s
                <p style="margin: 20px 0 0 0; color: %s; font-size: 16px; line-height: 1.6;">
                    If you have any questions, our support team is always here to help!
                </p>
                <p style="margin: 20px 0 0 0; color: %s; font-size: 16px;">
                    Best regards,<br>
                    <strong style="color: %s;">The Roometrix Team</strong>
                </p>
                """.formatted(TEXT_COLOR, TEXT_COLOR, username, TEXT_COLOR,
                             buildInfoBox("<p style=\"margin: 0; color: " + TEXT_COLOR + "; font-size: 15px;\">You can now log in using your email address and the password you created during registration.</p>"),
                             TEXT_COLOR, TEXT_COLOR,
                             buildButton("Go to Dashboard", "http://localhost:8081/dashboard"),
                             TEXT_COLOR, TEXT_COLOR, PRIMARY_COLOR);

            String htmlContent = buildEmailTemplate("Welcome to Roometrix", content);
            sendHtmlEmail(to, "Welcome to Roometrix - Account Created Successfully! 🎉", htmlContent);
            log.info("Account creation email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send account creation email to: {}", to, e);
        }
    }

    @Override
    public void sendPasswordResetEmail(String to, String username, String resetToken) {
        try {
            String resetLink = "http://localhost:8081/password/reset?token=" + resetToken;
            String resetLink2 = "http://10.134.178.165:80/password/reset?token=" + resetToken;

            String content = """
                <h2 style="margin: 0 0 20px 0; color: %s; font-size: 24px; font-weight: 600;">
                    Password Reset Request 🔐
                </h2>
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    Hello <strong>%s</strong>,
                </p>
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    We received a request to reset the password for your Roometrix account. Click the button below to create a new password:
                </p>
                %s
                <p style="margin: 0 0 8px 0; color: %s; font-size: 14px; text-align: center;">
                    Or copy and paste this link into your browser:
                </p>
                <p style="margin: 0 0 20px 0; color: %s; font-size: 13px; text-align: center; word-break: break-all;">
                    <a href="%s" style="color: %s;">%s</a>
                </p>
                %s
                %s
                <p style="margin: 20px 0 0 0; color: %s; font-size: 16px;">
                    Best regards,<br>
                    <strong style="color: %s;">The Roometrix Team</strong>
                </p>
                """.formatted(TEXT_COLOR, TEXT_COLOR, username, TEXT_COLOR,
                             buildButton("Reset My Password", resetLink),
                             TEXT_MUTED, TEXT_MUTED, resetLink, PRIMARY_COLOR, resetLink,
                             buildInfoBox("<p style=\"margin: 0; color: " + TEXT_COLOR + "; font-size: 15px;\"><strong>⏰ This link will expire in 24 hours.</strong></p>"),
                             buildInfoBox("<p style=\"margin: 0; color: " + TEXT_COLOR + "; font-size: 15px;\">🔒 <strong>Didn't request this?</strong> If you didn't request a password reset, you can safely ignore this email. Your password will remain unchanged.</p>"),
                             TEXT_COLOR, PRIMARY_COLOR);

            String htmlContent = buildEmailTemplate("Password Reset", content);
            sendHtmlEmail(to, "Roometrix - Password Reset Request 🔐", htmlContent);
            log.info("Password reset email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", to, e);
        }
    }

    @Override
    public void sendContactFormToAdmin(ContactMessage contactMessage) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm");
            String formattedDate = contactMessage.getSubmittedAt().format(formatter);

            String content = """
                <h2 style="margin: 0 0 20px 0; color: %s; font-size: 24px; font-weight: 600;">
                    New Contact Form Submission 📬
                </h2>
                <p style="margin: 0 0 20px 0; color: %s; font-size: 14px;">
                    Received on <strong>%s</strong>
                </p>
                
                <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px; margin-bottom: 20px;">
                    <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600; border-bottom: 2px solid %s; padding-bottom: 10px;">
                        👤 Customer Information
                    </h3>
                    <table style="width: 100%%;">
                        <tr>
                            <td style="padding: 8px 0; color: %s; font-size: 14px; width: 100px;"><strong>Name:</strong></td>
                            <td style="padding: 8px 0; color: %s; font-size: 14px;">%s</td>
                        </tr>
                        <tr>
                            <td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Email:</strong></td>
                            <td style="padding: 8px 0; font-size: 14px;"><a href="mailto:%s" style="color: %s;">%s</a></td>
                        </tr>
                        <tr>
                            <td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Subject:</strong></td>
                            <td style="padding: 8px 0; color: %s; font-size: 14px;">%s</td>
                        </tr>
                    </table>
                </div>
                
                <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px;">
                    <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600; border-bottom: 2px solid %s; padding-bottom: 10px;">
                        💬 Message
                    </h3>
                    <p style="margin: 0; color: %s; font-size: 15px; line-height: 1.7; white-space: pre-wrap;">%s</p>
                </div>
                
                %s
                """.formatted(TEXT_COLOR, TEXT_MUTED, formattedDate,
                             PRIMARY_COLOR, PRIMARY_COLOR,
                             TEXT_MUTED, TEXT_COLOR, contactMessage.getFullName(),
                             TEXT_MUTED, contactMessage.getEmail(), PRIMARY_COLOR, contactMessage.getEmail(),
                             TEXT_MUTED, TEXT_COLOR, contactMessage.getSubject(),
                             PRIMARY_COLOR, PRIMARY_COLOR, TEXT_COLOR, escapeHtml(contactMessage.getMessage()),
                             buildInfoBox("<p style=\"margin: 0; color: " + TEXT_COLOR + "; font-size: 15px;\">💡 <strong>Tip:</strong> You can reply directly to this email to respond to the customer.</p>"));

            String htmlContent = buildEmailTemplate("New Contact Form", content);
            sendHtmlEmail(ADMIN_EMAIL, "📬 New Contact: " + contactMessage.getSubject(), htmlContent, contactMessage.getEmail());
            log.info("Contact form email sent to admin for customer: {}", contactMessage.getEmail());
        } catch (Exception e) {
            log.error("Failed to send contact form email to admin for customer: {}", contactMessage.getEmail(), e);
            throw new RuntimeException("Failed to send contact form email to admin", e);
        }
    }

    @Override
    public void sendContactConfirmationToCustomer(ContactMessage contactMessage) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm");
            String formattedDate = contactMessage.getSubmittedAt().format(formatter);

            String content = """
                <h2 style="margin: 0 0 20px 0; color: %s; font-size: 24px; font-weight: 600;">
                    Thank You for Contacting Us! 💙
                </h2>
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    Dear <strong>%s</strong>,
                </p>
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    Thank you for reaching out to Roometrix! We've received your message and our team will review it shortly.
                </p>
                %s
                
                <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px; margin: 20px 0;">
                    <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600;">
                        📋 Your Message Summary
                    </h3>
                    <p style="margin: 0 0 8px 0; color: %s; font-size: 14px;">
                        <strong>Subject:</strong> %s
                    </p>
                    <p style="margin: 0 0 8px 0; color: %s; font-size: 14px;">
                        <strong>Sent on:</strong> %s
                    </p>
                    <div style="margin-top: 15px; padding-top: 15px; border-top: 1px solid #e5e7eb;">
                        <p style="margin: 0 0 8px 0; color: %s; font-size: 14px;"><strong>Your message:</strong></p>
                        <p style="margin: 0; color: %s; font-size: 14px; line-height: 1.6; white-space: pre-wrap; background-color: #ffffff; padding: 12px; border-radius: 6px; border: 1px solid #e5e7eb;">%s</p>
                    </div>
                </div>
                
                <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                    We typically respond within 24-48 business hours. If you have an urgent matter, please don't hesitate to call us.
                </p>
                
                <div style="background-color: #f0f9ff; border-radius: 8px; padding: 20px; margin: 20px 0; text-align: center;">
                    <p style="margin: 0 0 10px 0; color: %s; font-size: 15px; font-weight: 600;">
                        📞 Need immediate assistance?
                    </p>
                    <p style="margin: 0; color: %s; font-size: 14px;">
                        Call us at <a href="tel:+3234567890" style="color: %s; text-decoration: none; font-weight: 600;">+32 3 456 78 90</a><br>
                        Monday - Friday: 9:00 AM - 6:00 PM
                    </p>
                </div>
                
                <p style="margin: 20px 0 0 0; color: %s; font-size: 16px;">
                    Best regards,<br>
                    <strong style="color: %s;">The Roometrix Team</strong>
                </p>
                """.formatted(TEXT_COLOR, TEXT_COLOR, contactMessage.getFullName(), TEXT_COLOR,
                             buildInfoBox("<p style=\"margin: 0; color: " + TEXT_COLOR + "; font-size: 15px;\">⏱️ <strong>We'll respond as quickly as we can!</strong> Our team is dedicated to providing you with the best support.</p>"),
                             PRIMARY_COLOR, TEXT_COLOR, contactMessage.getSubject(),
                             TEXT_COLOR, formattedDate,
                             TEXT_COLOR, TEXT_COLOR, escapeHtml(contactMessage.getMessage()),
                             TEXT_COLOR, PRIMARY_COLOR, TEXT_COLOR, PRIMARY_COLOR,
                             TEXT_COLOR, PRIMARY_COLOR);

            String htmlContent = buildEmailTemplate("Thank You for Contacting Us", content);
            sendHtmlEmail(contactMessage.getEmail(), "Thank you for contacting Roometrix! 💙", htmlContent);
            log.info("Contact confirmation email sent to customer: {}", contactMessage.getEmail());
        } catch (Exception e) {
            log.error("Failed to send contact confirmation email to: {}", contactMessage.getEmail(), e);
        }
    }

    @Override
      public void sendInvoiceEmails(InvoiceData invoice, byte[] invoiceHtml) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm");
            String formattedDate = invoice.getCreatedAt().format(formatter);

            // 1. Send email to CUSTOMER
            String customerContent = buildCustomerInvoiceEmail(invoice, formattedDate);
            String customerHtmlEmail = buildEmailTemplate("Order Confirmation", customerContent);
            sendHtmlEmailWithAttachment(
                invoice.getShippingEmail(),
                "🎉 Order Confirmation - " + invoice.getInvoiceNumber(),
                customerHtmlEmail,
                invoiceHtml,
                "Invoice-" + invoice.getInvoiceNumber() + ".pdf"
            );
            log.info("Invoice email sent to customer: {}", invoice.getShippingEmail());

            // 2. Send email to ROOMETRIX ADMIN
            String adminContent = buildAdminOrderNotificationEmail(invoice, formattedDate);
            String adminHtmlEmail = buildEmailTemplate("New Order Received", adminContent);
            sendHtmlEmailWithAttachment(
                ADMIN_EMAIL,
                "📦 New Order Received - " + invoice.getInvoiceNumber(),
                adminHtmlEmail,
                invoiceHtml,
                "Invoice-" + invoice.getInvoiceNumber() + ".pdf"
            );
            log.info("Order notification email sent to admin for order: {}", invoice.getInvoiceNumber());

        } catch (Exception e) {
            log.error("Failed to send invoice emails for order: {}", invoice.getInvoiceNumber(), e);
            throw new RuntimeException("Failed to send invoice emails", e);
        }
    }

    /**
     * Build customer invoice email content
     */
    private String buildCustomerInvoiceEmail(InvoiceData invoice, String formattedDate) {
        StringBuilder itemsHtml = buildItemsHtml(invoice);

        return """
            <h2 style="margin: 0 0 20px 0; color: %s; font-size: 24px; font-weight: 600;">
                Thank You for Your Order! 🎉
            </h2>
            <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                Hi %s, your order has been confirmed and is being processed. Your invoice is attached to this email.
            </p>
            
            %s
            
            <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600;">
                    📦 Order Details
                </h3>
                <table style="width: 100%%;">
                    <tr>
                        <td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Invoice Number:</strong></td>
                        <td style="padding: 8px 0; color: %s; font-size: 14px;">%s</td>
                    </tr>
                    <tr>
                        <td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Order Date:</strong></td>
                        <td style="padding: 8px 0; color: %s; font-size: 14px;">%s</td>
                    </tr>
                    <tr>
                        <td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Status:</strong></td>
                        <td style="padding: 8px 0; color: #10b981; font-size: 14px; font-weight: 600;">CONFIRMED ✓</td>
                    </tr>
                </table>
            </div>
            
            <div style="background-color: #ffffff; border: 1px solid #e5e7eb; border-radius: 8px; margin: 20px 0; overflow: hidden;">
                <h3 style="margin: 0; padding: 15px 20px; color: %s; font-size: 16px; font-weight: 600; background-color: #f9fafb; border-bottom: 1px solid #e5e7eb;">
                    🛒 Items Ordered
                </h3>
                <table style="width: 100%%; border-collapse: collapse;">
                    <thead>
                        <tr style="background-color: #f9fafb;">
                            <th style="padding: 12px; text-align: left; color: %s; font-size: 13px;">Product</th>
                            <th style="padding: 12px; text-align: center; color: %s; font-size: 13px;">Qty</th>
                            <th style="padding: 12px; text-align: right; color: %s; font-size: 13px;">Price</th>
                            <th style="padding: 12px; text-align: right; color: %s; font-size: 13px;">Total</th>
                        </tr>
                    </thead>
                    <tbody>%s</tbody>
                    <tfoot>
                        <tr style="background-color: #f0f9ff;">
                            <td colspan="3" style="padding: 15px; text-align: right; font-weight: 700; color: %s; font-size: 16px;">Total Amount:</td>
                            <td style="padding: 15px; text-align: right; font-weight: 700; color: %s; font-size: 18px;">€%.2f</td>
                        </tr>
                    </tfoot>
                </table>
            </div>
            
            <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600;">
                    🚚 Shipping Address
                </h3>
                <p style="margin: 0; color: %s; font-size: 14px; line-height: 1.8;">
                    <strong>%s</strong><br>
                    %s<br>
                    %s %s<br>
                    %s
                </p>
            </div>
            
            <div style="background-color: #f0f9ff; border-radius: 8px; padding: 20px; margin: 20px 0;">
                <h3 style="margin: 0 0 10px 0; color: %s; font-size: 16px; font-weight: 600;">📎 Invoice Attached</h3>
                <p style="margin: 0; color: %s; font-size: 14px;">Your invoice is attached to this email. Please keep it for your records.</p>
            </div>
            
            <p style="margin: 20px 0 0 0; color: %s; font-size: 16px;">
                Best regards,<br><strong style="color: %s;">The Roometrix Team</strong>
            </p>
            """.formatted(
                TEXT_COLOR, TEXT_COLOR,
                invoice.getShippingFirstName() != null ? invoice.getShippingFirstName() : "Customer",
                buildInfoBox("<p style=\"margin: 0; color: " + TEXT_COLOR + "; font-size: 15px;\">📧 This email confirms your purchase. Your invoice is attached.</p>"),
                PRIMARY_COLOR,
                TEXT_MUTED, TEXT_COLOR, invoice.getInvoiceNumber(),
                TEXT_MUTED, TEXT_COLOR, formattedDate,
                TEXT_MUTED,
                PRIMARY_COLOR, TEXT_MUTED, TEXT_MUTED, TEXT_MUTED, TEXT_MUTED,
                itemsHtml.toString(),
                PRIMARY_COLOR, PRIMARY_COLOR, invoice.getTotalAmount(),
                PRIMARY_COLOR, TEXT_COLOR,
                invoice.getShippingFullName(),
                invoice.getShippingAddressLine1() != null ? invoice.getShippingAddressLine1() : "",
                invoice.getShippingCity() != null ? invoice.getShippingCity() : "",
                invoice.getShippingPostalCode() != null ? invoice.getShippingPostalCode() : "",
                invoice.getShippingCountry() != null ? invoice.getShippingCountry() : "",
                PRIMARY_COLOR, TEXT_COLOR, TEXT_COLOR, PRIMARY_COLOR
            );
    }

    /**
     * Build admin order notification email content
     */
    private String buildAdminOrderNotificationEmail(InvoiceData invoice, String formattedDate) {
        StringBuilder itemsHtml = buildItemsHtml(invoice);

        String subscriptionAlert = getString(invoice);

        return """
            <h2 style="margin: 0 0 20px 0; color: %s; font-size: 24px; font-weight: 600;">
                📦 New Order Received!
            </h2>
            <p style="margin: 0 0 16px 0; color: %s; font-size: 16px; line-height: 1.6;">
                A new order has been placed. Invoice is attached for your records.
            </p>
            
            %s
            %s
            
            <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600;">📋 Order Information</h3>
                <table style="width: 100%%;">
                    <tr><td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Invoice:</strong></td><td style="padding: 8px 0; color: %s;">%s</td></tr>
                    <tr><td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Date:</strong></td><td style="padding: 8px 0; color: %s;">%s</td></tr>
                    <tr><td style="padding: 8px 0; color: %s; font-size: 14px;"><strong>Total:</strong></td><td style="padding: 8px 0; color: %s; font-weight: 700;">€%.2f</td></tr>
                </table>
            </div>
            
            <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600;">👤 Customer</h3>
                <p style="margin: 0; color: %s;"><strong>%s</strong><br>%s<br>%s</p>
            </div>
            
            <div style="background-color: #f9fafb; border-radius: 8px; padding: 20px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: %s; font-size: 16px; font-weight: 600;">🚚 Shipping Address</h3>
                <p style="margin: 0; color: %s;">%s<br>%s<br>%s %s<br>%s</p>
            </div>
            
            <div style="background-color: #ffffff; border: 1px solid #e5e7eb; border-radius: 8px; margin: 20px 0; overflow: hidden;">
                <h3 style="margin: 0; padding: 15px 20px; color: %s; font-size: 16px; font-weight: 600; background-color: #f9fafb;">🛒 Items</h3>
                <table style="width: 100%%; border-collapse: collapse;">
                    <thead><tr style="background-color: #f9fafb;">
                        <th style="padding: 12px; text-align: left; color: %s;">Product</th>
                        <th style="padding: 12px; text-align: center; color: %s;">Qty</th>
                        <th style="padding: 12px; text-align: right; color: %s;">Total</th>
                    </tr></thead>
                    <tbody>%s</tbody>
                </table>
            </div>
            
            <p style="margin: 20px 0; color: %s; font-size: 14px;">Please process this order and arrange shipping.</p>
            """.formatted(
                TEXT_COLOR, TEXT_COLOR,
                buildInfoBox("<p style=\"margin: 0; color: " + TEXT_COLOR + ";\">💰 New revenue! Invoice attached.</p>"),
                subscriptionAlert,
                PRIMARY_COLOR,
                TEXT_MUTED, TEXT_COLOR, invoice.getInvoiceNumber(),
                TEXT_MUTED, TEXT_COLOR, formattedDate,
                TEXT_MUTED, PRIMARY_COLOR, invoice.getTotalAmount(),
                PRIMARY_COLOR, TEXT_COLOR, invoice.getShippingFullName(), invoice.getShippingEmail(), invoice.getShippingPhone() != null ? invoice.getShippingPhone() : "N/A",
                PRIMARY_COLOR, TEXT_COLOR, invoice.getShippingFullName(),
                invoice.getShippingAddressLine1() != null ? invoice.getShippingAddressLine1() : "",
                invoice.getShippingCity() != null ? invoice.getShippingCity() : "",
                invoice.getShippingPostalCode() != null ? invoice.getShippingPostalCode() : "",
                invoice.getShippingCountry() != null ? invoice.getShippingCountry() : "",
                PRIMARY_COLOR, TEXT_MUTED, TEXT_MUTED, TEXT_MUTED,
                itemsHtml.toString(),
                TEXT_COLOR
            );
    }

    private static String getString(InvoiceData invoice) {
        String subscriptionAlert = "";
        if (invoice.getSubscriptionName() != null) {
            subscriptionAlert = """
                <div style="background-color: #fef3c7; border-radius: 8px; padding: 15px; margin: 15px 0; border-left: 4px solid #f59e0b;">
                    <strong style="color: #92400e;">⚡ New Subscription Activated!</strong>
                    <p style="margin: 5px 0 0 0; color: #92400e; font-size: 14px;">Plan: %s - €%.2f/month</p>
                </div>
                """.formatted(invoice.getSubscriptionName(), invoice.getSubscriptionPrice());
        }
        return subscriptionAlert;
    }

    /**
     * Build items HTML for email
     */
    private StringBuilder buildItemsHtml(InvoiceData invoice) {
        StringBuilder itemsHtml = new StringBuilder();

        if (invoice.getSubscriptionName() != null) {
            itemsHtml.append(String.format("""
                <tr>
                    <td style="padding: 12px; border-bottom: 1px solid #e5e7eb; color: %s;"><span style="background: #1a73e8; color: white; padding: 2px 6px; border-radius: 4px; font-size: 11px; margin-right: 8px;">SUB</span>%s</td>
                    <td style="padding: 12px; border-bottom: 1px solid #e5e7eb; color: %s; text-align: center;">1</td>
                    <td style="padding: 12px; border-bottom: 1px solid #e5e7eb; color: %s; text-align: right; font-weight: 600;">€%.2f/mo</td>
                </tr>
                """, TEXT_COLOR, invoice.getSubscriptionName(), TEXT_COLOR, TEXT_COLOR, invoice.getSubscriptionPrice()));
        }

        for (InvoiceData.InvoiceItem item : invoice.getItems()) {
            itemsHtml.append(String.format("""
                <tr>
                    <td style="padding: 12px; border-bottom: 1px solid #e5e7eb; color: %s;">%s</td>
                    <td style="padding: 12px; border-bottom: 1px solid #e5e7eb; color: %s; text-align: center;">%d</td>
                    <td style="padding: 12px; border-bottom: 1px solid #e5e7eb; color: %s; text-align: right; font-weight: 600;">€%.2f</td>
                </tr>
                """, TEXT_COLOR, item.getProductName(), TEXT_COLOR, item.getQuantity(), TEXT_COLOR, item.getTotalPrice()));
        }

        return itemsHtml;
    }

    /**
     * Sends an HTML email using MimeMessage.
     */
    private void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        sendHtmlEmail(to, subject, htmlContent, null);
    }

    /**
     * Sends an HTML email using MimeMessage with optional reply-to address.
     */
    private void sendHtmlEmail(String to, String subject, String htmlContent, String replyTo) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(FROM_EMAIL);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        if (replyTo != null && !replyTo.isEmpty()) {
            helper.setReplyTo(replyTo);
        }

        mailSender.send(message);
    }

    /**
     * Sends an HTML email with a PDF attachment.
     */
    private void sendHtmlEmailWithAttachment(String to, String subject, String htmlContent,
                                              byte[] attachment, String attachmentFilename) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(FROM_EMAIL);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        // Add PDF invoice attachment
        if (attachment != null && attachment.length > 0) {
            helper.addAttachment(attachmentFilename,
                new org.springframework.core.io.ByteArrayResource(attachment),
                "application/pdf");
        }

        mailSender.send(message);
    }

    /**
     * Escapes HTML special characters to prevent XSS in emails.
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    @Override
    public void sendEmail(String to, String subject, String message) {
        try {
            // Build simple HTML email content
            String content = String.format("""
                <h2 style="margin: 0 0 20px 0; color: %s; font-size: 24px; font-weight: 600;">
                    %s
                </h2>
                <div style="color: %s; font-size: 15px; line-height: 1.7; white-space: pre-wrap;">%s</div>
                <hr style="border: none; border-top: 1px solid #e5e7eb; margin: 30px 0;">
                <p style="color: %s; font-size: 13px;">
                    This email was sent by Roometrix. If you no longer wish to receive these emails,\s
                    you can update your notification preferences in your account settings.
                </p>
               \s""",
                PRIMARY_COLOR, escapeHtml(subject),
                TEXT_COLOR, escapeHtml(message),
                TEXT_MUTED
            );

            String htmlContent = buildEmailTemplate(subject, content);
            sendHtmlEmail(to, subject, htmlContent);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
