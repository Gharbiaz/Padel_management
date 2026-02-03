package com.padel.reservation.service;

import com.padel.reservation.model.Creneau;
import com.padel.reservation.model.Terrain;
import com.padel.reservation.repository.CreneauRepository;
import com.padel.reservation.repository.TerrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CreneauService {

    @Autowired
    private CreneauRepository creneauRepository;

    @Autowired
    private com.padel.reservation.repository.ReservationRepository reservationRepository;

    @Autowired
    private TerrainRepository terrainRepository;

    public List<Creneau> getAllCreneaux() {
        return creneauRepository.findAll();
    }

    public Creneau getCreneauById(Long id) {
        return creneauRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Créneau non trouvé"));
    }

    public List<Creneau> getCreneauxByTerrain(Long terrainId) {
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new RuntimeException("Terrain non trouvé"));
        return creneauRepository.findByTerrain(terrain);
    }

    public List<Creneau> getCreneauxDisponibles() {
        return creneauRepository.findByDisponible(true);
    }

    public List<Creneau> getCreneauxDisponiblesByTerrain(Long terrainId) {
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new RuntimeException("Terrain non trouvé"));
        return creneauRepository.findByTerrainAndDisponible(terrain, true);
    }

    public Creneau createCreneau(Long terrainId, LocalDateTime heureDebut, LocalDateTime heureFin) {
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new RuntimeException("Terrain non trouvé"));

        if (heureDebut.isAfter(heureFin)) {
            throw new RuntimeException("L'heure de début doit être avant l'heure de fin");
        }

        Creneau creneau = Creneau.builder()
                .terrain(terrain)
                .heureDebut(heureDebut)
                .heureFin(heureFin)
                .disponible(true)
                .build();

        return creneauRepository.save(creneau);
    }

    public Creneau updateCreneau(Long id, LocalDateTime heureDebut, LocalDateTime heureFin, Boolean disponible) {
        Creneau creneau = creneauRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Créneau non trouvé"));

        if (heureDebut != null && heureFin != null && heureDebut.isAfter(heureFin)) {
            throw new RuntimeException("L'heure de début doit être avant l'heure de fin");
        }

        if (heureDebut != null) {
            creneau.setHeureDebut(heureDebut);
        }
        if (heureFin != null) {
            creneau.setHeureFin(heureFin);
        }
        if (disponible != null) {
            creneau.setDisponible(disponible);
        }

        return creneauRepository.save(creneau);
    }

    public void deleteCreneau(Long id) {
        Creneau creneau = creneauRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Créneau non trouvé"));

        // If reserved, delete the associated reservation first
        if (!creneau.getDisponible()) {
            // Find reservation associated with this creneau (assuming OneToOne mapping in
            // model but mappedBy in Creneau logic might differ, checking repo)
            // Ideally we should have a bidirectional link or repo lookup.
            // Since Reservation owns the relationship (OneToOne with JoinColumn), we need
            // to find it via repository.
            // However, ReservationRepository is not injected yet. I'll add it.

            // Simple approach: Delete via repository query or if bidirectional
            // Assuming we added ReservationRepository injection above.

            List<com.padel.reservation.model.Reservation> reservations = reservationRepository
                    .findByTerrain(creneau.getTerrain());
            // Inefficient but lets find the one for this creneau
            reservations.stream()
                    .filter(r -> r.getCreneau().getIdCreneau().equals(id))
                    .forEach(r -> reservationRepository.delete(r));
        }

        creneauRepository.delete(creneau);
    }
}
