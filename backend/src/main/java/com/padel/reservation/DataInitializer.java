package com.padel.reservation;

import com.padel.reservation.model.*;
import com.padel.reservation.repository.CreneauRepository;
import com.padel.reservation.repository.ReservationRepository;
import com.padel.reservation.repository.TerrainRepository;
import com.padel.reservation.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TerrainRepository terrainRepository;
    private final CreneauRepository creneauRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(TerrainRepository terrainRepository,
            CreneauRepository creneauRepository,
            UtilisateurRepository utilisateurRepository,
            ReservationRepository reservationRepository,
            PasswordEncoder passwordEncoder) {
        this.terrainRepository = terrainRepository;
        this.creneauRepository = creneauRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Créer un administrateur par défaut si aucun n'existe
        Utilisateur admin;
        if (utilisateurRepository.findByEmail("admin@padel.com").isEmpty()) {
            admin = Utilisateur.builder()
                    .nom("Administrateur")
                    .email("admin@padel.com")
                    .motDePasse(passwordEncoder.encode("admin123"))
                    .role(Role.ROLE_ADMIN)
                    .telephone("27671316")
                    .build();
            utilisateurRepository.save(admin);
            System.out.println("Compte administrateur créé : admin@padel.com / admin123");
        } else {
            admin = utilisateurRepository.findByEmail("admin@padel.com").get();
        }

        if (terrainRepository.count() == 0) {
            // Créer Terrain 1
            Terrain terrain1 = Terrain.builder()
                    .nom("Court Central - Premium")
                    .type("Indoor WPT")
                    .prixHoraire(60.0)
                    .disponible(true)
                    .imageUrl("assets/images/court-central.jpg")
                    .description(
                            "L'expérience ultime sur notre court central certifié World Padel Tour. Éclairage LED haute performance et surface ultra-confort.")
                    .lieu("La Marsa, Tunis")
                    .rating(5.0)
                    .build();

            // Créer Terrain 2
            Terrain terrain2 = Terrain.builder()
                    .nom("Court Panoramique")
                    .type("Outdoor Elite")
                    .prixHoraire(45.0)
                    .disponible(true)
                    .imageUrl("assets/images/court-panoramique.jpg")
                    .description(
                            "Jouez sous le ciel de Tunis sur notre court panoramique. Une vue imprenable et une ambiance électrique pour vos matchs.")
                    .lieu("Gammarth, Tunis")
                    .rating(4.8)
                    .build();

            // Créer Terrain 3
            Terrain terrain3 = Terrain.builder()
                    .nom("Court Marsa")
                    .type("Indoor Pro")
                    .prixHoraire(50.0)
                    .disponible(true)
                    .imageUrl("assets/images/court-marsa.jpg")
                    .description(
                            "Un court polyvalent situé au cœur de la Marsa. Parfait pour les entraînements intensifs et les tournois amicaux.")
                    .lieu("Marsa Centre, Tunis")
                    .rating(4.9)
                    .build();

            terrainRepository.saveAll(Arrays.asList(terrain1, terrain2, terrain3));

            // Ajouter des créneaux et réservations
            createCreneauxAndReservationsForTerrain(terrain1, admin);
            createCreneauxAndReservationsForTerrain(terrain2, admin);
            createCreneauxAndReservationsForTerrain(terrain3, admin);

            System.out.println("Base de données initialisée avec des terrains et créneaux par défaut.");
        } else {
            // Update existing terrains with default image if missing
            terrainRepository.findAll().forEach(terrain -> {
                if (terrain.getImageUrl() == null || terrain.getImageUrl().isEmpty()) {
                    terrain.setImageUrl("assets/images/padel-court.png");
                    terrainRepository.save(terrain);
                }
                // Specific fix for Court Marsa
                if (terrain.getNom().equalsIgnoreCase("Court Marsa")) {
                    terrain.setImageUrl("assets/images/court-marsa.jpg");
                    terrain.setDescription(
                            "Un court polyvalent situé au cœur de la Marsa. Parfait pour les entraînements intensifs et les tournois amicaux.");
                    terrain.setLieu("Marsa Centre, Tunis");
                    terrain.setRating(4.9);
                    terrainRepository.save(terrain);
                }
                // Specific fix for Court Panoramique
                if (terrain.getNom().equalsIgnoreCase("Court Panoramique")) {
                    terrain.setImageUrl("assets/images/court-panoramique.jpg");
                    terrain.setDescription(
                            "Jouez sous le ciel de Tunis sur notre court panoramique. Une vue imprenable et une ambiance électrique pour vos matchs.");
                    terrain.setLieu("Gammarth, Tunis");
                    terrain.setRating(4.8);
                    terrainRepository.save(terrain);
                }
                // Specific fix for Court Central
                if (terrain.getNom().equalsIgnoreCase("Court Central - Premium")) {
                    terrain.setImageUrl("assets/images/court-central.jpg");
                    terrain.setDescription(
                            "L'expérience ultime sur notre court central certifié World Padel Tour. Éclairage LED haute performance.");
                    terrain.setLieu("La Marsa, Tunis");
                    terrain.setRating(5.0);
                    terrainRepository.save(terrain);
                }
            });

            // Check FOR EACH terrain if it has creneaux. If not, generate them.
            System.out.println("Vérification des créneaux pour tous les terrains...");
            terrainRepository.findAll().forEach(terrain -> {
                if (creneauRepository.findByTerrain(terrain).isEmpty()) {
                    System.out.println("Génération des créneaux pour le terrain : " + terrain.getNom());
                    createCreneauxAndReservationsForTerrain(terrain, admin);
                }
            });
        }
    }

    private void createCreneauxAndReservationsForTerrain(Terrain terrain, Utilisateur user) {
        // Use a fixed reference point or check for existence to avoid infinite
        // duplicates if run multiple times
        // preventing complexity, we just add for "tomorrow" relative to server start.
        LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);

        for (int i = 8; i <= 20; i += 2) {
            Creneau creneau = Creneau.builder()
                    .heureDebut(now.plusDays(1).withHour(i))
                    .heureFin(now.plusDays(1).withHour(i + 2))
                    .disponible(true)
                    .terrain(terrain)
                    .build();
            creneauRepository.save(creneau);

            // Create a reservation for the first slot of each terrain to show examples
            if (i == 10) {
                Reservation reservation = Reservation.builder()
                        .dateReservation(LocalDateTime.now())
                        .statut(StatutReservation.VALIDE)
                        .adherent(user)
                        .creneau(creneau)
                        .terrain(terrain)
                        .build();
                reservationRepository.save(reservation);

                // Mark creneau as unavailable
                creneau.setDisponible(false);
                creneauRepository.save(creneau);
            }
        }
    }
}
