package com.padel.reservation.controller;

import com.padel.reservation.model.Terrain;
import com.padel.reservation.service.TerrainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/terrains")
public class TerrainController {

    @Autowired
    private TerrainService terrainService;

    @GetMapping
    public List<Terrain> getAllTerrains() {
        return terrainService.getAllTerrains();
    }

    @GetMapping("/active")
    public List<Terrain> getActiveTerrains() {
        return terrainService.getActiveTerrains();
    }

    @PostMapping("/fix-images")
    public ResponseEntity<?> fixImages() {
        List<Terrain> terrains = terrainService.getAllTerrains();
        String[] images = {
                "assets/images.jpeg",
                "assets/téléchargement.jpeg",
                "assets/téléchargement (1).jpeg"
        };

        for (int i = 0; i < terrains.size(); i++) {
            Terrain t = terrains.get(i);
            t.setImageUrl(images[i % images.length]);
            terrainService.saveTerrain(t);
        }
        return ResponseEntity.ok("Images mises à jour pour " + terrains.size() + " terrains");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Terrain> getTerrainById(@PathVariable Long id) {
        return terrainService.getTerrainById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Terrain createTerrain(@RequestBody Terrain terrain) {
        return terrainService.saveTerrain(terrain);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Terrain> updateTerrain(@PathVariable Long id, @RequestBody Terrain terrainDetails) {
        return terrainService.getTerrainById(id).map(terrain -> {
            terrain.setNom(terrainDetails.getNom());
            terrain.setType(terrainDetails.getType());
            terrain.setPrixHoraire(terrainDetails.getPrixHoraire());
            terrain.setDisponible(terrainDetails.getDisponible());
            return ResponseEntity.ok(terrainService.saveTerrain(terrain));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteTerrain(@PathVariable Long id) {
        terrainService.deleteTerrain(id);
        return ResponseEntity.ok().build();
    }
}
