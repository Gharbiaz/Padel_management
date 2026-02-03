package com.padel.reservation.service;

import com.padel.reservation.dto.StatisticsDTO;
import com.padel.reservation.model.StatutReservation;
import com.padel.reservation.repository.CreneauRepository;
import com.padel.reservation.repository.ReservationRepository;
import com.padel.reservation.repository.TerrainRepository;
import com.padel.reservation.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatisticsService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private TerrainRepository terrainRepository;

    @Autowired
    private CreneauRepository creneauRepository;

    public StatisticsDTO getDashboardStatistics() {
        long totalReservations = reservationRepository.count();
        long pendingReservations = reservationRepository.countByStatut(StatutReservation.EN_ATTENTE);
        long approvedReservations = reservationRepository.countByStatut(StatutReservation.VALIDE);
        long rejectedReservations = reservationRepository.countByStatut(StatutReservation.REFUSE);
        long cancelledReservations = reservationRepository.countByStatut(StatutReservation.ANNULE);

        long totalUsers = utilisateurRepository.count();
        long totalCourts = terrainRepository.count();
        long totalTimeSlots = creneauRepository.count();

        // Calculate revenue from approved reservations
        double totalRevenue = reservationRepository.findAll().stream()
                .filter(r -> r.getStatut() == StatutReservation.VALIDE)
                .mapToDouble(r -> r.getTerrain() != null ? r.getTerrain().getPrixHoraire() : 0.0)
                .sum();

        // Count users with at least one reservation
        long activeUsers = reservationRepository.findAll().stream()
                .map(r -> r.getAdherent().getId())
                .distinct()
                .count();

        return StatisticsDTO.builder()
                .totalReservations(totalReservations)
                .pendingReservations(pendingReservations)
                .approvedReservations(approvedReservations)
                .rejectedReservations(rejectedReservations)
                .cancelledReservations(cancelledReservations)
                .totalUsers(totalUsers)
                .totalCourts(totalCourts)
                .totalTimeSlots(totalTimeSlots)
                .totalRevenue(totalRevenue)
                .activeUsers(activeUsers)
                .build();
    }
}
