# Payment Service

API REST de gestion des paiements associés à des réservations, développée avec Java 21, Spring Boot 4.2.0 et MySQL.

Elle permet de créer un paiement, de consulter les paiements et de rembourser un paiement accepté.

Le traitement des paiements est simulé : chaque nouveau paiement a environ 80 % de chances d'être accepté. Aucun prestataire de paiement externe n'est intégré.

## Prérequis

- Java JDK 21
- MySQL accessible en local
- Une connexion Internet lors du premier lancement pour télécharger les dépendances Maven

Le projet fournit le Maven Wrapper : aucune installation séparée de Maven n'est nécessaire.

## Installation et lancement

1. Créer la base de données dans MySQL :

   ```sql
   CREATE DATABASE payment_db;
   ```

2. Adapter la connexion dans [`src/main/resources/application.properties`](src/main/resources/application.properties). La configuration fournie utilise :

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3307/payment_db
   spring.datasource.username=root
   spring.datasource.password=root
   ```

   Remplacer le port et les identifiants selon votre installation. Les tables sont créées ou mises à jour automatiquement par Hibernate au démarrage.

3. Depuis la racine du projet, démarrer l'application :

   **Windows (PowerShell)**

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   **Linux / macOS**

   ```bash
   ./mvnw spring-boot:run
   ```

L'API est disponible sur `http://localhost:8083`.

## Documentation de l'API

- Swagger UI : http://localhost:8083/swagger-ui.html
- Spécification OpenAPI : http://localhost:8083/v3/api-docs

| Méthode | Route | Description |
| --- | --- | --- |
| POST | `/api/paiements` | Créer un paiement |
| GET | `/api/paiements/{id}` | Consulter un paiement par son UUID |
| GET | `/api/paiements` | Lister les paiements avec pagination |
| PATCH | `/api/paiements/{id}/remboursement` | Rembourser un paiement |

### Exemple de création

Envoyer une requête `POST` vers `http://localhost:8083/api/paiements` avec l'en-tête `Content-Type: application/json` et le corps suivant :

```json
{
  "reservationId": "123e4567-e89b-12d3-a456-426614174000",
  "montant": 150.00
}
```

Le champ `reservationId` est obligatoire et doit être un UUID. Le montant est obligatoire, strictement positif et limité à 10 chiffres avant la virgule et 2 décimales.

### Filtres et pagination

La liste accepte les paramètres facultatifs `reservationId`, `status`, `page`, `size` et `sort`. Exemple :

```text
GET /api/paiements?status=ACCEPTE&page=0&size=10&sort=datePaiement,desc
```

La première page porte le numéro `0`. Par défaut, les résultats sont triés du plus récent au plus ancien, avec 10 paiements par page.

### Règles de gestion

- Statuts possibles : `ACCEPTE`, `REFUSE`, `REMBOURSE`.
- Une réservation ayant déjà un paiement accepté ne peut pas recevoir un autre paiement.
- Un paiement refusé ne peut pas être remboursé.
- Rembourser à nouveau un paiement déjà remboursé renvoie son état actuel.

## Tests et compilation

Sous Windows :

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Sous Linux / macOS, utiliser `./mvnw` à la place de `.\mvnw.cmd`.

Le test actuel charge le contexte Spring Boot et nécessite que MySQL soit accessible avec la configuration du projet. La commande `package` exécute aussi les tests et génère le fichier JAR dans `target/`.

## Structure du projet

```text
src/main/java/com/webservices/payment_service/
├── controllers/    # Routes REST
├── services/       # Règles de gestion
├── repositories/   # Accès aux données avec Spring Data JPA
├── entities/       # Entités persistées
├── dto/            # Objets de requête et de réponse
├── enums/          # Statuts des paiements
└── exceptions/     # Gestion des erreurs

src/main/resources/application.properties  # Configuration
src/test/                                 # Tests
```
