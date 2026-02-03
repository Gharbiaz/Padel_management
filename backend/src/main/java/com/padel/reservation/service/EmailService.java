package com.padel.reservation.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Envoie un email de réinitialisation de mot de passe
     */
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        String resetLink = "http://localhost:4200/reset-password/" + resetToken;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Réinitialisation de votre mot de passe - Padel Reservation");

        String emailBody = "Bonjour,\n\n" +
                "Vous avez demandé la réinitialisation de votre mot de passe.\n\n" +
                "Cliquez sur le lien suivant pour réinitialiser votre mot de passe:\n" +
                resetLink + "\n\n" +
                "Ce lien expire dans 1 heure.\n\n" +
                "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
                "Cordialement,\n" +
                "L'équipe Padel Reservation";

        message.setText(emailBody);

        mailSender.send(message);
    }

    /**
     * Envoie un email de confirmation après changement de mot de passe
     */
    public void sendPasswordChangedEmail(String toEmail) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Votre mot de passe a été modifié - Padel Reservation");

        String emailBody = "Bonjour,\n\n" +
                "Votre mot de passe a été modifié avec succès.\n\n" +
                "Si vous n'êtes pas à l'origine de cette modification, " +
                "veuillez contacter immédiatement notre support.\n\n" +
                "Cordialement,\n" +
                "L'équipe Padel Reservation";

        message.setText(emailBody);

        mailSender.send(message);
    }
}
