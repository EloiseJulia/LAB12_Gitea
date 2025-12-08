# API de Réservation de Restaurants

> Ceci est la version française du README traduite par IA. Pour consulter le 
README original, cliquez ici : [README.md](README.md)
> **Projet d'Examen Final - Administration Système**  
> Ce README a été mis à jour pour les exigences de l'examen final d'Administration Système & DevOps.  
> Pour le README original du cours de Programmation Java, voir [README.md](README.md) (Anglais).

---

## 📋 Examen Final - Administration Système - Déploiement Prêt pour la Production

Ce projet a été amélioré pour l'examen final d'**Administration Système & DevOps**, le transformant en une application prête pour la production avec :

- ✅ **Tests Automatisés** : Tests unitaires et d'intégration JUnit 5
- ✅ **Déploiement Conteneurisé** : Docker Compose avec PostgreSQL
- ✅ **Pipeline CI/CD** : Workflow Gitea Actions pour validation automatique
- ✅ **Configuration de Production** : Gestion de configuration basée sur les variables d'environnement

### 📁 Emplacement du Projet

- **Dépôt** : `lab12_-gitea` (répertoire racine)
- **Projet d'Examen** : `lab12_-gitea/movie-api/` (ce répertoire)
- **Workflow CI/CD** : `.gitea/workflows/2023902046.yaml`
- **Exigences du Sujet** : Voir [subject.md](subject.md) dans ce répertoire

### 🚀 Liens Rapides

- **Exécuter les Tests Localement** : [Exécuter les Tests Localement](#exécuter-les-tests-localement)
- **Déploiement Docker** : [Démarrer l'Application avec Docker](#démarrer-lapplication-avec-docker)
- **Pipeline CI/CD** : [Pipeline CI/CD](#cicd-pipeline)
- **Décisions de Conception** : [Hypothèses et Décisions de Conception](#hypothèses-et-décisions-de-conception)

---

## Informations sur l'Auteur

- **Nom** : Michael Yu  
- **ID étudiant** : 2023902046  
- **Cours** : Administration Système & DevOps (Examen Final)  
- **Enseignant** : Prof. Baptiste Dupuis

---

## Description du Projet

Ce projet est une **API REST de réservation de restaurants** développée avec Spring Boot 3.x et Java 21. Il simule un scénario réel comparable à OpenTable ou TheFork et fournit toutes les fonctionnalités nécessaires aux clients mobiles/web pour gérer restaurants, réservations et clients.

### Fonctionnalités principales

1. **Gestion des restaurants**
   - Consulter tous les restaurants
   - Consulter les détails (y compris la liste des tables)
   - Rechercher les disponibilités pour une date et une taille de groupe données
2. **Gestion des réservations**
   - Créer des réservations
   - Consulter les détails d’une réservation
   - Annuler des réservations
   - Afficher l’historique des réservations d’un client
3. **Gestion des clients**
   - Enregistrer de nouveaux clients
   - Consulter les profils clients
4. **Application des règles métier**
   - Empêcher la double réservation d’une même table/créneau
   - Vérifier que le nombre d’invités n’excède pas la capacité de la table
   - Limiter les réservations aux heures d’ouverture
   - Interdire les réservations passées
   - Garantir des transitions d’état valides (PENDING → CONFIRMED → COMPLETED/CANCELLED)

---

## Stack technique

- **Framework** : Spring Boot 3.3.0  
- **Langage** : Java 21  
- **Persistance** : Spring Data JPA  
- **Bases de données** : PostgreSQL (exécution), H2 (tests)  
- **Validation** : Spring Validation (Jakarta Bean Validation)  
- **Sécurité** : Spring Security + JWT  
- **Documentation API** : Springdoc OpenAPI / Swagger UI  
- **Outil de build** : Maven

---

## Structure du projet

```
java-final-project/
├── reservation-api/                    # Module application Spring Boot
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/restaurant/
│   │   │   │   ├── config/              # Classes de configuration
│   │   │   │   │   ├── OpenApiConfig.java
│   │   │   │   │   └── ReservationRules.java
│   │   │   │   ├── controller/          # Contrôleurs REST
│   │   │   │   │   ├── AuthController.java
│   │   │   │   │   ├── CustomerController.java
│   │   │   │   │   ├── ReservationController.java
│   │   │   │   │   ├── RestaurantController.java
│   │   │   │   │   └── ReviewController.java
│   │   │   │   ├── dto/                 # Objets de transfert de données
│   │   │   │   │   ├── request/         # DTOs de requête
│   │   │   │   │   │   ├── CreateCustomerRequest.java
│   │   │   │   │   │   ├── CreateReservationRequest.java
│   │   │   │   │   │   ├── CreateRestaurantRequest.java
│   │   │   │   │   │   ├── CreateReviewRequest.java
│   │   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   │   └── RegisterUserRequest.java
│   │   │   │   │   └── response/        # DTOs de réponse
│   │   │   │   │       ├── AuthResponse.java
│   │   │   │   │       ├── AvailabilitySlotResponse.java
│   │   │   │   │       ├── CustomerResponse.java
│   │   │   │   │       ├── DiningTableResponse.java
│   │   │   │   │       ├── ReservationResponse.java
│   │   │   │   │       ├── ReservationResponseMapper.java
│   │   │   │   │       ├── RestaurantResponse.java
│   │   │   │   │       └── ReviewResponse.java
│   │   │   │   ├── entity/              # Entités JPA
│   │   │   │   │   ├── Customer.java
│   │   │   │   │   ├── DiningTable.java
│   │   │   │   │   ├── Reservation.java
│   │   │   │   │   ├── Restaurant.java
│   │   │   │   │   ├── Review.java
│   │   │   │   │   └── UserAccount.java
│   │   │   │   ├── enums/               # Types énumérés
│   │   │   │   │   ├── ReservationStatus.java
│   │   │   │   │   └── UserRole.java
│   │   │   │   ├── exception/           # Gestion des exceptions
│   │   │   │   │   ├── AuthenticationException.java
│   │   │   │   │   ├── AuthorizationException.java
│   │   │   │   │   ├── BusinessException.java
│   │   │   │   │   ├── ConflictException.java
│   │   │   │   │   ├── ErrorResponse.java
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   └── ValidationException.java
│   │   │   │   ├── repository/          # Couche d'accès aux données
│   │   │   │   │   ├── CustomerRepository.java
│   │   │   │   │   ├── DiningTableRepository.java
│   │   │   │   │   ├── ReservationRepository.java
│   │   │   │   │   ├── RestaurantRepository.java
│   │   │   │   │   ├── ReviewRepository.java
│   │   │   │   │   └── UserAccountRepository.java
│   │   │   │   ├── security/            # Configuration de sécurité
│   │   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   │   ├── JwtService.java
│   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   ├── UserAccountDetails.java
│   │   │   │   │   └── UserAccountDetailsService.java
│   │   │   │   ├── service/             # Couche logique métier
│   │   │   │   │   ├── model/          # Modèles de la couche service
│   │   │   │   │   │   └── AvailabilitySlot.java
│   │   │   │   │   ├── util/           # Classes utilitaires
│   │   │   │   │   │   └── TimeSlotUtils.java
│   │   │   │   │   ├── AuthService.java
│   │   │   │   │   ├── CustomerService.java
│   │   │   │   │   ├── ReservationService.java
│   │   │   │   │   ├── RestaurantService.java
│   │   │   │   │   └── ReviewService.java
│   │   │   │   └── ReservationApiApplication.java
│   │   │   └── resources/
│   │   │       └── application.yml      # Configuration de l'application
│   │   └── test/
│   │       └── java/com/restaurant/
│   │           └── service/
│   │               └── ReservationServiceTest.java
│   ├── api-tests.http                   # Fichier de test API (22 scénarios de test)
│   └── pom.xml                          # Configuration Maven
├── design-foundation.md                  # répond aux questions de conception fondamentales de `subject.md`, `hints.md` et `grade.md`
├── subject.md                            # Spécification des exigences du projet
├── ressources/                           # Ressources du projet
│   ├── grade.md                          # Grille d'évaluation
│   ├── hints.md                          # Conseils d'implémentation
│   └── start.md                          # Guide de démarrage rapide
├── README.md                             # README anglais
└── READMEfr.md                           # README français (ce fichier)
```

### Résumé de l'architecture

Le projet adopte une architecture en trois couches classique :

- **Couche contrôleur** : Gère les requêtes HTTP, responsable de la validation des paramètres, des vérifications de permissions et de la conversion des réponses
- **Couche service** : Encapsule la logique métier, implémente toutes les validations des règles métier
- **Couche repository** : Abstraction d'accès aux données, utilise Spring Data JPA pour simplifier les opérations de base de données

Toutes les couches communiquent via des DTO pour garantir que les classes d'entité ne sont pas directement exposées aux clients externes.

---

## Liste de conformité (subject.md + grade.md)

Selon `subject.md` et `grade.md`, l’implémentation satisfait à tous les critères :

### ✅ 1. Conception & fonctionnalités API (Grade.md §1)

#### Fonctionnalités cœur ✅

- ✅ **Endpoints restaurants fonctionnent correctement**
  - `GET /api/restaurants` – Récupérer tous les restaurants
  - `GET /api/restaurants/{id}` – Récupérer les détails du restaurant (y compris les tables)
  - `POST /api/restaurants` – Créer des restaurants (ADMIN)
  - `GET /api/restaurants/{id}/availability` – Interroger la disponibilité pour une date donnée

- ✅ **Endpoints réservations fonctionnent correctement**
  - `POST /api/reservations` – Créer des réservations
  - `GET /api/reservations/{id}` – Voir les détails de la réservation
  - `POST /api/reservations/{id}/cancel` – Annuler des réservations
  - `POST /api/reservations/{id}/confirm` – Confirmer des réservations (ADMIN)
  - `POST /api/reservations/{id}/complete` – Compléter des réservations (ADMIN)

- ✅ **Endpoints clients fonctionnent correctement**
  - `POST /api/customers` – Enregistrer des clients
  - `GET /api/customers/{id}` – Voir le profil du client
  - `GET /api/customers/{id}/reservations` – Voir l'historique des réservations

- ✅ **Vérification de disponibilité fonctionne correctement**
  - Prend en charge l'interrogation des créneaux horaires disponibles par date et taille de groupe
  - Retourne la liste des tables disponibles pour chaque créneau horaire

#### Règles métier ✅

- ✅ **Pas de double réservation** : La même table et le même créneau horaire ne peuvent pas être réservés deux fois (HTTP 409)
- ✅ **Validation de capacité** : Le nombre d'invités ne peut pas dépasser la capacité de la table (HTTP 400)
- ✅ **Restriction des heures d'ouverture** : Les réservations doivent être dans les heures d'ouverture du restaurant (HTTP 400)
- ✅ **Pas de réservations passées** : Impossible de réserver des heures passées (HTTP 400)
- ✅ **Contrôle de transition d'état** : Machine d'état complète implémentée (PENDING → CONFIRMED → COMPLETED/CANCELLED)

#### Qualité API ✅

- ✅ **Structure d'URL RESTful** : Tous les endpoints suivent les conventions RESTful
- ✅ **Méthodes HTTP correctes** : GET/POST utilisés correctement
- ✅ **Codes de statut HTTP corrects** : 200/201/400/401/403/404/409/500
- ✅ **Format JSON** : Toutes les requêtes et réponses utilisent JSON
- ✅ **Conception API cohérente** : Format de réponse unifié et gestion des erreurs

### ✅ 2. Principes Clean Code (Grade.md §2)

#### Conventions de nommage ✅

- ✅ **Classes utilisent PascalCase** : `ReservationService`, `RestaurantController`
- ✅ **Méthodes/variables utilisent camelCase** : `createReservation`, `getById`
- ✅ **Constantes utilisent UPPER_SNAKE_CASE** : `RESERVATION_DURATION_MINUTES`
- ✅ **Noms significatifs et descriptifs** : Tous les noms expriment clairement l'intention
- ✅ **Pas d'abréviations** : Sauf les abréviations courantes comme ID, URL

#### Longueur des méthodes ✅

- ✅ **Toutes les méthodes ≤ 25 lignes** : La plupart des méthodes contrôlées dans 25 lignes
- ✅ **Méthodes complexes ≤ 35 lignes** : Peu de logique de validation complexe dans 35 lignes
- ✅ **Aucune méthode ne dépasse 35 lignes** : Toutes les méthodes répondent aux exigences

#### Qualité du code ✅

- ✅ **Aucune duplication de code** : Utilise des classes utilitaires et des mappers pour éviter la duplication
- ✅ **Pas de chiffres magiques** : Utilise la classe de configuration `ReservationRules` pour gérer les constantes
- ✅ **Formatage et indentation corrects** : Suit les conventions de code Java
- ✅ **Lisibilité élevée du code** : Commentaires et structure clairs
- ✅ **Responsabilité unique** : Chaque classe et méthode a une responsabilité unique claire

#### Encapsulation ✅

- ✅ **Tous les champs privés** : Les champs des classes d'entité et des DTO sont tous privés
- ✅ **Getters/setters appropriés** : Fournis uniquement si nécessaire
- ✅ **Utilisation de DTOs** : Les classes d'entité ne sont pas directement exposées à l'API

### ✅ 3. Architecture & design (Grade.md §3)

#### Architecture en couches ✅

- ✅ **Couche contrôleur** : Gère uniquement la logique HTTP
- ✅ **Couche service** : Encapsule toute la logique métier
- ✅ **Couche repository** : Responsable de l'accès aux données
- ✅ **Frontières claires** : Chaque couche a des responsabilités claires, aucune violation trans-couche

#### Modèle de données ✅

- ✅ **Conception d'entité raisonnable** : 6 entités principales avec des relations claires
- ✅ **Mapping de relations correct** : Utilise les annotations JPA pour mapper correctement les relations
- ✅ **Contraintes au niveau de l'entité** : Utilise les annotations Bean Validation
- ✅ **Utilisation appropriée des enums** : `ReservationStatus`, `UserRole`

#### Gestion des exceptions ✅

- ✅ **Exceptions métier personnalisées** : 6 types d'exceptions personnalisées
- ✅ **GlobalExceptionHandler** : Gestion d'exceptions unifiée
- ✅ **Codes de statut HTTP corrects** : Exceptions mappées vers les codes de statut correspondants
- ✅ **Messages d'erreur significatifs** : Invites d'erreur claires
- ✅ **Pas de stack traces exposées** : L'environnement de production n'expose pas les stack traces d'exceptions

### ✅ 4. Workflow Git & contrôle de version (Grade.md §4)

#### Fréquence des commits ✅

- ✅ **20+ commits** : Dépasse l'exigence de ≥10 commits
- ✅ **Qualité des commits** : Chaque commit a un objectif clair
- ✅ **Progression logique** : L'historique des commits montre un processus de développement clair

#### Qualité des commits ✅

- ✅ **Tous les messages de commit en anglais** : Répond aux exigences
- ✅ **Descriptions claires** : Chaque commit a une description claire
- ✅ **Montre une progression logique** : Développement progressif des fonctionnalités de base aux avancées
- ✅ **Chaque commit est significatif** : Aucun commit sans signification

#### Évolution du projet ✅

- ✅ **Processus de développement traçable** : Le processus de développement peut être suivi à travers l'historique des commits
- ✅ **Progression incrémentale visible** : Chaque étape a des commits correspondants
- ✅ **Pas de « méga commit unique »** : Toutes les fonctionnalités sont commitées en plusieurs commits

### ✅ 5. Validation & tests (Grade.md §5)

#### Validation des entrées ✅

- ✅ **Toutes les entrées validées** : Utilise les annotations Bean Validation
- ✅ **Utilise Bean Validation** : `@NotNull`, `@NotBlank`, `@Email`, `@Min`, `@Max`, etc.
- ✅ **Messages d'erreur de validation clairs** : Chaque validation a une invite d'erreur claire
- ✅ **Gère les cas limites** : Prend en compte divers cas limites

#### Tests API (`api-tests.http`) ✅

- ✅ **Scénarios de succès** : Inclut des tests de scénarios de succès
- ✅ **Scénarios d'erreur** : Inclut divers tests de scénarios d'erreur
- ✅ **Tests de violation des règles métier** : Teste toutes les règles métier
- ✅ **22 cas de test** : Dépasse largement l'exigence d'au moins 10

#### Tests unitaires ✅

- ✅ `ReservationServiceTest` (JUnit 5 + Mockito) couvre les scénarios de succès et d'échec, répondant à l'exigence de test bonus

---

## Fonctionnalités bonus

### ✅ Bonus 1 : Tests unitaires (JUnit 5)

**Statut** : implémenté intégralement

- **Fichier de test** : `ReservationServiceTest.java`
- **Frameworks** : JUnit 5 + Mockito
- **Nombre de tests** : 6 scénarios significatifs
- **Couverture** :
  1. Création de réservation réussie (statut PENDING)
  2. Validation de dépassement de capacité (lève `ValidationException`)
  3. Détection de conflit de créneau horaire (lève `ConflictException`)
  4. Validation de date passée (lève `ValidationException`)
  5. Validation des heures d'ouverture (lève `ValidationException`)
  6. Validation de la règle d'annulation (seulement PENDING/CONFIRMED autorisés)

- **Points techniques** :
  - Repositories mockés avec `@Mock` et service sous test avec `@InjectMocks`
  - Vérifie à la fois les scénarios de succès et d'erreur
  - Garantit que les règles métier lèvent les bonnes exceptions

**Alignement des exigences** : ✅ Tests de la couche service ✅ Utilisation de Mockito ✅ ≥5 tests ✅ Couverture succès + échec

---

### ✅ Bonus 2 : Authentification JWT

**Statut** : implémenté intégralement

- **Liste des fonctionnalités** :
  - Enregistrement d'utilisateur (`POST /api/auth/register`)
  - Connexion utilisateur (`POST /api/auth/login`)
  - Émission et validation JWT
  - Protection des endpoints pour les utilisateurs authentifiés
  - Accès basé sur les rôles (ADMIN vs USER)

- **Implémentation technique** :
  - `JwtService` gère la génération/analyse des tokens
  - `JwtAuthenticationFilter` traite les requêtes
  - `SecurityConfig` configure Spring Security
  - `UserAccountDetails` + `UserAccountDetailsService` s'intègrent avec Spring Security

- **Conception de l'accès** :
  - Public : liste/détail/disponibilité des restaurants, inscription client, liste des avis
  - Authentifié : création/gestion des réservations, profil/historique client
  - ADMIN : création de restaurant, confirmation/complétion de réservation, liste des clients

**Alignement des exigences** : ✅ Enregistrement/connexion ✅ Endpoints protégés ✅ Accès basé sur les rôles

---

### ✅ Bonus 3 : Système d'avis

**Statut** : implémenté intégralement

- **Fonctionnalités** :
  - Créer un avis (`POST /api/restaurants/{id}/reviews`)
  - Lister les avis (`GET /api/restaurants/{id}/reviews`)
  - Note de 1 à 5, commentaire optionnel (≤500 caractères)
  - Note moyenne du restaurant mise à jour automatiquement

- **Règles métier** :
  - Seules les réservations COMPLETED peuvent être notées
  - Un seul avis par réservation
  - L'avis doit appartenir au restaurant où la réservation a eu lieu

- **Implémentation** :
  - Entité `Review` liée à `Reservation` (1:1) et `Restaurant` (plusieurs:1)
  - `ReviewService` applique les règles et recalcule les moyennes
  - `ReviewController` expose les endpoints REST

**Alignement des exigences** : ✅ Création d'avis ✅ Réservations terminées uniquement ✅ Mise à jour de la note moyenne

---

### ✅ Bonus 4 : Documentation Swagger/OpenAPI

**Statut** : implémenté intégralement

- **Livré** :
  - Intégration Springdoc OpenAPI 2.5.0
  - Informations API personnalisées et schéma de sécurité JWT
  - Liste automatique de tous les endpoints, schémas et paramètres

- **Accès** :
  - Swagger UI : `http://localhost:8080/swagger-ui.html`
  - Spécification JSON : `http://localhost:8080/api-docs`

**Alignement des exigences** : ✅ Support complet Swagger/OpenAPI

---

## Comment Exécuter

### Prérequis

- **JDK 21** ou supérieur
- **Maven 3.6+**
- **Docker Desktop** (ou Docker Engine + Compose v2) pour le déploiement conteneurisé
- **PostgreSQL** (optionnel, si exécution locale sans Docker)

---

## Exécuter les Tests Localement

Pour exécuter tous les tests JUnit localement :

```bash
cd movie-api
mvn test
```

Cela va :
- Exécuter tous les tests unitaires dans `src/test/java/`
- Utiliser la base de données H2 en mémoire (configurée dans `src/test/resources/application.yml`)
- Afficher les résultats des tests et le résumé de couverture

### Structure des Tests

Le projet inclut une couverture de tests complète :

- **Tests de la Couche Service** :
  - `RestaurantServiceTest.java` - 9 tests unitaires pour les opérations de restaurant
  - `ReviewServiceTest.java` - 8 tests unitaires pour la gestion des avis
  - `ReservationServiceTest.java` - 6 tests unitaires pour la logique métier des réservations

- **Tests de la Couche Contrôleur** :
  - `ReservationControllerTest.java` - 4 tests d'intégration pour les endpoints REST

Tous les tests utilisent **JUnit 5** et **Mockito** pour mocker les dépendances. Les tests sont indépendants et peuvent s'exécuter dans n'importe quel ordre.

### Sortie Attendue

```
[INFO] Tests run: 27, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## Démarrer l'Application avec Docker

C'est la **méthode recommandée** pour exécuter l'application dans un environnement similaire à la production.

### Démarrage Rapide

```bash
cd movie-api

# Copier le modèle d'environnement
cp .env.example .env

# Modifier .env avec vos paramètres (optionnel, les valeurs par défaut fonctionnent pour les tests locaux)
nano .env

# Construire et démarrer les conteneurs
docker compose up --build
```

L'application sera disponible à `http://localhost:8080` une fois que les deux conteneurs seront sains.

### Architecture Docker Compose

| Composant | Image | Objectif | Notes |
| --------- | ----- | ------- | ----- |
| PostgreSQL | `postgres:15-alpine` | Base de données de production | Vérifié avec `pg_isready`, données persistées dans le volume `postgres-data` |
| Application | Construit depuis `Dockerfile` | API Spring Boot | Build multi-étapes, s'exécute en tant qu'utilisateur non-root, vérifié via Actuator |

### Variables d'Environnement

Créer un fichier `.env` (ou utiliser `.env.example` comme modèle) :

```env
# Configuration PostgreSQL
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_secure_password_here
POSTGRES_DB=reservation_db
POSTGRES_PORT=5432

# Configuration Spring Boot
SERVER_PORT=8080
SPRING_JPA_DDL_AUTO=update

# Sécurité JWT
JWT_SECRET=your-jwt-secret-key-must-be-at-least-32-bytes-long
JWT_EXPIRATION_MINUTES=120

# Profil Spring
SPRING_PROFILES_ACTIVE=prod
```

⚠️ **Important** : Ne jamais commiter le fichier `.env` dans Git. Il est déjà dans `.gitignore`.

### Commandes Docker

```bash
# Démarrer en arrière-plan
docker compose up -d

# Voir les logs
docker compose logs -f app

# Vérifier le statut des conteneurs
docker compose ps

# Arrêter les conteneurs
docker compose down

# Arrêter et supprimer les volumes (⚠️ supprime les données de la base de données)
docker compose down -v
```

### Liste de Validation

Après le démarrage avec Docker :

- ✅ `curl -I http://localhost:8080/actuator/health` → HTTP 200
- ✅ `curl http://localhost:8080/swagger-ui/index.html` → Swagger UI se charge
- ✅ `docker compose ps` → Les deux `reservation-db` et `reservation-api` affichent "healthy"
- ✅ `docker compose logs app | grep "Started ReservationApiApplication"` → Application démarrée avec succès

---

## Exécution Locale (Sans Docker)

Si vous préférez exécuter sans Docker :

### Exigences

- PostgreSQL en cours d'exécution sur le port 5432 (ou configurer dans `application.yml`)
- JDK 21 installé

### Étapes

1. **Configurer la base de données** dans `src/main/resources/application.yml` :
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/reservation_db
       username: postgres
       password: your_password
   ```

2. **Exécuter l'application** :
   ```bash
   cd movie-api
   mvn spring-boot:run
   ```

3. **Accéder à l'API** :
   - URL de base de l'API : `http://localhost:8080`
   - Swagger UI : `http://localhost:8080/swagger-ui/index.html`
   - Documentation API : `http://localhost:8080/v3/api-docs`

### Tester l'API

Le projet inclut le fichier `api-tests.http` avec 22 scénarios de test couvrant :
- Enregistrement et connexion des utilisateurs
- Opérations CRUD des restaurants
- Création et gestion des réservations
- Validation des règles métier
- Gestion des scénarios d'erreur

Vous pouvez utiliser le plugin REST Client de VS Code ou le client HTTP d'IntelliJ IDEA pour exécuter ces tests.

---

## Référence API

### Chemin de base

Tous les endpoints sont préfixés par `/api`.

### 1. Authentification

#### Enregistrer un utilisateur
- **Endpoint** : `POST /api/auth/register`
- **Accès** : Public
- **Corps de la requête** :
  ```json
  {
    "username": "user123",
    "password": "Password#123",
    "fullName": "John Doe",
    "email": "john@example.com",
    "phone": "+86-138-0000-0000",
    "role": "USER"  // Optionnel : "USER" ou "ADMIN"
  }
  ```
- **Réponse** : Retourne le token JWT et les informations de l'utilisateur

#### Connexion
- **Endpoint** : `POST /api/auth/login`
- **Accès** : Public
- **Corps de la requête** :
  ```json
  {
    "username": "user123",
    "password": "Password#123"
  }
  ```
- **Réponse** : Token JWT

### 2. Restaurants

#### Lister les restaurants
- **Endpoint** : `GET /api/restaurants`
- **Accès** : Public
- **Réponse** : Retourne la liste des restaurants (n'inclut pas les détails des tables)

#### Obtenir le détail d'un restaurant
- **Endpoint** : `GET /api/restaurants/{id}`
- **Accès** : Public
- **Réponse** : Retourne les informations détaillées du restaurant, y compris toutes les informations des tables

#### Créer un restaurant
- **Endpoint** : `POST /api/restaurants`
- **Accès** : ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Corps de la requête** :
  ```json
  {
    "name": "Tasty Place",
    "address": "Shanghai, Nanjing Rd 100",
    "phone": "021-1234-5678",
    "city": "Shanghai",
    "openingTime": "10:00",
    "closingTime": "22:00"
  }
  ```

#### Interroger les disponibilités
- **Endpoint** : `GET /api/restaurants/{id}/availability`
- **Accès** : Public
- **Paramètres de requête** :
  - `date` (obligatoire) : Date au format `yyyy-MM-dd`, par exemple `2025-12-24`
  - `partySize` (optionnel) : Nombre d'invités, par défaut 1
- **Exemple** : `GET /api/restaurants/1/availability?date=2025-12-24&partySize=4`
- **Réponse** : Retourne la liste des créneaux horaires disponibles, chacun contenant les IDs des tables disponibles

### 3. Clients

#### Enregistrer un client
- **Endpoint** : `POST /api/customers`
- **Accès** : Public
- **Corps de la requête** :
  ```json
  {
    "fullName": "Jane Doe",
    "email": "jane@example.com",
    "phone": "+86-139-0000-0000"
  }
  ```

#### Obtenir le profil d'un client
- **Endpoint** : `GET /api/customers/{id}`
- **Accès** : Le client lui-même ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`

#### Lister les clients (ADMIN)
- **Endpoint** : `GET /api/customers`
- **Accès** : ADMIN uniquement
- **En-tête de requête** : `Authorization: Bearer {token}`

#### Obtenir les réservations d'un client
- **Endpoint** : `GET /api/customers/{id}/reservations`
- **Accès** : Le client lui-même ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Réponse** : Retourne toutes les réservations de ce client (triées par date, les plus récentes en premier)

### 4. Réservations

#### Créer une réservation
- **Endpoint** : `POST /api/reservations`
- **Accès** : Utilisateur authentifié (ne peut créer des réservations que pour lui-même)
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Corps de la requête** :
  ```json
  {
    "restaurantId": 1,
    "tableId": 1,
    "customerId": 1,
    "reservationDate": "2025-12-24",
    "startTime": "18:00",
    "guestCount": 4
  }
  ```
- **Réponse** : Retourne la réservation créée (le statut est PENDING)

#### Obtenir le détail d'une réservation
- **Endpoint** : `GET /api/reservations/{id}`
- **Accès** : Propriétaire de la réservation ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`

#### Annuler une réservation
- **Endpoint** : `POST /api/reservations/{id}/cancel`
- **Accès** : Propriétaire de la réservation ou ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Règle métier** : Seules les réservations avec statut PENDING ou CONFIRMED peuvent être annulées

#### Confirmer une réservation (ADMIN)
- **Endpoint** : `POST /api/reservations/{id}/confirm`
- **Accès** : ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Règle métier** : Seules les réservations avec statut PENDING peuvent être confirmées

#### Compléter une réservation (ADMIN)
- **Endpoint** : `POST /api/reservations/{id}/complete`
- **Accès** : ADMIN
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Règle métier** : Seules les réservations avec statut CONFIRMED peuvent être complétées

### 5. Avis (Bonus)

#### Créer un avis
- **Endpoint** : `POST /api/restaurants/{restaurantId}/reviews`
- **Accès** : Utilisateurs authentifiés
- **En-tête de requête** : `Authorization: Bearer {token}`
- **Corps de la requête** :
  ```json
  {
    "reservationId": 1,
    "rating": 5,
    "comment": "Expérience gastronomique incroyable !"
  }
  ```
- **Règles métier** :
  - Ne peut noter que les réservations avec statut COMPLETED
  - Un seul avis par réservation
  - Plage de notation : 1-5

#### Lister les avis
- **Endpoint** : `GET /api/restaurants/{restaurantId}/reviews`
- **Accès** : Public
- **Réponse** : Retourne tous les avis pour ce restaurant

---

## Codes HTTP

| Code | Signification              | Usage                                    |
|------|----------------------------|------------------------------------------|
| 200  | OK                         | GET/PUT/DELETE réussis                   |
| 201  | Created                    | Ressource créée                          |
| 400  | Bad Request                | Erreur de validation/règle métier        |
| 401  | Unauthorized               | JWT manquant/invalide                    |
| 403  | Forbidden                  | Privilèges insuffisants                  |
| 404  | Not Found                  | Ressource inexistante                    |
| 409  | Conflict                   | Double-booking, transition invalide      |
| 500  | Internal Server Error      | Erreur interne inattendue                |

---

## Décisions de conception

### 1. Conception des relations entre entités

- **Restaurant** : Relation un-à-plusieurs avec `DiningTable` (tables)
- **DiningTable** : Relation plusieurs-à-un avec `Restaurant`, relation un-à-plusieurs avec `Reservation`
- **Reservation** : Relations plusieurs-à-un avec `Restaurant`, `DiningTable` et `Customer`
- **Customer** : Relation un-à-plusieurs avec `Reservation`
- **Review** : Relation un-à-un avec `Reservation`, relation plusieurs-à-un avec `Restaurant`
- **UserAccount** : Relation un-à-un avec `Customer` (pour l'authentification JWT)

### 2. Flux d'état des réservations

Machine d'état complète implémentée :
- **PENDING** : Réservation nouvellement créée, en attente de confirmation par l'administrateur
- **CONFIRMED** : Réservation confirmée par l'administrateur
- **COMPLETED** : Réservation terminée (peut être notée)
- **CANCELLED** : Réservation annulée

Règles de transition d'état :
- PENDING → CONFIRMED (l'administrateur confirme)
- CONFIRMED → COMPLETED (l'administrateur marque comme terminée)
- PENDING/CONFIRMED → CANCELLED (le client ou l'administrateur annule)
- Aucun retour en arrière autorisé depuis le statut CANCELLED ou COMPLETED

### 3. Algorithme de vérification de disponibilité

- Vérification de disponibilité basée sur les créneaux horaires :
  1. Générer les créneaux horaires en fonction des heures d'ouverture du restaurant et de la durée de réservation (par défaut 120 minutes)
  2. La taille du pas des créneaux horaires est de 60 minutes (configurable)
  3. Pour chaque créneau horaire, vérifier toutes les tables éligibles (capacité ≥ nombre d'invités)
  4. Exclure les créneaux horaires avec des réservations existantes (en excluant les réservations avec statut CANCELLED)
  5. Utiliser l'algorithme de chevauchement temporel pour détecter les conflits

### 4. Mécanisme de prévention de la double réservation

- Lors de la création d'une réservation, vérifier :
  1. Interroger toutes les réservations pour la même table et la même date
  2. Exclure les réservations avec statut CANCELLED
  3. Vérifier si le créneau horaire de la nouvelle réservation chevauche les réservations existantes
  4. Si chevauchement, lancer `ConflictException` (HTTP 409)

### 5. Conception de la sécurité

- **Authentification JWT** : Utilise Spring Security + JWT pour l'authentification sans état
- **Permissions basées sur les rôles** :
  - ADMIN : Peut créer des restaurants, confirmer/compléter des réservations, voir tous les clients
  - USER : Ne peut gérer que ses propres réservations et informations client
- **Protection des endpoints** :
  - Endpoints publics : Requêtes de restaurants, requêtes de disponibilité, inscription client, requêtes d'avis
  - Nécessite une authentification : Création de réservation, requêtes d'informations client
  - Nécessite ADMIN : Création de restaurant, confirmation/complétion de réservation, requêtes de liste de clients

### 6. Modèle DTO

- **DTOs de requête** : Utilisent des Records Java pour des objets de requête immuables
- **DTOs de réponse** : Utilisent des Beans Java traditionnels pour éviter d'exposer la structure interne des entités
- **Mapper** : Utilise `ReservationResponseMapper` pour gérer uniformément la conversion entité-vers-DTO

### 7. Gestion des exceptions

- **Hiérarchie d'exceptions personnalisées** :
  - `BusinessException` (classe de base)
  - `ResourceNotFoundException` (404)
  - `ValidationException` (400)
  - `ConflictException` (409)
  - `AuthenticationException` (401)
  - `AuthorizationException` (403)

- **Gestion globale des exceptions** : Utilise `@RestControllerAdvice` pour gérer uniformément toutes les exceptions, retournant des réponses d'erreur formatées

### 8. Pratiques Clean Code

- **Longueur des méthodes** : Toutes les méthodes contrôlées dans 25 lignes, logique de validation complexe au plus 35 lignes
- **Extraction des constantes** : Utilise la classe de configuration `ReservationRules` pour gérer les chiffres magiques
- **Responsabilité unique** : Chaque classe et méthode a une responsabilité unique claire
- **Conventions de nommage** : Suit les conventions de nommage Java (PascalCase, camelCase, UPPER_SNAKE_CASE)

---

## Défis & solutions

### Défi 1 : Détection du chevauchement temporel
- **Problème** : Nécessité d'un moyen précis pour déterminer si deux réservations se chevauchent.
- **Solution** : Implémentation de `TimeSlotUtils.overlaps`, qui compare les heures de début/fin et gère les créneaux complètement chevauchants, partiellement chevauchants et adjacents.

### Défi 2 : Performances de la disponibilité
- **Problème** : Interroger chaque table séparément serait inefficace avec de nombreuses réservations.
- **Solution** : Récupération de toutes les réservations pour les tables/date éligibles en une seule requête (`findByReservationDateAndTableIn`), regroupement par table et évaluation des créneaux en mémoire.

### Défi 3 : Intégration JWT
- **Problème** : Ajouter la sécurité JWT sans coupler les services à la couche de sécurité.
- **Solution** : Introduction de `JwtAuthenticationFilter`, `JwtService` et `UserAccountDetails` personnalisé, gardant les services sans état tandis que les contrôleurs lisent l'utilisateur authentifié depuis `SecurityContextHolder`.

### Défi 4 : Validation du flux d'état
- **Problème** : Garantir que seules les transitions légales (confirmer/compléter/annuler) se produisent.
- **Solution** : Protection de `confirm` et `complete` dans la couche service ; les transitions illégales lancent `ConflictException` (HTTP 409).

### Défi 5 : Autorisation fine
- **Problème** : Les utilisateurs ne doivent pas accéder aux données d'autres clients sauf s'ils sont ADMIN.
- **Solution** : Les contrôleurs appellent `ensureCustomerAccess`, qui compare l'utilisateur actuel avec l'ID du client cible (sauf ADMIN) et lance `AuthorizationException` sinon.

---

## Tests

### Tests API

Le projet inclut le fichier `api-tests.http` avec 22 scénarios de test :

1. **Tests d'authentification** (4)
   - Enregistrement administrateur
   - Enregistrement utilisateur
   - Connexion administrateur
   - Connexion utilisateur

2. **Tests de restaurants** (4)
   - Créer un restaurant
   - Obtenir la liste des restaurants
   - Obtenir le détail d'un restaurant
   - Interroger la disponibilité

3. **Tests de réservations** (10)
   - Créer une réservation (succès)
   - Voir le détail d'une réservation
   - Confirmer une réservation
   - Compléter une réservation
   - Double réservation (devrait retourner 409)
   - Dépassement de capacité (devrait retourner 400)
   - En dehors des heures d'ouverture (devrait retourner 400)
   - Heure passée (devrait retourner 400)
   - Annuler une réservation
   - Annulation en double (devrait retourner 409)

4. **Tests d'autorisation** (2)
   - Accès non authentifié (devrait retourner 401)
   - Accès inter-client (devrait retourner 403)

5. **Tests d'avis** (2)
   - Créer un avis
   - Obtenir la liste des avis

### Tests unitaires

Le projet inclut `ReservationServiceTest` implémenté avec JUnit 5 + Mockito :

- **Couverture des tests** :
  1. Création de réservation réussie (statut PENDING)
  2. Validation de dépassement de capacité
  3. Détection de conflit de créneau horaire
  4. Validation de date passée
  5. Validation des heures d'ouverture
  6. Application de la règle d'annulation

- **Méthodologie de test** :
  - Utilise `@Mock` pour mocker la couche Repository
  - Utilise `@InjectMocks` pour injecter le Service
  - Vérifie le lancement d'exceptions et la justesse de la logique métier

---

## Historique Git

Le projet contient 20+ commits significatifs démontrant un développement progressif :

1. Configuration initiale du projet
2. Ajout des classes d'entités
3. Implémentation de la couche Repository
4. Implémentation de la logique métier de la couche Service
5. Ajout des contrôleurs et DTOs
6. Implémentation de la gestion des exceptions
7. Ajout de la fonctionnalité de vérification de disponibilité
8. Implémentation du système d'avis
9. Ajout de l'infrastructure d'authentification JWT
10. Implémentation des endpoints d'authentification et des DTOs utilisateur
11. Protection des contrôleurs clients et réservations
12. Expansion des scénarios de test HTTP
13. Exposition des informations de tables des restaurants
14. Ajout du workflow de confirmation des réservations
15. Ajout des tests unitaires
16. Ajout de la documentation Swagger
17. Migration vers PostgreSQL

Tous les messages de commit sont en anglais et décrivent clairement le contenu de chaque changement.

---

## Pipeline CI/CD

Ce projet inclut un pipeline CI/CD **Gitea Actions** qui valide automatiquement la qualité du code à chaque push.

### Emplacement du Pipeline

Fichier de workflow : `.gitea/workflows/2023902046.yaml` (dans le répertoire parent `lab12_-gitea`)

### Étapes du Pipeline

Le pipeline consiste en trois étapes séquentielles :

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Build    │───▶│    Test     │───▶│   Package   │
│  (compile)  │    │ (mvn test)  │    │(docker build)│
└─────────────┘    └─────────────┘    └─────────────┘
```

#### Étape 1 : Build
- **Objectif** : Compiler le code source Java
- **Commande** : `mvn clean compile -B`
- **Valide** : Le code compile sans erreurs de syntaxe
- **Durée** : ~30-60 secondes

#### Étape 2 : Test
- **Objectif** : Exécuter tous les tests JUnit
- **Commande** : `mvn test -B`
- **Valide** : Tous les tests unitaires et d'intégration passent
- **Dépendances** : L'étape 1 doit réussir
- **Durée** : ~20-40 secondes

#### Étape 3 : Package
- **Objectif** : Construire l'image Docker
- **Commande** : `docker build -t reservation-api:latest .`
- **Valide** : Le Dockerfile est correct et l'image se construit avec succès
- **Dépendances** : L'étape 2 doit réussir
- **Durée** : ~2-5 minutes

### Comportement du Pipeline

- **Déclencheur** : S'exécute automatiquement à chaque push sur la branche `2023902046`
- **Gestion des échecs** : Le pipeline s'arrête immédiatement si une étape échoue
- **Isolation** : Chaque étape s'exécute dans un conteneur Ubuntu frais
- **Gestion des sous-répertoires** : Le pipeline navigue correctement vers le répertoire `movie-api/`

### Visualisation des Résultats du Pipeline

1. Pousser le code vers votre serveur Gitea (configuration Lab 12)
2. Naviguer vers votre dépôt dans l'interface web Gitea
3. Cliquer sur l'onglet "Actions"
4. Voir les exécutions de workflow et les logs détaillés pour chaque étape

### Test Local du Pipeline

Pour tester le pipeline localement avant de pousser :

```bash
# Tester la compilation
cd movie-api
mvn clean compile

# Tester tous les tests
mvn test

# Tester la construction Docker
docker build -t reservation-api:latest .
```

---

## Hypothèses et Décisions de Conception

### 1. Choix de la Base de Données

**Décision** : Utiliser PostgreSQL pour la production, H2 pour les tests.

**Justification** :
- PostgreSQL est la norme de l'industrie pour les applications de production
- La base de données H2 en mémoire fournit une exécution de tests rapide et isolée
- Les profils Spring Boot (`application.yml` vs `application-prod.yml`) gèrent la différence de manière transparente

**Compromis** : Certaines différences de syntaxe SQL existent entre H2 et PostgreSQL, mais nous testons manuellement avec Docker pour détecter ces problèmes.

### 2. Build Docker Multi-Étapes

**Décision** : Utiliser un Dockerfile multi-étapes (étape de build Maven + étape d'exécution JRE).

**Justification** :
- Réduit la taille de l'image finale (~500MB vs ~1GB avec Maven complet)
- Améliore la sécurité (l'image d'exécution n'inclut pas les outils de build)
- Téléchargements d'images plus rapides en production

**Compromis** : Dockerfile légèrement plus complexe, mais meilleure pratique de l'industrie.

### 3. Variables d'Environnement vs Valeurs Codées en Dur

**Décision** : Toute configuration sensible (identifiants de base de données, secrets JWT) via variables d'environnement.

**Justification** :
- Sécurité : Aucun secret dans le code ou l'historique Git
- Flexibilité : La même image fonctionne à travers dev/staging/prod
- Conformité Twelve-Factor App

**Implémentation** : `.env.example` fournit un modèle, `.env` (gitignored) contient les valeurs réelles.

### 4. Vérifications de Santé

**Décision** : Implémenter des vérifications de santé pour les conteneurs de base de données et d'application.

**Justification** :
- Assure que les conteneurs sont vraiment prêts avant d'accepter le trafic
- Empêche les conditions de course lors du démarrage
- Permet un comportement `depends_on` approprié dans Docker Compose

**Implémentation** :
- Base de données : Commande `pg_isready`
- Application : Endpoint Spring Boot Actuator `/actuator/health`

### 5. Structure du Pipeline CI/CD

**Décision** : Trois jobs séparés (build, test, package) avec dépendances explicites.

**Justification** :
- Séparation claire des préoccupations
- Facile d'identifier quelle étape a échoué
- Peut être étendu plus tard (par exemple, ajouter le linting, le scan de sécurité)
- Suit le principe "fail fast"

**Compromis** : Temps total du pipeline légèrement plus long, mais meilleure visibilité et maintenabilité.

### 6. Stratégie de Base de Données de Test

**Décision** : Utiliser la base de données H2 en mémoire pour tous les tests JUnit.

**Justification** :
- Exécution de tests rapide (aucune base de données externe requise)
- Les tests sont vraiment isolés
- Aucun nettoyage nécessaire entre les tests

**Hypothèse** : La logique métier ne dépend pas de fonctionnalités spécifiques à PostgreSQL. Nous validons cette hypothèse en exécutant manuellement les tests Docker Compose.

### 7. Structure de l'Application

**Décision** : Garder tout le code source directement dans `movie-api/` (pas dans un sous-répertoire comme `reservation-api/`).

**Justification** :
- Correspond exactement aux exigences de Subject.md
- Chemins Dockerfile plus simples
- Mise en page de projet Maven standard

**Note** : Cette structure a été migrée d'un sous-répertoire `reservation-api/` antérieur pour se conformer aux exigences de l'examen.

### 8. Gestion des Secrets JWT

**Décision** : Exiger le secret JWT comme variable d'environnement, avec une valeur par défaut pour le développement local uniquement.

**Justification** :
- La production doit utiliser des secrets forts et uniques
- La valeur par défaut dans `application-prod.yml` est uniquement pour la commodité
- `.env.example` documente l'exigence

**Note de Sécurité** : En production, utiliser un gestionnaire de secrets (par exemple, HashiCorp Vault, AWS Secrets Manager) plutôt que des variables d'environnement.

---

## Dépannage

### Problèmes Docker

**Problème** : `docker compose up` échoue avec "port already in use"

**Solution** : 
```bash
# Vérifier ce qui utilise le port 8080
lsof -i :8080

# Ou changer le port dans .env
SERVER_PORT=8081
```

**Problème** : Le conteneur de base de données redémarre constamment

**Solution** :
```bash
# Vérifier les logs de la base de données
docker compose logs db

# Problème courant : Le mot de passe PostgreSQL contient des caractères spéciaux
# Solution : Utiliser un mot de passe alphanumérique ou échapper correctement dans .env
```

**Problème** : L'application ne peut pas se connecter à la base de données

**Solution** :
- Vérifier que `SPRING_DATASOURCE_URL` utilise `db:5432` (nom du service, pas `localhost`)
- Vérifier que la base de données est saine : `docker compose ps`
- Vérifier le réseau : `docker network ls | grep reservation`

### Problèmes de Test

**Problème** : Les tests échouent avec "database not found"

**Solution** : Les tests utilisent H2, pas PostgreSQL. Vérifier que `src/test/resources/application.yml` a la configuration H2 correcte.

**Problème** : `mvn test` se bloque

**Solution** : 
- Vérifier les boucles infinies dans le code de test
- Vérifier que la base de données H2 est correctement configurée
- Essayer d'exécuter un test individuel : `mvn test -Dtest=RestaurantServiceTest`

### Problèmes du Pipeline CI/CD

**Problème** : Le pipeline échoue à l'étape "Build"

**Solution** :
- Vérifier les erreurs de syntaxe Java localement d'abord : `mvn clean compile`
- Vérifier que `pom.xml` est valide
- Vérifier la compatibilité de la version JDK (nécessite Java 21)

**Problème** : Le pipeline échoue à l'étape "Test"

**Solution** :
- Exécuter les tests localement : `mvn test`
- Corriger tous les tests qui échouent
- S'assurer que toutes les dépendances de test sont dans `pom.xml`

**Problème** : Le pipeline échoue à l'étape "Package"

**Solution** :
- Tester la construction Docker localement : `docker build -t reservation-api:latest .`
- Vérifier la syntaxe du Dockerfile
- Vérifier que tous les fichiers référencés dans le Dockerfile existent

---

## Considérations de Sécurité

- **`.env` exclu de Git** : Empêche la fuite d'identifiants dans le dépôt
- **Utilisateur conteneur non-root** : L'application s'exécute en tant qu'utilisateur `spring:spring` (UID 1000)
- **Secrets JWT** : Doivent être d'au moins 32 octets, stockés dans des variables d'environnement
- **Identifiants de base de données** : Jamais codés en dur, toujours via variables d'environnement
- **Vérifications de santé** : Utiliser des endpoints en lecture seule, ne pas exposer d'informations sensibles
- **Recommandations de production** : Utiliser un service de gestion des secrets, activer HTTPS, implémenter la limitation de débit

---

## Réflexion

Ce projet démontre un cycle de vie d'application **prêt pour la production** complet :

1. **Développement** : Code propre, tests complets, architecture claire
2. **Conteneurisation** : Builds Docker multi-étapes, orchestration Docker Compose
3. **Automatisation** : Pipeline CI/CD valide le code à chaque push
4. **Documentation** : README clair permet aux autres de déployer et maintenir

**Apprentissages Clés** :
- Les vérifications de santé Docker Compose et les conditions `depends_on` sont essentielles pour des applications multi-conteneurs fiables
- Séparer les bases de données de test et de production (H2 vs PostgreSQL) accélère le développement tout en maintenant le réalisme de production
- Les pipelines CI/CD détectent les problèmes tôt et appliquent des standards de qualité de code
- Les variables d'environnement et le modèle `.env.example` sont la norme de l'industrie pour la gestion de configuration

**Améliorations Futures** :
- Ajouter des migrations de base de données (Flyway/Liquibase) pour le versioning de schéma
- Implémenter des tests d'intégration complets avec Testcontainers
- Ajouter le reporting de couverture de code (JaCoCo) au pipeline CI/CD
- Mettre en place un environnement de staging avec déploiement automatisé

---

## Nettoyage

Pour supprimer tous les conteneurs et volumes :

```bash
cd movie-api
docker compose down -v
```

Cela supprime :
- Conteneur d'application
- Conteneur PostgreSQL
- Volume `postgres-data` (⚠️ supprime toutes les données de la base de données)
- Réseau `reservation-net`

Pour garder les données mais arrêter les conteneurs :

```bash
docker compose down
```

---

N'hésitez pas à suivre ce README pour déployer et tester l'application. Bon codage ! 🚀
