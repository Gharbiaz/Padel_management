package com.padel.reservation.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "terrains")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Terrain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTerrain;

    private String nom;
    private String type;
    private Double prixHoraire;
    private String imageUrl;
    private String description;
    private String lieu;

    @Builder.Default
    private Double rating = 5.0;

    @Builder.Default
    private Boolean disponible = true;

    @JsonIgnore
    @OneToMany(mappedBy = "terrain", cascade = CascadeType.ALL)
    private List<Creneau> creneaux;

    @JsonIgnore
    @OneToMany(mappedBy = "terrain", cascade = CascadeType.ALL)
    private List<Reservation> reservations;
}
