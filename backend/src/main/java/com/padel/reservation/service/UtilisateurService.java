package com.padel.reservation.service;

import com.padel.reservation.model.Role;
import com.padel.reservation.model.Utilisateur;
import com.padel.reservation.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur getUtilisateurById(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    public Utilisateur getUtilisateurByEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    public List<Utilisateur> getUtilisateursByRole(String role) {
        try {
            Role enumRole = Role.valueOf(role);
            return utilisateurRepository.findByRole(enumRole);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Rôle invalide : " + role);
        }
    }

    public Utilisateur updateUtilisateur(Long id, String nom, String telephone) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (nom != null && !nom.isEmpty()) {
            utilisateur.setNom(nom);
        }
        if (telephone != null && !telephone.isEmpty()) {
            utilisateur.setTelephone(telephone);
        }

        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur updateRole(Long id, String nouveauRole) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        try {
            Role enumRole = Role.valueOf(nouveauRole);
            utilisateur.setRole(enumRole);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Rôle invalide : " + nouveauRole);
        }
        return utilisateurRepository.save(utilisateur);
    }

    public void deleteUtilisateur(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        utilisateurRepository.delete(utilisateur);
    }

    public Utilisateur changePassword(Long id, String ancienMotDePasse, String nouveauMotDePasse) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (!passwordEncoder.matches(ancienMotDePasse, utilisateur.getMotDePasse())) {
            throw new RuntimeException("Ancien mot de passe incorrect");
        }

        utilisateur.setMotDePasse(passwordEncoder.encode(nouveauMotDePasse));
        return utilisateurRepository.save(utilisateur);
    }
}
