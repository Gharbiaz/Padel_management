# Guide de Test avec Postman - API Padel Reservation

Ce document fournit des exemples de requêtes Postman pour tester l'API.

## Configuration Postman

### Variables d'environnement
Créez un environnement Postman avec les variables suivantes :
- `baseUrl` : `http://localhost:8080`
- `token` : (sera rempli automatiquement après login)

## 1. Authentification

### 1.1 Inscription (Register)

**Endpoint:** `POST {{baseUrl}}/api/auth/register`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "nom": "Jean Dupont",
  "email": "jean.dupont@email.com",
  "password": "password123",
  "telephone": "+216 12 345 678"
}
```

**Réponse attendue:**
```
User registered successfully!
```

### 1.2 Connexion (Login)

**Endpoint:** `POST {{baseUrl}}/api/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "email": "jean.dupont@email.com",
  "password": "password123"
}
```

**Réponse attendue:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "jean.dupont@email.com",
  "role": "ROLE_ADHERENT"
}
```

**Script Post-Response (Tests):**
```javascript
// Sauvegarder le token automatiquement
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("token", jsonData.token);
}
```

## 2. Terrains

### 2.1 Lister tous les terrains

**Endpoint:** `GET {{baseUrl}}/api/terrains`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Réponse attendue:**
```json
[
  {
    "idTerrain": 1,
    "nom": "Terrain Central",
    "type": "Couvert",
    "prixHoraire": 50.0,
    "disponible": true
  }
]
```

### 2.2 Lister les terrains disponibles

**Endpoint:** `GET {{baseUrl}}/api/terrains/active`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 2.3 Créer un terrain (Admin uniquement)

**Endpoint:** `POST {{baseUrl}}/api/terrains`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "nom": "Terrain VIP",
  "type": "Extérieur",
  "prixHoraire": 75.0,
  "disponible": true
}
```

### 2.4 Modifier un terrain (Admin uniquement)

**Endpoint:** `PUT {{baseUrl}}/api/terrains/1`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "nom": "Terrain Central Premium",
  "type": "Couvert",
  "prixHoraire": 60.0,
  "disponible": true
}
```

### 2.5 Supprimer un terrain (Admin uniquement)

**Endpoint:** `DELETE {{baseUrl}}/api/terrains/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

## 3. Créneaux

### 3.1 Lister tous les créneaux

**Endpoint:** `GET {{baseUrl}}/api/creneaux`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 3.2 Lister les créneaux disponibles

**Endpoint:** `GET {{baseUrl}}/api/creneaux/disponibles`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 3.3 Lister les créneaux disponibles pour un terrain

**Endpoint:** `GET {{baseUrl}}/api/creneaux/terrain/1/disponibles`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 3.4 Créer un créneau (Admin uniquement)

**Endpoint:** `POST {{baseUrl}}/api/creneaux`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "terrainId": 1,
  "heureDebut": "2024-02-15T10:00:00",
  "heureFin": "2024-02-15T11:30:00"
}
```

### 3.5 Modifier un créneau (Admin uniquement)

**Endpoint:** `PUT {{baseUrl}}/api/creneaux/1`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "heureDebut": "2024-02-15T14:00:00",
  "heureFin": "2024-02-15T15:30:00"
}
```

### 3.6 Supprimer un créneau (Admin uniquement)

**Endpoint:** `DELETE {{baseUrl}}/api/creneaux/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

## 4. Réservations

### 4.1 Lister toutes les réservations (Admin uniquement)

**Endpoint:** `GET {{baseUrl}}/api/reservations`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 4.2 Récupérer une réservation par ID

**Endpoint:** `GET {{baseUrl}}/api/reservations/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 4.3 Lister les réservations d'un utilisateur

**Endpoint:** `GET {{baseUrl}}/api/reservations/utilisateur/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 4.4 Lister les réservations par statut (Admin uniquement)

**Endpoint:** `GET {{baseUrl}}/api/reservations/statut/EN_ATTENTE`

**Headers:**
```
Authorization: Bearer {{token}}
```

**Statuts possibles:**
- `EN_ATTENTE`
- `VALIDE`
- `REFUSE`
- `ANNULE`

### 4.5 Lister les réservations par terrain

**Endpoint:** `GET {{baseUrl}}/api/reservations/terrain/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 4.6 Créer une réservation

**Endpoint:** `POST {{baseUrl}}/api/reservations`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "utilisateurId": 1,
  "creneauId": 1,
  "terrainId": 1
}
```

**Réponse attendue:**
```json
{
  "idReservation": 1,
  "dateReservation": "2024-02-01T10:30:00",
  "statut": "EN_ATTENTE",
  "adherent": {
    "id": 1,
    "nom": "Jean Dupont",
    "email": "jean.dupont@email.com"
  },
  "creneau": {
    "idCreneau": 1,
    "heureDebut": "2024-02-15T10:00:00",
    "heureFin": "2024-02-15T11:30:00"
  },
  "terrain": {
    "idTerrain": 1,
    "nom": "Terrain Central"
  }
}
```

### 4.7 Modifier le statut d'une réservation (Admin uniquement)

**Endpoint:** `PUT {{baseUrl}}/api/reservations/1/statut`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "statut": "VALIDE"
}
```

### 4.8 Annuler une réservation

**Endpoint:** `DELETE {{baseUrl}}/api/reservations/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

## 5. Utilisateurs

### 5.1 Lister tous les utilisateurs (Admin uniquement)

**Endpoint:** `GET {{baseUrl}}/api/utilisateurs`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 5.2 Récupérer un utilisateur par ID

**Endpoint:** `GET {{baseUrl}}/api/utilisateurs/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 5.3 Récupérer un utilisateur par email

**Endpoint:** `GET {{baseUrl}}/api/utilisateurs/email/jean.dupont@email.com`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 5.4 Lister les utilisateurs par rôle (Admin uniquement)

**Endpoint:** `GET {{baseUrl}}/api/utilisateurs/role/ROLE_ADHERENT`

**Headers:**
```
Authorization: Bearer {{token}}
```

### 5.5 Modifier un utilisateur

**Endpoint:** `PUT {{baseUrl}}/api/utilisateurs/1`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "nom": "Jean Dupont Modifié",
  "telephone": "+216 98 765 432"
}
```

### 5.6 Modifier le rôle d'un utilisateur (Admin uniquement)

**Endpoint:** `PUT {{baseUrl}}/api/utilisateurs/1/role`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "role": "ROLE_ADMIN"
}
```

### 5.7 Changer le mot de passe

**Endpoint:** `PUT {{baseUrl}}/api/utilisateurs/1/password`

**Headers:**
```
Content-Type: application/json
Authorization: Bearer {{token}}
```

**Body (JSON):**
```json
{
  "ancienMotDePasse": "password123",
  "nouveauMotDePasse": "newpassword456"
}
```

### 5.8 Supprimer un utilisateur (Admin uniquement)

**Endpoint:** `DELETE {{baseUrl}}/api/utilisateurs/1`

**Headers:**
```
Authorization: Bearer {{token}}
```

## Scénarios de Test

### Scénario 1 : Inscription et Réservation (Adhérent)

1. S'inscrire avec `POST /api/auth/register`
2. Se connecter avec `POST /api/auth/login`
3. Lister les terrains disponibles avec `GET /api/terrains/active`
4. Lister les créneaux disponibles pour un terrain avec `GET /api/creneaux/terrain/{id}/disponibles`
5. Créer une réservation avec `POST /api/reservations`
6. Consulter ses réservations avec `GET /api/reservations/utilisateur/{id}`

### Scénario 2 : Gestion Administrative (Admin)

1. Se connecter en tant qu'admin
2. Créer un terrain avec `POST /api/terrains`
3. Créer des créneaux pour ce terrain avec `POST /api/creneaux`
4. Consulter les réservations en attente avec `GET /api/reservations/statut/EN_ATTENTE`
5. Valider une réservation avec `PUT /api/reservations/{id}/statut`

## Codes de Réponse HTTP

- `200 OK` - Succès
- `201 Created` - Ressource créée
- `400 Bad Request` - Données invalides
- `401 Unauthorized` - Non authentifié
- `403 Forbidden` - Accès refusé (rôle insuffisant)
- `404 Not Found` - Ressource non trouvée
- `500 Internal Server Error` - Erreur serveur

## Notes Importantes

1. **Token JWT** : Après login, copiez le token et utilisez-le dans l'en-tête `Authorization: Bearer {token}` pour toutes les requêtes protégées.

2. **Rôles** :
   - `ROLE_ADHERENT` : Peut consulter et réserver
   - `ROLE_ADMIN` : Accès complet à toutes les fonctionnalités

3. **Dates** : Utilisez le format ISO 8601 : `YYYY-MM-DDTHH:mm:ss`

4. **IDs** : Remplacez les IDs dans les exemples par les IDs réels de votre base de données.
