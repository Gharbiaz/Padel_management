package com.padel.reservation.controller;

import com.padel.reservation.dto.CreneauRequest;
import com.padel.reservation.model.Creneau;
import com.padel.reservation.service.CreneauService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/creneaux")
public class CreneauController {

    @Autowired
    private CreneauService creneauService;

    @GetMapping
    public ResponseEntity<List<Creneau>> getAllCreneaux() {
        return ResponseEntity.ok(creneauService.getAllCreneaux());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Creneau> getCreneauById(@PathVariable Long id) {
        return ResponseEntity.ok(creneauService.getCreneauById(id));
    }

    @GetMapping("/terrain/{terrainId}")
    public ResponseEntity<List<Creneau>> getCreneauxByTerrain(@PathVariable Long terrainId) {
        return ResponseEntity.ok(creneauService.getCreneauxByTerrain(terrainId));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<Creneau>> getCreneauxDisponibles() {
        return ResponseEntity.ok(creneauService.getCreneauxDisponibles());
    }

    @GetMapping("/terrain/{terrainId}/disponibles")
    public ResponseEntity<List<Creneau>> getCreneauxDisponiblesByTerrain(@PathVariable Long terrainId) {
        return ResponseEntity.ok(creneauService.getCreneauxDisponiblesByTerrain(terrainId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCreneau(@RequestBody CreneauRequest request) {
        try {
            Creneau creneau = creneauService.createCreneau(
                    request.getTerrainId(),
                    request.getHeureDebut(),
                    request.getHeureFin());
            return ResponseEntity.ok(creneau);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCreneau(
            @PathVariable Long id,
            @RequestBody CreneauRequest request) {
        try {
            Creneau creneau = creneauService.updateCreneau(
                    id,
                    request.getHeureDebut(),
                    request.getHeureFin(),
                    null);
            return ResponseEntity.ok(creneau);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCreneau(@PathVariable Long id) {
        try {
            creneauService.deleteCreneau(id);
            return ResponseEntity.ok("Créneau supprimé avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
