package com.horovod.hub.service;

import com.horovod.hub.config.HorovodProperties;
import com.horovod.hub.domain.Booking;
import jakarta.annotation.PostConstruct;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final HorovodProperties properties;

    public EmailService(JavaMailSender mailSender, HorovodProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @PostConstruct
    public void validateAdminEmail() {
        if (!"julya.newfold@gmail.com".equals(properties.getAdminEmail())) {
            throw new IllegalStateException("Admin email must be julya.newfold@gmail.com");
        }
    }

    public void sendReservationRequestEmail(Booking booking) {
        if (!properties.isEmailEnabled()) {
            System.out.println("Email disabled. Would have sent to " + properties.getAdminEmail());
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(properties.getAdminEmail());
            message.setSubject("New Reservation Request");
            message.setText("New reservation request from: " + booking.getEmail() + " at " + booking.getDate() + " (" + booking.getStartTime() + " - " + booking.getEndTime() + ")");
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
