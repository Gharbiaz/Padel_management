# Guide de Déploiement - Padel Reservation

Ce guide vous explique comment déployer l'application en production.

## 🎯 Options de Déploiement

### Option 1 : Déploiement Local (Développement)

#### Prérequis
- Java 17+
- Node.js 18+
- PostgreSQL 14+
- Maven 3.8+

#### Étapes
1. Configurer PostgreSQL
2. Lancer le backend : `cd backend && mvn spring-boot:run`
3. Lancer le frontend : `cd frontend && npm start`

### Option 2 : Déploiement avec Docker

#### 1. Créer le Dockerfile pour le Backend

```dockerfile
# backend/Dockerfile
FROM maven:3.8-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 2. Créer le Dockerfile pour le Frontend

```dockerfile
# frontend/Dockerfile
FROM node:18 AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist/padel-reservation /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

#### 3. Créer docker-compose.yml

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:14
    environment:
      POSTGRES_DB: padel_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: password
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/padel_db
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: password
    depends_on:
      - postgres

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  postgres-data:
```

#### 4. Démarrer avec Docker Compose

```bash
docker-compose up -d
```

### Option 3 : Déploiement sur Heroku

#### Backend (Spring Boot)

1. Créer un fichier `Procfile` dans le dossier backend :
```
web: java -jar target/*.jar
```

2. Créer un fichier `system.properties` :
```
java.runtime.version=17
```

3. Déployer :
```bash
cd backend
heroku create padel-backend
heroku addons:create heroku-postgresql:hobby-dev
git push heroku main
```

#### Frontend (Angular)

1. Modifier `package.json` pour ajouter :
```json
{
  "scripts": {
    "postinstall": "ng build",
    "start": "node server.js"
  }
}
```

2. Créer `server.js` :
```javascript
const express = require('express');
const path = require('path');
const app = express();

app.use(express.static(__dirname + '/dist/padel-reservation'));

app.get('/*', function(req,res) {
  res.sendFile(path.join(__dirname + '/dist/padel-reservation/index.html'));
});

app.listen(process.env.PORT || 8080);
```

3. Déployer :
```bash
cd frontend
heroku create padel-frontend
git push heroku main
```

### Option 4 : Déploiement sur AWS

#### Backend sur AWS Elastic Beanstalk

1. Créer un JAR exécutable :
```bash
cd backend
mvn clean package
```

2. Créer une application Elastic Beanstalk
3. Uploader le JAR
4. Configurer les variables d'environnement

#### Frontend sur AWS S3 + CloudFront

1. Build de production :
```bash
cd frontend
npm run build
```

2. Créer un bucket S3
3. Activer l'hébergement de site web statique
4. Uploader le contenu de `dist/`
5. Configurer CloudFront pour la distribution

#### Base de données sur AWS RDS

1. Créer une instance PostgreSQL RDS
2. Configurer les groupes de sécurité
3. Mettre à jour `application.properties` avec l'URL RDS

### Option 5 : Déploiement sur Google Cloud Platform

#### Backend sur Cloud Run

1. Créer un Dockerfile (voir Option 2)
2. Build et push l'image :
```bash
gcloud builds submit --tag gcr.io/PROJECT_ID/padel-backend
```

3. Déployer :
```bash
gcloud run deploy padel-backend \
  --image gcr.io/PROJECT_ID/padel-backend \
  --platform managed \
  --region europe-west1 \
  --allow-unauthenticated
```

#### Frontend sur Firebase Hosting

1. Installer Firebase CLI :
```bash
npm install -g firebase-tools
```

2. Initialiser Firebase :
```bash
cd frontend
firebase init hosting
```

3. Build et déployer :
```bash
npm run build
firebase deploy
```

## 🔐 Configuration de Production

### Backend - application-prod.properties

```properties
# Database
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Server
server.port=${PORT:8080}

# Security
jwt.secret=${JWT_SECRET}
jwt.expiration=86400000

# Logging
logging.level.root=INFO
logging.level.com.padel.reservation=INFO

# CORS
allowed.origins=${ALLOWED_ORIGINS:http://localhost:4200}
```

### Frontend - environment.prod.ts

```typescript
export const environment = {
  production: true,
  apiUrl: 'https://votre-backend.com/api'
};
```

## 📊 Checklist de Déploiement

### Avant le Déploiement

- [ ] Tests unitaires passent
- [ ] Tests d'intégration passent
- [ ] Code review effectué
- [ ] Documentation à jour
- [ ] Variables d'environnement configurées
- [ ] Secrets sécurisés (pas de credentials en dur)
- [ ] CORS configuré correctement
- [ ] HTTPS activé
- [ ] Logs configurés
- [ ] Monitoring configuré

### Sécurité

- [ ] JWT secret fort et unique
- [ ] Mots de passe hashés (BCrypt)
- [ ] HTTPS obligatoire
- [ ] CORS restreint aux domaines autorisés
- [ ] Rate limiting activé
- [ ] SQL injection protégé (JPA)
- [ ] XSS protégé
- [ ] CSRF protégé si nécessaire

### Performance

- [ ] Build de production optimisé
- [ ] Compression gzip activée
- [ ] Cache configuré
- [ ] CDN pour les assets statiques
- [ ] Connection pooling configuré
- [ ] Indexes de base de données créés

### Monitoring

- [ ] Logs centralisés
- [ ] Métriques de performance
- [ ] Alertes configurées
- [ ] Health checks configurés
- [ ] Backup automatique de la BD

## 🔧 Configuration NGINX (si applicable)

```nginx
server {
    listen 80;
    server_name votre-domaine.com;

    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

## 🗄️ Migration de Base de Données

### Utiliser Flyway (recommandé)

1. Ajouter la dépendance dans `pom.xml` :
```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
```

2. Créer les scripts de migration dans `src/main/resources/db/migration/` :
```sql
-- V1__init_schema.sql
CREATE TABLE utilisateurs (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255),
    email VARCHAR(255) UNIQUE NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    telephone VARCHAR(50),
    role VARCHAR(50) NOT NULL
);

-- V2__add_terrains.sql
CREATE TABLE terrains (
    id_terrain BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    type VARCHAR(100),
    prix_horaire DECIMAL(10,2),
    disponible BOOLEAN DEFAULT true
);
```

## 🔄 CI/CD avec GitHub Actions

Créer `.github/workflows/deploy.yml` :

```yaml
name: Deploy

on:
  push:
    branches: [ main ]

jobs:
  deploy-backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      - name: Build with Maven
        run: cd backend && mvn clean package
      - name: Deploy to Heroku
        uses: akhileshns/heroku-deploy@v3.12.12
        with:
          heroku_api_key: ${{secrets.HEROKU_API_KEY}}
          heroku_app_name: "padel-backend"
          heroku_email: "your@email.com"

  deploy-frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Setup Node.js
        uses: actions/setup-node@v2
        with:
          node-version: '18'
      - name: Install and Build
        run: |
          cd frontend
          npm install
          npm run build
      - name: Deploy to Firebase
        uses: FirebaseExtended/action-hosting-deploy@v0
        with:
          repoToken: '${{ secrets.GITHUB_TOKEN }}'
          firebaseServiceAccount: '${{ secrets.FIREBASE_SERVICE_ACCOUNT }}'
          channelId: live
```

## 📈 Monitoring et Logs

### Backend - Logback Configuration

Créer `src/main/resources/logback-spring.xml` :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} - %msg%n</pattern>
        </encoder>
    </appender>

    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/application-%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

## 🆘 Dépannage en Production

### Problèmes Courants

1. **Erreur de connexion à la BD**
   - Vérifier les credentials
   - Vérifier les règles de firewall
   - Vérifier que la BD est accessible

2. **CORS Errors**
   - Vérifier la configuration CORS
   - Vérifier les domaines autorisés

3. **Token JWT invalide**
   - Vérifier que le secret est le même
   - Vérifier l'expiration du token

4. **404 sur refresh (Angular)**
   - Configurer le serveur pour rediriger vers index.html

## 📞 Support

Pour toute question sur le déploiement, consultez :
- Documentation Spring Boot
- Documentation Angular
- Documentation de votre plateforme cloud

Bon déploiement ! 🚀
