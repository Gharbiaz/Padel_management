package com.padel.reservation.dto;

import com.padel.reservation.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtResponse {
    private String token;
    private Long id;
    private String email;
    private String nom;
    private String role;

    public JwtResponse(String token, Long id, String email, String nom, Role role) {
        this.token = token;
        this.id = id;
        this.email = email;
        this.nom = nom;
        this.role = role.name();
    }
}
