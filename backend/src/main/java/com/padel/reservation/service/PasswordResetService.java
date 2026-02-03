package com.padel.reservation.service;

import com.padel.reservation.model.PasswordResetToken;
import com.padel.reservation.model.Utilisateur;
import com.padel.reservation.repository.PasswordResetTokenRepository;
import com.padel.reservation.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final int EXPIRATION_HOURS = 1;

    /**
     * Crée un token de réinitialisation et envoie l'email
     */
    @Transactional
    public void createPasswordResetToken(String email) {
        Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findByEmail(email);

        if (utilisateurOpt.isEmpty()) {
            // Pour des raisons de sécurité, ne pas révéler si l'email existe ou non
            // On fait comme si c'était un succès
            return;
        }

        Utilisateur utilisateur = utilisateurOpt.get();

        // Supprimer les anciens tokens de cet utilisateur
        tokenRepository.deleteByUtilisateur(utilisateur);

        // Créer un nouveau token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUtilisateur(utilisateur);
        resetToken.setCreatedDate(LocalDateTime.now());
        resetToken.setExpiryDate(LocalDateTime.now().plusHours(EXPIRATION_HOURS));
        resetToken.setUsed(false);

        tokenRepository.save(resetToken);

        // Envoyer l'email
        try {
            emailService.sendPasswordResetEmail(email, token);
        } catch (Exception e) {
            // Log l'erreur mais ne pas échouer silencieusement
            System.err.println("Erreur lors de l'envoi de l'email: " + e.getMessage());
            throw new RuntimeException("Impossible d'envoyer l'email de réinitialisation");
        }
    }

    /**
     * Valide un token de réinitialisation
     */
    public boolean validateToken(String token) {
        Optional<PasswordResetToken> resetTokenOpt = tokenRepository.findByToken(token);

        if (resetTokenOpt.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = resetTokenOpt.get();

        return !resetToken.isUsed() && !resetToken.isExpired();
    }

    /**
     * Réinitialise le mot de passe avec le token
     */
    @Transactional
    public void resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> resetTokenOpt = tokenRepository.findByToken(token);

        if (resetTokenOpt.isEmpty()) {
            throw new RuntimeException("Token invalide");
        }

        PasswordResetToken resetToken = resetTokenOpt.get();

        if (resetToken.isUsed()) {
            throw new RuntimeException("Ce token a déjà été utilisé");
        }

        if (resetToken.isExpired()) {
            throw new RuntimeException("Ce token a expiré");
        }

        // Mettre à jour le mot de passe
        Utilisateur utilisateur = resetToken.getUtilisateur();
        utilisateur.setMotDePasse(passwordEncoder.encode(newPassword));
        utilisateurRepository.save(utilisateur);

        // Marquer le token comme utilisé
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        // Envoyer email de confirmation
        try {
            emailService.sendPasswordChangedEmail(utilisateur.getEmail());
        } catch (Exception e) {
            // Log mais ne pas bloquer le processus
            System.err.println("Erreur lors de l'envoi de l'email de confirmation: " + e.getMessage());
        }
    }

    /**
     * Nettoie les tokens expirés (peut être appelé par un scheduler)
     */
    @Transactional
    public void cleanupExpiredTokens() {
        tokenRepository.deleteByExpiryDateBefore(LocalDateTime.now());
    }
}
