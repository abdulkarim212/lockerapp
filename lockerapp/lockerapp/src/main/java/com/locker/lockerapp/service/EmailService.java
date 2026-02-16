package com.locker.lockerapp.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to,
                          String lockerNumbers,
                          String password) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Booking Locker Berhasil");

        message.setText(
                "Booking Anda berhasil.\n\n" +
                        "Locker: " + lockerNumbers + "\n" +
                        "Password: " + password + "\n\n" +
                        "Password hanya bisa digunakan 2 kali."
        );

        mailSender.send(message);
    }
}
