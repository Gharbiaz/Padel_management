package com.padel.reservation.controller;

import com.padel.reservation.dto.JwtResponse;
import com.padel.reservation.dto.LoginRequest;
import com.padel.reservation.dto.RegisterRequest;
import com.padel.reservation.dto.ForgotPasswordRequest;
import com.padel.reservation.dto.ResetPasswordRequest;
import com.padel.reservation.service.PasswordResetService;
import com.padel.reservation.model.Role;
import com.padel.reservation.model.Utilisateur;
import com.padel.reservation.repository.UtilisateurRepository;
import com.padel.reservation.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UtilisateurRepository utilisateurRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    PasswordResetService passwordResetService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        Utilisateur user = utilisateurRepository.findByEmail(loginRequest.getEmail()).get();

        return ResponseEntity.ok(new JwtResponse(jwt, user.getId(), user.getEmail(), user.getNom(), user.getRole()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest signUpRequest) {
        if (utilisateurRepository.findByEmail(signUpRequest.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Email is already in use!");
        }

        // Create new user's account
        Utilisateur user = Utilisateur.builder()
                .nom(signUpRequest.getNom())
                .email(signUpRequest.getEmail())
                .motDePasse(encoder.encode(signUpRequest.getPassword()))
                .telephone(signUpRequest.getTelephone())
                .role(Role.ROLE_ADHERENT) // Par défaut
                .build();

        utilisateurRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            passwordResetService.createPasswordResetToken(request.getEmail());
            return ResponseEntity.ok("Si cet email existe, un lien de réinitialisation a été envoyé.");
        } catch (Exception e) {
            // Ne pas révéler si l'email existe ou non pour des raisons de sécurité
            return ResponseEntity.ok("Si cet email existe, un lien de réinitialisation a été envoyé.");
        }
    }

    @GetMapping("/validate-token/{token}")
    public ResponseEntity<?> validateToken(@PathVariable String token) {
        boolean isValid = passwordResetService.validateToken(token);
        if (isValid) {
            return ResponseEntity.ok("Token valide");
        } else {
            return ResponseEntity.badRequest().body("Token invalide ou expiré");
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok("Mot de passe réinitialisé avec succès!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
