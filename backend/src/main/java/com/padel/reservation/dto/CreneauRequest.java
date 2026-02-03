package com.padel.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreneauRequest {
    private Long terrainId;
    private LocalDateTime heureDebut;
    private LocalDateTime heureFin;
}
