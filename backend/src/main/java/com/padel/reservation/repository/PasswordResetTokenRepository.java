package com.padel.reservation.repository;

import com.padel.reservation.model.PasswordResetToken;
import com.padel.reservation.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUtilisateur(Utilisateur utilisateur);

    void deleteByExpiryDateBefore(LocalDateTime date);
}
