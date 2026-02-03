package com.padel.reservation.service;

import com.padel.reservation.dto.JwtResponse;
import com.padel.reservation.dto.LoginRequest;
import com.padel.reservation.dto.RegisterRequest;
import com.padel.reservation.model.Role;
import com.padel.reservation.model.Utilisateur;
import com.padel.reservation.repository.UtilisateurRepository;
import com.padel.reservation.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    public JwtResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()));

        String jwt = jwtUtils.generateJwtToken(authentication);
        Utilisateur user = utilisateurRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return new JwtResponse(jwt, user.getId(), user.getEmail(), user.getNom(), user.getRole());
    }

    public String register(RegisterRequest registerRequest) {
        if (utilisateurRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé");
        }

        Utilisateur user = Utilisateur.builder()
                .nom(registerRequest.getNom())
                .email(registerRequest.getEmail())
                .motDePasse(passwordEncoder.encode(registerRequest.getPassword()))
                .telephone(registerRequest.getTelephone())
                .role(Role.ROLE_ADHERENT)
                .build();

        utilisateurRepository.save(user);
        return "Utilisateur enregistré avec succès";
    }
}
