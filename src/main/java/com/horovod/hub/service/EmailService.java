package com.horovod.hub.service;

import com.horovod.hub.config.HorovodProperties;
import com.horovod.hub.domain.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;
    private final HorovodProperties properties;

    public EmailService(JavaMailSender mailSender, HorovodProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    public void sendReservationRequestEmail(Booking booking) {
        if (!properties.isEmailEnabled()) {
            System.out.println("Email disabled. Would have sent to julya.newfold@gmail.com");
            return;
        }

        String toEmail = properties.getAdminEmail();
        if (!"julya.newfold@gmail.com".equals(toEmail)) {
            System.err.println("Warning: Admin email is incorrectly configured as " + toEmail + ". Forcing to julya.newfold@gmail.com");
            toEmail = "julya.newfold@gmail.com";
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("New Reservation Request");
            message.setText("New reservation request from: " + booking.getEmail() + " at " + booking.getDate() + " (" + booking.getStartTime() + " - " + booking.getEndTime() + ")");
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send reservation request email to {}: {}", toEmail, e.getMessage());
        }
    }
}
