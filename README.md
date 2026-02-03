# Système de Réservation de Terrains de Padel

Application web complète pour la gestion et la réservation de terrains de Padel, développée avec Spring Boot (backend) et Angular (frontend).

## 🎯 Fonctionnalités

### Pour les Adhérents
- ✅ Inscription et connexion sécurisée (JWT)
- ✅ Consultation des terrains disponibles
- ✅ Réservation de créneaux horaires
- ✅ Gestion de ses propres réservations
- ✅ Annulation de réservations

### Pour les Administrateurs
- ✅ Gestion des terrains (CRUD)
- ✅ Gestion des créneaux horaires
- ✅ Validation/Refus des réservations
- ✅ Gestion des utilisateurs
- ✅ Vue d'ensemble de toutes les réservations

## 🛠️ Technologies Utilisées

### Backend
- **Spring Boot 3.2.2** - Framework Java
- **Spring Security** - Authentification et autorisation
- **JWT (JSON Web Tokens)** - Gestion des sessions
- **Spring Data JPA** - Persistance des données
- **PostgreSQL** - Base de données
- **Lombok** - Réduction du code boilerplate
- **Maven** - Gestion des dépendances

### Frontend
- **Angular 17** - Framework frontend
- **TypeScript** - Langage de programmation
- **RxJS** - Programmation réactive
- **HTML5/CSS3** - Interface utilisateur moderne

## 📋 Prérequis

- **Java 17** ou supérieur
- **Node.js 18** ou supérieur
- **PostgreSQL 14** ou supérieur
- **Maven 3.8** ou supérieur
- **Angular CLI** (installé globalement)

## 🚀 Installation et Démarrage

### 1. Configuration de la Base de Données

Créez une base de données PostgreSQL :

```sql
CREATE DATABASE padel_db;
```

Modifiez le fichier `backend/src/main/resources/application.properties` avec vos informations :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/padel_db
spring.datasource.username=votre_username
spring.datasource.password=votre_password
```

### 2. Démarrage du Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Le backend sera accessible sur `http://localhost:8080`

### 3. Démarrage du Frontend

```bash
cd frontend
npm install
npm start
```

Le frontend sera accessible sur `http://localhost:4200`

## 📁 Structure du Projet

```
projetFrontBack/
├── backend/
│   ├── src/main/java/com/padel/reservation/
│   │   ├── controller/      # Contrôleurs REST
│   │   ├── dto/             # Objets de transfert de données
│   │   ├── model/           # Entités JPA
│   │   ├── repository/      # Repositories Spring Data
│   │   ├── security/        # Configuration de sécurité
│   │   └── service/         # Logique métier
│   └── src/main/resources/
│       └── application.properties
├── frontend/
│   ├── src/app/
│   │   ├── components/      # Composants Angular
│   │   ├── guards/          # Guards de navigation
│   │   ├── interceptors/    # Intercepteurs HTTP
│   │   ├── models/          # Modèles TypeScript
│   │   └── services/        # Services Angular
│   └── src/styles.css       # Styles globaux
└── README.md
```

## 🔐 Authentification

L'application utilise JWT pour l'authentification. Après connexion, le token est stocké dans le localStorage et automatiquement ajouté à chaque requête HTTP.

### Rôles disponibles :
- **ROLE_ADHERENT** - Utilisateur standard (par défaut à l'inscription)
- **ROLE_ADMIN** - Administrateur

## 📡 API Endpoints

### Authentification
- `POST /api/auth/register` - Inscription
- `POST /api/auth/login` - Connexion

### Terrains
- `GET /api/terrains` - Liste tous les terrains
- `GET /api/terrains/active` - Terrains disponibles
- `POST /api/terrains` - Créer un terrain (Admin)
- `PUT /api/terrains/{id}` - Modifier un terrain (Admin)
- `DELETE /api/terrains/{id}` - Supprimer un terrain (Admin)

### Créneaux
- `GET /api/creneaux` - Liste tous les créneaux
- `GET /api/creneaux/disponibles` - Créneaux disponibles
- `GET /api/creneaux/terrain/{id}/disponibles` - Créneaux disponibles par terrain
- `POST /api/creneaux` - Créer un créneau (Admin)
- `PUT /api/creneaux/{id}` - Modifier un créneau (Admin)
- `DELETE /api/creneaux/{id}` - Supprimer un créneau (Admin)

### Réservations
- `GET /api/reservations` - Liste toutes les réservations (Admin)
- `GET /api/reservations/utilisateur/{id}` - Réservations d'un utilisateur
- `POST /api/reservations` - Créer une réservation
- `PUT /api/reservations/{id}/statut` - Modifier le statut (Admin)
- `DELETE /api/reservations/{id}` - Annuler une réservation

## 🎨 Design

L'interface utilise un design moderne avec :
- Gradient violet/bleu vibrant
- Animations et transitions fluides
- Design responsive
- Cards avec effets hover
- Badges de statut colorés

## 🔧 Configuration Avancée

### Modifier le port du backend
Dans `application.properties` :
```properties
server.port=8080
```

### Modifier le port du frontend
Dans `angular.json`, section `serve` :
```json
"options": {
  "port": 4200
}
```

### Configuration JWT
Le secret JWT est défini dans `JwtUtils.java`. Pour la production, utilisez une variable d'environnement.

## 📝 Utilisation

### Pour un Adhérent :
1. S'inscrire via `/register`
2. Se connecter via `/login`
3. Consulter les terrains disponibles
4. Sélectionner un terrain et un créneau
5. Confirmer la réservation

### Pour un Administrateur :
1. Se connecter avec un compte admin
2. Accéder au panneau d'administration
3. Gérer les terrains, créneaux et réservations
4. Valider ou refuser les demandes de réservation

## 🐛 Dépannage

### Erreur de connexion à la base de données
- Vérifiez que PostgreSQL est démarré
- Vérifiez les credentials dans `application.properties`
- Vérifiez que la base de données `padel_db` existe

### Erreur CORS
- Le backend est configuré pour accepter les requêtes de toutes les origines
- Si nécessaire, modifiez `@CrossOrigin` dans les controllers

### Erreur 401 Unauthorized
- Vérifiez que le token JWT est valide
- Reconnectez-vous si le token a expiré

## 📄 Licence

Ce projet est développé dans un cadre académique.

## 👥 Auteur

Développé pour le projet de réservation de terrains de Padel.
