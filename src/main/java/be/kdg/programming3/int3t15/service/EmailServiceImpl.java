package be.kdg.programming3.int3t15.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendAccountCreationEmail(String to, String username) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("roometrixcompany@gmail.com");
            message.setTo(to);
            message.setSubject("Welcome to Roometrix - Account Created Successfully");
            message.setText(String.format(
                    "Hello %s,\n\n" +
                    "Welcome to Roometrix!\n\n" +
                    "Your account has been successfully created. You can now log in using your email address and password.\n\n" +
                    "Thank you for joining us!\n\n" +
                    "Best regards,\n" +
                    "The Roometrix Team",
                    username
            ));

            mailSender.send(message);
            log.info("Account creation email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send account creation email to: {}", to, e);
            // Don't throw exception to prevent registration from failing if email fails
        }
    }

    /**
     * {@inheritDoc}
     * 
     * <p>Sends a password reset email containing a unique reset token.
     * The email includes:
     * <ul>
     *   <li>Personalized greeting with username</li>
     *   <li>The unique reset token (UUID)</li>
     *   <li>Security notice about unsolicited reset requests</li>
     *   <li>Token expiration notice (24 hours)</li>
     * </ul>
     * 
     * <p>If email sending fails, the error is logged but no exception is thrown,
     * allowing graceful error handling in the calling service.
     * 
     * @param to the recipient's email address (must be valid format)
     * @param username the username for personalization in the email body
     * @param resetToken the unique UUID token for password reset verification
     */
    @Override
    public void sendPasswordResetEmail(String to, String username, String resetToken) {
        try {
            String resetLink = "http://localhost:8081/password/reset?token=" + resetToken;
            String resetLink2 = "http://10.134.178.165:8081/password/reset?token=" + resetToken;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("roometrixcompany@gmail.com");
            message.setTo(to);
            message.setSubject("Roometrix - Password Reset Request");
            message.setText(String.format(
                    "Hello %s,\n\n" +
                            "We received a request to reset your Roometrix account password.\n\n" +
                            "Click the link below to reset your password if you are on local host:\n%s\n\n" +
                            "Click the link below to reset your password if you are on the serverIP:\n%s\n\n" +
                            "If you did not request this, simply ignore this message.\n\n" +
                            "This link will expire in 24 hours.\n\n" +
                            "Best regards,\n" +
                            "The Roometrix Team",
                    username,
                    resetLink,
                    resetLink2
            ));

            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", to, e);
            // Don't throw exception to allow graceful error handling
        }
    }
}