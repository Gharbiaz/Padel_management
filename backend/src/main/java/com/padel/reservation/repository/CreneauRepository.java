package com.padel.reservation.repository;

import com.padel.reservation.model.Creneau;
import com.padel.reservation.model.Terrain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CreneauRepository extends JpaRepository<Creneau, Long> {
    List<Creneau> findByTerrain(Terrain terrain);

    List<Creneau> findByDisponible(Boolean disponible);

    List<Creneau> findByTerrainAndDisponible(Terrain terrain, Boolean disponible);
}
