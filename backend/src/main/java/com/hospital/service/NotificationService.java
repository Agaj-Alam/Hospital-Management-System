package com.hospital.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendQueueNotification(String toEmail, String patientName, Integer currentQueueNumber) {
        if (toEmail == null || toEmail.isEmpty()) {
            logger.warn("No email provided for patient: {}", patientName);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Appointment Queue Update");
            message.setText("Dear " + patientName + ",\n\n" +
                    "Your appointment number is now within the next 20 patients. " +
                    "Specifically, you are currently number " + currentQueueNumber + " in the queue.\n\n" +
                    "Please be ready.\n\n" +
                    "Regards,\nMedCare HMS Team");
            
            mailSender.send(message);
            logger.info("Sent queue notification email to: {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send queue notification email to {}: {}", toEmail, e.getMessage());
        }
    }
}
