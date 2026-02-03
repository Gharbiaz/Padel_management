package com.padel.reservation.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "creneaux")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Creneau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCreneau;

    private LocalDateTime heureDebut;
    private LocalDateTime heureFin;

    @Builder.Default
    private Boolean disponible = true;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "id_terrain")
    private Terrain terrain;

    @JsonIgnore
    @OneToOne(mappedBy = "creneau")
    private Reservation reservation;
}
