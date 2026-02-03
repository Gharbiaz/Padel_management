package com.padel.reservation.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    @Builder.Default
    private LocalDateTime dateReservation = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatutReservation statut = StatutReservation.EN_ATTENTE;

    @ManyToOne
    @JoinColumn(name = "id_adherent")
    private Utilisateur adherent;

    @OneToOne
    @JoinColumn(name = "id_creneau")
    private Creneau creneau;

    @ManyToOne
    @JoinColumn(name = "id_terrain")
    private Terrain terrain;
}
