package com.taskflow.api.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${app.password-reset.from-email:noreply@taskflow.app}")
    private String fromEmail;

    @Value("${app.password-reset.expiration-minutes:15}")
    private long expirationMinutes;

    public void sendPasswordResetEmail(String toEmail, String userName, String rawResetToken, Long userId) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || mailHost == null || mailHost.isBlank()) {
            log.warn("SMTP is not configured (MAIL_HOST empty). Password reset email was not sent for userId={}.", userId);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("TaskFlow - Password Reset Request");
        message.setText(
                "Hello " + (userName != null && !userName.isBlank() ? userName : "there") + ",\n\n"
                        + "We received a request to reset your TaskFlow password.\n\n"
                        + "Your password reset token is:\n"
                        + rawResetToken + "\n\n"
                        + "This token expires in " + expirationMinutes + " minutes.\n"
                        + "If you did not request a password reset, you can safely ignore this email.\n\n"
                        + "- The TaskFlow Team"
        );

        try {
            mailSender.send(message);
            log.info("Password reset email sent for userId={}", userId);
        } catch (MailException ex) {
            log.error("Failed to send password reset email for userId={}: {}", userId, ex.getMessage());
        }
    }
}
