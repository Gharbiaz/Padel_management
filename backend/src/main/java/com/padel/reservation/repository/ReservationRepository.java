package com.padel.reservation.repository;

import com.padel.reservation.model.Reservation;
import com.padel.reservation.model.StatutReservation;
import com.padel.reservation.model.Terrain;
import com.padel.reservation.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByAdherent(Utilisateur adherent);

    List<Reservation> findByStatut(StatutReservation statut);

    long countByStatut(StatutReservation statut);

    List<Reservation> findByTerrain(Terrain terrain);
}
