# 🎯 Guide de Contribution - Projet Padel Reservation

Merci de votre intérêt pour contribuer à ce projet ! Ce document vous guide pour contribuer efficacement.

## 📋 Table des Matières

1. [Code de Conduite](#code-de-conduite)
2. [Comment Contribuer](#comment-contribuer)
3. [Standards de Code](#standards-de-code)
4. [Processus de Pull Request](#processus-de-pull-request)
5. [Conventions de Nommage](#conventions-de-nommage)
6. [Tests](#tests)

## 🤝 Code de Conduite

- Soyez respectueux et professionnel
- Acceptez les critiques constructives
- Concentrez-vous sur ce qui est le mieux pour le projet
- Aidez les nouveaux contributeurs

## 🚀 Comment Contribuer

### 1. Fork et Clone

```bash
# Fork le projet sur GitHub
# Puis clonez votre fork
git clone https://github.com/votre-username/projetFrontBack.git
cd projetFrontBack
```

### 2. Créer une Branche

```bash
# Créez une branche pour votre fonctionnalité
git checkout -b feature/ma-nouvelle-fonctionnalite

# Ou pour un bug fix
git checkout -b fix/correction-bug
```

### 3. Faire vos Modifications

Suivez les [Standards de Code](#standards-de-code) ci-dessous.

### 4. Commit

```bash
git add .
git commit -m "feat: ajout de la fonctionnalité X"
```

Utilisez les [Conventional Commits](#conventional-commits).

### 5. Push et Pull Request

```bash
git push origin feature/ma-nouvelle-fonctionnalite
```

Créez ensuite une Pull Request sur GitHub.

## 📝 Standards de Code

### Backend (Java/Spring Boot)

#### Structure des Fichiers

```
src/main/java/com/padel/reservation/
├── controller/     # Controllers REST
├── service/        # Logique métier
├── repository/     # Accès aux données
├── model/          # Entités JPA
├── dto/            # Data Transfer Objects
├── security/       # Configuration sécurité
└── exception/      # Gestion des exceptions
```

#### Conventions Java

```java
// ✅ BON
@Service
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    
    @Autowired
    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }
    
    public Reservation createReservation(ReservationRequest request) {
        // Validation
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        // Logique métier
        Reservation reservation = Reservation.builder()
            .statut("EN_ATTENTE")
            .build();
            
        return reservationRepository.save(reservation);
    }
}

// ❌ MAUVAIS
@Service
public class ReservationService {
    @Autowired
    ReservationRepository repo; // Pas de final, nom court
    
    public Reservation create(ReservationRequest r) { // Nom pas clair
        return repo.save(new Reservation()); // Pas de validation
    }
}
```

#### Annotations

- Utilisez `@Autowired` sur le constructeur (injection par constructeur)
- Utilisez `@Transactional` pour les opérations transactionnelles
- Utilisez `@PreAuthorize` pour le contrôle d'accès
- Utilisez Lombok (`@Data`, `@Builder`, etc.) pour réduire le boilerplate

### Frontend (Angular/TypeScript)

#### Structure des Fichiers

```
src/app/
├── components/     # Composants UI
├── services/       # Services HTTP
├── models/         # Interfaces TypeScript
├── guards/         # Guards de navigation
├── interceptors/   # Intercepteurs HTTP
└── shared/         # Composants partagés
```

#### Conventions TypeScript

```typescript
// ✅ BON
export class TerrainService {
  private apiUrl = 'http://localhost:8080/api/terrains';

  constructor(private http: HttpClient) {}

  getAllTerrains(): Observable<Terrain[]> {
    return this.http.get<Terrain[]>(this.apiUrl).pipe(
      catchError(this.handleError)
    );
  }

  private handleError(error: HttpErrorResponse): Observable<never> {
    console.error('An error occurred:', error);
    return throwError(() => new Error('Something went wrong'));
  }
}

// ❌ MAUVAIS
export class TerrainService {
  url = 'http://localhost:8080/api/terrains'; // Pas private

  constructor(private http: HttpClient) {}

  get(): Observable<any> { // Type any, nom pas clair
    return this.http.get(this.url); // Pas de gestion d'erreur
  }
}
```

#### Conventions de Nommage Angular

- **Composants** : `terrain-list.component.ts`
- **Services** : `terrain.service.ts`
- **Guards** : `auth.guard.ts`
- **Interceptors** : `jwt.interceptor.ts`
- **Models** : `terrain.model.ts`

### CSS

```css
/* ✅ BON - Classes descriptives */
.terrain-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.terrain-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

/* ❌ MAUVAIS - Classes génériques */
.card1 {
  background: white;
}
```

## 🔄 Processus de Pull Request

### Checklist avant de soumettre

- [ ] Le code compile sans erreurs
- [ ] Les tests passent
- [ ] Le code suit les conventions du projet
- [ ] La documentation est à jour
- [ ] Les commits suivent les Conventional Commits
- [ ] Pas de code commenté inutile
- [ ] Pas de console.log() ou System.out.println() de debug

### Template de Pull Request

```markdown
## Description
Brève description des changements

## Type de changement
- [ ] Bug fix
- [ ] Nouvelle fonctionnalité
- [ ] Breaking change
- [ ] Documentation

## Comment tester
1. Étape 1
2. Étape 2
3. Résultat attendu

## Checklist
- [ ] Code testé localement
- [ ] Tests ajoutés/mis à jour
- [ ] Documentation mise à jour
```

## 📛 Conventions de Nommage

### Conventional Commits

Format : `<type>(<scope>): <description>`

**Types :**
- `feat`: Nouvelle fonctionnalité
- `fix`: Correction de bug
- `docs`: Documentation
- `style`: Formatage, point-virgules manquants, etc.
- `refactor`: Refactoring du code
- `test`: Ajout de tests
- `chore`: Maintenance

**Exemples :**
```
feat(reservation): ajout de la validation des créneaux
fix(auth): correction du bug de déconnexion
docs(readme): mise à jour des instructions d'installation
refactor(terrain): simplification de la logique de filtrage
```

### Noms de Branches

- `feature/nom-fonctionnalite` - Nouvelle fonctionnalité
- `fix/nom-bug` - Correction de bug
- `refactor/nom-refactoring` - Refactoring
- `docs/nom-documentation` - Documentation

**Exemples :**
```
feature/notification-email
fix/reservation-double-booking
refactor/service-layer
docs/api-documentation
```

## 🧪 Tests

### Backend - Tests JUnit

```java
@SpringBootTest
class ReservationServiceTest {

    @Autowired
    private ReservationService reservationService;

    @MockBean
    private ReservationRepository reservationRepository;

    @Test
    void testCreateReservation_Success() {
        // Given
        ReservationRequest request = new ReservationRequest(1L, 1L, 1L);
        Reservation expected = Reservation.builder()
            .idReservation(1L)
            .statut("EN_ATTENTE")
            .build();

        when(reservationRepository.save(any())).thenReturn(expected);

        // When
        Reservation result = reservationService.createReservation(request);

        // Then
        assertNotNull(result);
        assertEquals("EN_ATTENTE", result.getStatut());
        verify(reservationRepository, times(1)).save(any());
    }

    @Test
    void testCreateReservation_NullRequest_ThrowsException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.createReservation(null);
        });
    }
}
```

### Frontend - Tests Jasmine/Karma

```typescript
describe('TerrainService', () => {
  let service: TerrainService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [TerrainService]
    });
    service = TestBed.inject(TerrainService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should fetch all terrains', () => {
    const mockTerrains: Terrain[] = [
      { idTerrain: 1, nom: 'Terrain 1', type: 'Couvert', prixHoraire: 50, disponible: true }
    ];

    service.getAllTerrains().subscribe(terrains => {
      expect(terrains.length).toBe(1);
      expect(terrains).toEqual(mockTerrains);
    });

    const req = httpMock.expectOne('http://localhost:8080/api/terrains');
    expect(req.request.method).toBe('GET');
    req.flush(mockTerrains);
  });
});
```

## 🐛 Signaler un Bug

Utilisez le template suivant :

```markdown
**Description du bug**
Description claire et concise du bug

**Comment reproduire**
1. Aller à '...'
2. Cliquer sur '...'
3. Voir l'erreur

**Comportement attendu**
Ce qui devrait se passer

**Captures d'écran**
Si applicable

**Environnement**
- OS: [ex: Windows 10]
- Navigateur: [ex: Chrome 120]
- Version: [ex: 1.0.0]
```

## 💡 Proposer une Fonctionnalité

Utilisez le template suivant :

```markdown
**Problème à résoudre**
Description du problème que cette fonctionnalité résout

**Solution proposée**
Description de la solution

**Alternatives considérées**
Autres solutions envisagées

**Contexte additionnel**
Toute autre information pertinente
```

## 📚 Ressources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Angular Documentation](https://angular.io/docs)
- [Conventional Commits](https://www.conventionalcommits.org/)
- [Git Flow](https://nvie.com/posts/a-successful-git-branching-model/)

## 🎓 Bonnes Pratiques

### Code Review

- Soyez constructif dans vos commentaires
- Expliquez le "pourquoi" pas seulement le "quoi"
- Approuvez rapidement les bonnes PR
- Demandez des clarifications si nécessaire

### Documentation

- Commentez le code complexe
- Mettez à jour le README si nécessaire
- Documentez les API avec Javadoc/JSDoc
- Ajoutez des exemples d'utilisation

### Sécurité

- Ne commitez JAMAIS de secrets (mots de passe, clés API)
- Utilisez des variables d'environnement
- Validez toutes les entrées utilisateur
- Suivez les principes OWASP

## 🏆 Contributeurs

Merci à tous ceux qui contribuent à ce projet !

## 📞 Contact

Pour toute question, ouvrez une issue sur GitHub.

---

Merci de contribuer au projet Padel Reservation ! 🎾
