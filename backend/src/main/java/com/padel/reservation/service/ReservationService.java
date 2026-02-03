package com.padel.reservation.service;

import com.padel.reservation.model.*;
import com.padel.reservation.repository.CreneauRepository;
import com.padel.reservation.repository.ReservationRepository;
import com.padel.reservation.repository.TerrainRepository;
import com.padel.reservation.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CreneauRepository creneauRepository;

    @Autowired
    private TerrainRepository terrainRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
    }

    public List<Reservation> getReservationsByUtilisateur(Long utilisateurId) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return reservationRepository.findByAdherent(utilisateur);
    }

    public List<Reservation> getReservationsByStatut(String statut) {
        try {
            StatutReservation enumStatut = StatutReservation.valueOf(statut);
            return reservationRepository.findByStatut(enumStatut);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Statut invalide : " + statut);
        }
    }

    @Transactional
    public Reservation createReservation(Long utilisateurId, Long creneauId, Long terrainId) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Creneau creneau = creneauRepository.findById(creneauId)
                .orElseThrow(() -> new RuntimeException("Créneau non trouvé"));

        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new RuntimeException("Terrain non trouvé"));

        if (!creneau.getDisponible()) {
            throw new RuntimeException("Ce créneau n'est pas disponible");
        }

        if (!terrain.getDisponible()) {
            throw new RuntimeException("Ce terrain n'est pas disponible");
        }

        // Marquer le créneau comme non disponible
        creneau.setDisponible(false);
        creneauRepository.save(creneau);

        Reservation reservation = Reservation.builder()
                .adherent(utilisateur)
                .creneau(creneau)
                .terrain(terrain)
                .dateReservation(LocalDateTime.now())
                .statut(StatutReservation.EN_ATTENTE)
                .build();

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation updateReservationStatut(Long reservationId, String nouveauStatut) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        try {
            StatutReservation enumStatut = StatutReservation.valueOf(nouveauStatut);
            reservation.setStatut(enumStatut);

            // Si la réservation est annulée ou refusée, libérer le créneau
            if (enumStatut == StatutReservation.ANNULE || enumStatut == StatutReservation.REFUSE) {
                Creneau creneau = reservation.getCreneau();
                creneau.setDisponible(true);
                creneauRepository.save(creneau);
            }
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Statut invalide : " + nouveauStatut);
        }

        return reservationRepository.save(reservation);
    }

    @Transactional
    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        // Libérer le créneau
        Creneau creneau = reservation.getCreneau();
        creneau.setDisponible(true);
        creneauRepository.save(creneau);

        reservationRepository.delete(reservation);
    }

    public List<Reservation> getReservationsByTerrain(Long terrainId) {
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new RuntimeException("Terrain non trouvé"));
        return reservationRepository.findByTerrain(terrain);
    }
}
