# Architecture du Projet - Réservation de Terrains de Padel

## Vue d'ensemble

Ce document décrit l'architecture complète de l'application de réservation de terrains de Padel, développée avec une architecture **client-serveur** moderne utilisant **Spring Boot** pour le backend et **Angular** pour le frontend.

## Architecture Générale

```
┌─────────────────────────────────────────────────────────────┐
│                     FRONTEND (Angular)                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  Components  │  │   Services   │  │    Guards    │      │
│  │              │  │              │  │              │      │
│  │  - Login     │  │  - Auth      │  │  - Auth      │      │
│  │  - Register  │  │  - Terrain   │  │  - Admin     │      │
│  │  - Terrains  │  │  - Creneau   │  │              │      │
│  │  - Navbar    │  │  - Reserv.   │  │              │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│                           │                                  │
│                    HTTP + JWT Token                          │
└───────────────────────────┼──────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   BACKEND (Spring Boot)                      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ Controllers  │  │   Services   │  │ Repositories │      │
│  │              │  │              │  │              │      │
│  │  - Auth      │─▶│  - Auth      │─▶│  - User      │      │
│  │  - Terrain   │─▶│  - Terrain   │─▶│  - Terrain   │      │
│  │  - Creneau   │─▶│  - Creneau   │─▶│  - Creneau   │      │
│  │  - Reserv.   │─▶│  - Reserv.   │─▶│  - Reserv.   │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│                                              │               │
│  ┌──────────────────────────────────────────┼──────────┐    │
│  │         Spring Security + JWT            │          │    │
│  │  - JwtUtils                              │          │    │
│  │  - AuthTokenFilter                       │          │    │
│  │  - CustomUserDetailsService              │          │    │
│  │  - WebSecurityConfig                     │          │    │
│  └──────────────────────────────────────────┼──────────┘    │
└───────────────────────────────────────────────┼──────────────┘
                                                │
                                                ▼
                                    ┌────────────────────┐
                                    │    PostgreSQL      │
                                    │                    │
                                    │  - utilisateurs    │
                                    │  - terrains        │
                                    │  - creneaux        │
                                    │  - reservations    │
                                    └────────────────────┘
```

## Backend - Spring Boot

### 1. Couche Controller (Présentation)

Les controllers exposent les endpoints REST et gèrent les requêtes HTTP.

**Fichiers principaux :**
- `AuthController.java` - Authentification (login, register)
- `TerrainController.java` - Gestion des terrains
- `CreneauController.java` - Gestion des créneaux
- `ReservationController.java` - Gestion des réservations
- `UtilisateurController.java` - Gestion des utilisateurs

**Annotations utilisées :**
- `@RestController` - Définit un controller REST
- `@RequestMapping` - Définit le chemin de base
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` - Méthodes HTTP
- `@PreAuthorize` - Contrôle d'accès basé sur les rôles
- `@CrossOrigin` - Autorise les requêtes CORS

### 2. Couche Service (Logique Métier)

Les services contiennent la logique métier de l'application.

**Fichiers principaux :**
- `AuthService.java` - Logique d'authentification
- `TerrainService.java` - Logique de gestion des terrains
- `CreneauService.java` - Logique de gestion des créneaux
- `ReservationService.java` - Logique de gestion des réservations
- `UtilisateurService.java` - Logique de gestion des utilisateurs

**Responsabilités :**
- Validation des données
- Logique métier complexe
- Transactions
- Gestion des erreurs

### 3. Couche Repository (Accès aux Données)

Les repositories gèrent l'accès à la base de données via Spring Data JPA.

**Fichiers principaux :**
- `UtilisateurRepository.java`
- `TerrainRepository.java`
- `CreneauRepository.java`
- `ReservationRepository.java`

**Méthodes automatiques :**
- `findAll()`, `findById()`, `save()`, `delete()`
- Méthodes personnalisées basées sur les noms (ex: `findByEmail()`)

### 4. Couche Model (Entités)

Les modèles représentent les tables de la base de données.

**Entités principales :**

#### Utilisateur
```java
- id (Long)
- nom (String)
- email (String) - unique
- motDePasse (String) - hashé
- telephone (String)
- role (String) - ROLE_ADMIN ou ROLE_ADHERENT
- reservations (List<Reservation>)
```

#### Terrain
```java
- idTerrain (Long)
- nom (String)
- type (String)
- prixHoraire (Double)
- disponible (Boolean)
- creneaux (List<Creneau>)
- reservations (List<Reservation>)
```

#### Creneau
```java
- idCreneau (Long)
- heureDebut (LocalDateTime)
- heureFin (LocalDateTime)
- disponible (Boolean)
- terrain (Terrain)
- reservation (Reservation)
```

#### Reservation
```java
- idReservation (Long)
- dateReservation (LocalDateTime)
- statut (String) - EN_ATTENTE, VALIDE, REFUSE, ANNULE
- adherent (Utilisateur)
- creneau (Creneau)
- terrain (Terrain)
```

### 5. Sécurité (Spring Security + JWT)

**Composants de sécurité :**

#### JwtUtils
- Génération de tokens JWT
- Validation des tokens
- Extraction des informations du token

#### AuthTokenFilter
- Intercepte chaque requête HTTP
- Vérifie la présence et la validité du token JWT
- Authentifie l'utilisateur

#### CustomUserDetailsService
- Charge les détails de l'utilisateur depuis la base de données
- Utilisé par Spring Security pour l'authentification

#### WebSecurityConfig
- Configuration globale de la sécurité
- Définit les endpoints publics/protégés
- Configure les filtres de sécurité
- Active `@PreAuthorize` avec `@EnableMethodSecurity`

**Flux d'authentification :**
1. L'utilisateur envoie email + mot de passe
2. Le backend vérifie les credentials
3. Si valide, génère un token JWT
4. Le token est renvoyé au client
5. Le client stocke le token (localStorage)
6. Chaque requête suivante inclut le token dans l'en-tête `Authorization: Bearer {token}`

### 6. DTOs (Data Transfer Objects)

Les DTOs sont utilisés pour transférer des données entre le client et le serveur.

**DTOs principaux :**
- `LoginRequest` - Email + password
- `RegisterRequest` - Données d'inscription
- `JwtResponse` - Token + informations utilisateur
- `TerrainRequest` - Données de terrain
- `CreneauRequest` - Données de créneau
- `ReservationRequest` - Données de réservation
- `UpdateStatutRequest` - Mise à jour du statut

## Frontend - Angular

### 1. Composants (Components)

Les composants gèrent l'interface utilisateur et l'interaction avec l'utilisateur.

**Composants principaux :**

#### LoginComponent
- Formulaire de connexion
- Gestion des erreurs
- Redirection après connexion

#### RegisterComponent
- Formulaire d'inscription
- Validation des mots de passe
- Messages de succès/erreur

#### TerrainListComponent
- Affichage des terrains disponibles
- Sélection de terrain et créneau
- Création de réservation

#### NavbarComponent
- Navigation principale
- Affichage conditionnel selon le rôle
- Bouton de déconnexion

### 2. Services

Les services gèrent la communication avec le backend et la logique métier.

**Services principaux :**

#### AuthService
- Gestion de l'authentification
- Stockage du token JWT
- Vérification de l'état de connexion
- Gestion des rôles

#### TerrainService
- CRUD des terrains
- Communication avec l'API terrains

#### CreneauService
- CRUD des créneaux
- Récupération des créneaux disponibles

#### ReservationService
- CRUD des réservations
- Filtrage par utilisateur/statut

### 3. Guards (Gardes de Navigation)

Les guards protègent les routes et contrôlent l'accès.

#### AuthGuard
- Vérifie si l'utilisateur est connecté
- Redirige vers `/login` si non connecté

#### AdminGuard
- Vérifie si l'utilisateur est admin
- Redirige vers `/` si non admin

### 4. Interceptors

#### JwtInterceptor
- Intercepte toutes les requêtes HTTP sortantes
- Ajoute automatiquement le token JWT dans l'en-tête `Authorization`

### 5. Models (Modèles TypeScript)

Interfaces TypeScript correspondant aux entités backend :
- `Utilisateur`
- `Terrain`
- `Creneau`
- `Reservation`
- `LoginRequest`, `RegisterRequest`, `JwtResponse`

### 6. Routing

Configuration des routes avec protection :
```typescript
/login           - Public
/register        - Public
/terrains        - Protégé (AuthGuard)
/mes-reservations - Protégé (AuthGuard)
/admin           - Protégé (AdminGuard)
```

## Base de Données - PostgreSQL

### Schéma de la Base de Données

```sql
utilisateurs
├── id (PK)
├── nom
├── email (UNIQUE)
├── mot_de_passe
├── telephone
└── role

terrains
├── id_terrain (PK)
├── nom
├── type
├── prix_horaire
└── disponible

creneaux
├── id_creneau (PK)
├── heure_debut
├── heure_fin
├── disponible
└── id_terrain (FK → terrains)

reservations
├── id_reservation (PK)
├── date_reservation
├── statut
├── id_adherent (FK → utilisateurs)
├── id_creneau (FK → creneaux)
└── id_terrain (FK → terrains)
```

### Relations

- **Utilisateur ↔ Reservation** : One-to-Many (un utilisateur peut avoir plusieurs réservations)
- **Terrain ↔ Creneau** : One-to-Many (un terrain a plusieurs créneaux)
- **Terrain ↔ Reservation** : One-to-Many (un terrain peut avoir plusieurs réservations)
- **Creneau ↔ Reservation** : One-to-One (un créneau ne peut avoir qu'une réservation)

## Flux de Données

### Exemple : Création d'une Réservation

1. **Frontend** : L'utilisateur sélectionne un terrain et un créneau
2. **Frontend** : Clique sur "Confirmer la réservation"
3. **Frontend** : `ReservationService.createReservation()` envoie une requête POST
4. **Interceptor** : Ajoute le token JWT à la requête
5. **Backend** : `AuthTokenFilter` valide le token
6. **Backend** : `ReservationController.createReservation()` reçoit la requête
7. **Backend** : `ReservationService.createReservation()` valide et crée la réservation
8. **Backend** : `ReservationRepository.save()` enregistre en base de données
9. **Backend** : Retourne la réservation créée
10. **Frontend** : Affiche un message de succès et rafraîchit la liste

## Sécurité

### Mesures de Sécurité Implémentées

1. **Authentification JWT**
   - Tokens signés avec une clé secrète
   - Expiration des tokens
   - Stockage sécurisé côté client

2. **Hachage des Mots de Passe**
   - BCrypt pour le hachage
   - Salt automatique

3. **Contrôle d'Accès Basé sur les Rôles (RBAC)**
   - `@PreAuthorize` pour les endpoints sensibles
   - Guards côté frontend

4. **Protection CSRF**
   - Désactivé pour l'API REST (stateless)

5. **CORS**
   - Configuré pour accepter les requêtes du frontend

## Bonnes Pratiques Appliquées

1. **Séparation des Responsabilités**
   - Architecture en couches (Controller → Service → Repository)
   
2. **DRY (Don't Repeat Yourself)**
   - Services réutilisables
   - Composants modulaires

3. **Gestion des Erreurs**
   - Try-catch dans les services
   - Messages d'erreur clairs

4. **Validation des Données**
   - Validation côté backend
   - Validation côté frontend

5. **Code Propre**
   - Noms de variables explicites
   - Commentaires pertinents
   - Formatage cohérent

## Évolutions Possibles

1. **Fonctionnalités**
   - Système de paiement en ligne
   - Notifications par email
   - Historique des réservations
   - Système de notation des terrains
   - Réservations récurrentes

2. **Technique**
   - Tests unitaires et d'intégration
   - CI/CD avec GitHub Actions
   - Dockerisation de l'application
   - Déploiement sur le cloud
   - Monitoring et logs centralisés

3. **UX/UI**
   - Application mobile (React Native / Flutter)
   - Mode sombre
   - Internationalisation (i18n)
   - Accessibilité (WCAG)

## Conclusion

Cette architecture moderne et scalable permet une maintenance facile et des évolutions futures. La séparation claire entre frontend et backend facilite le travail en équipe et permet de faire évoluer chaque partie indépendamment.
