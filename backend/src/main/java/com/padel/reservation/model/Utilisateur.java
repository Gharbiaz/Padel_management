package com.padel.reservation.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "utilisateurs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    private Role role; // enum Role

    // Spécifique à l'Adhérent dans le diagramme
    private String telephone;

    @JsonIgnore
    @OneToMany(mappedBy = "adherent", cascade = CascadeType.ALL)
    private List<Reservation> reservations;
}
