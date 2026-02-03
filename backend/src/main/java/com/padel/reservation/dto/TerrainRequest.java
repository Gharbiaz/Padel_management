package com.padel.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TerrainRequest {
    private String nom;
    private String type;
    private Double prixHoraire;
}
