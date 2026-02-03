package com.padel.reservation.repository;

import com.padel.reservation.model.Terrain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TerrainRepository extends JpaRepository<Terrain, Long> {
    List<Terrain> findByDisponibleTrue();
}
