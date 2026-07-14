package com.horovod.hub.service;

import com.horovod.hub.config.HorovodProperties;
import com.horovod.hub.domain.Booking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private HorovodProperties properties;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        properties = new HorovodProperties();
        emailService = new EmailService(mailSender, properties);
    }

    @Test
    void sendReservationRequestEmail_sendsToJulyaIfConfiguredIncorrectly() {
        properties.setAdminEmail("wrong@email.com");
        properties.setEmailEnabled(true);

        Booking booking = new Booking();
        booking.setEmail("user@example.com");
        booking.setDate("2023-10-27");
        booking.setStartTime("10:00");
        booking.setEndTime("12:00");

        emailService.sendReservationRequestEmail(booking);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertEquals("julya.newfold@gmail.com", sentMessage.getTo()[0]);
    }

    @Test
    void sendReservationRequestEmail_sendsIfEnabled() {
        properties.setAdminEmail("julya.newfold@gmail.com");
        properties.setEmailEnabled(true);

        Booking booking = new Booking();
        booking.setEmail("user@example.com");
        booking.setDate("2023-10-27");
        booking.setStartTime("10:00");
        booking.setEndTime("12:00");

        emailService.sendReservationRequestEmail(booking);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertEquals("julya.newfold@gmail.com", sentMessage.getTo()[0]);
        assertEquals("New Reservation Request", sentMessage.getSubject());
        assertEquals("New reservation request from: user@example.com at 2023-10-27 (10:00 - 12:00)", sentMessage.getText());
    }
}
