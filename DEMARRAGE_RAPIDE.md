# 🚀 Guide de Démarrage Rapide

## ✅ Frontend Angular - DÉMARRÉ

Le frontend Angular est en cours de démarrage sur **http://localhost:4200**

## ⚠️ Backend Spring Boot - À DÉMARRER

### Option 1 : Utiliser votre IDE (RECOMMANDÉ)

#### IntelliJ IDEA
1. Ouvrir le dossier `backend` dans IntelliJ
2. Attendre que Maven synchronise les dépendances
3. Naviguer vers `src/main/java/com/padel/reservation/ReservationApiApplication.java`
4. Clic droit → **Run 'ReservationApiApplication'**

#### Eclipse
1. File → Import → Existing Maven Projects
2. Sélectionner le dossier `backend`
3. Clic droit sur le projet → Run As → **Spring Boot App**

#### VS Code
1. Installer l'extension "Spring Boot Extension Pack"
2. Ouvrir le dossier `backend`
3. Appuyer sur F5 ou utiliser le panneau Spring Boot Dashboard

### Option 2 : Installer Maven

1. **Télécharger Maven** : https://maven.apache.org/download.cgi
2. **Extraire** l'archive dans `C:\Program Files\Apache\maven`
3. **Ajouter au PATH** :
   - Panneau de configuration → Système → Variables d'environnement
   - Ajouter `C:\Program Files\Apache\maven\bin` au PATH
4. **Redémarrer** le terminal
5. **Exécuter** :
   ```bash
   cd backend
   mvn spring-boot:run
   ```

### Option 3 : Utiliser le script

Double-cliquer sur `backend/start-backend.bat`

## 📋 Vérifications Avant de Démarrer

### 1. PostgreSQL
Assurez-vous que PostgreSQL est démarré et que la base de données existe :

```sql
-- Se connecter à PostgreSQL
psql -U postgres

-- Créer la base de données
CREATE DATABASE padel_db;

-- Vérifier
\l
```

### 2. Configuration
Vérifier `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/padel_db
spring.datasource.username=postgres
spring.datasource.password=password  # ← Votre mot de passe
```

## 🌐 Accès à l'Application

Une fois les deux serveurs démarrés :

- **Frontend** : http://localhost:4200
- **Backend API** : http://localhost:8080
- **Test API** : http://localhost:8080/api/terrains

## 🐛 Dépannage

### Erreur : "Cannot connect to database"
- Vérifier que PostgreSQL est démarré
- Vérifier les credentials dans `application.properties`
- Vérifier que la base de données `padel_db` existe

### Erreur : "Port 8080 already in use"
- Un autre processus utilise le port 8080
- Arrêter l'autre processus ou changer le port dans `application.properties`

### Erreur : "Maven not found"
- Utiliser votre IDE (Option 1)
- Ou installer Maven (Option 2)

## 📝 Prochaines Étapes

1. ✅ Frontend démarré
2. ⏳ Démarrer le backend (choisir une option ci-dessus)
3. 🌐 Ouvrir http://localhost:4200
4. 📝 S'inscrire et tester l'application

## 💡 Astuce

Pour un démarrage rapide, **utilisez votre IDE** (IntelliJ IDEA ou Eclipse). C'est la méthode la plus simple et la plus fiable !
