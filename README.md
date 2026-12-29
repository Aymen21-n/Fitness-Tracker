# FitnessTracker

FitnessTracker est une application web Java de suivi d'entraînement. Elle permet de créer un compte, de se connecter, d'enregistrer des séances associées à des programmes, de consulter et filtrer son historique, puis de modifier ou supprimer ses propres entrées. Le tableau de bord affiche un résumé des séances : nombre total, durée cumulée, distance cumulée, durée moyenne et nombre des sept derniers jours.

## Architecture

- **Application** : Java 17, Spring Boot 4.2.1, Maven (`pom.xml`). Le projet est empaqueté en WAR et peut être lancé comme application Spring Boot.
- **Web** : contrôleurs Spring MVC et vues JSP sous `src/main/webapp/WEB-INF/views/`. Les pages comprennent la connexion/inscription, le tableau de bord, la saisie de performance et l'historique; des vues dédiées existent pour les erreurs 404 et 500.
- **Sécurité** : Spring Security fournit la connexion par formulaire (`/login`), la déconnexion (`/logout`) et protège les routes hors pages publiques et endpoints de supervision. Les mots de passe sont encodés avec BCrypt. Les sessions sont configurées pour être stockées en JDBC.
- **Données** : Spring Data JPA et Hibernate utilisent MySQL en exécution normale. Les entités sont `User`, `TrainingProgram` et `Performance`; une performance appartient à un utilisateur et à un programme. Hibernate met à jour le schéma (`ddl-auto=update`), et `data.sql` initialise douze programmes avec `INSERT IGNORE`.
- **Découpage du code** : `controllers` gère les routes et formulaires, `services` contient les opérations et calculs, `repositories` expose l'accès JPA, `entities` définit le modèle et `security` configure l'authentification.
- **Supervision** : Actuator expose `/actuator/health` et `/actuator/prometheus` (également publics selon la configuration de sécurité). La configuration ajoute un histogramme pour les mesures de requêtes HTTP.

## Prérequis

- Java 17 pour le lancement local.
- Maven 3.9 ou le wrapper Maven fourni (`mvnw` / `mvnw.cmd`).
- Une instance MySQL accessible pour l'exécution locale.
- Docker avec Docker Compose pour le lancement conteneurisé.

## Variables d'environnement

Les paramètres Spring peuvent être fournis comme variables d'environnement. Les valeurs entre accolades ci-dessous sont les valeurs par défaut définies dans `src/main/resources/application.properties`.

| Variable | Rôle | Valeur par défaut |
| --- | --- | --- |
| `SERVER_PORT` | Port HTTP de l'application | `8081` |
| `SPRING_DATASOURCE_URL` | URL JDBC MySQL | `jdbc:mysql://localhost:3306/fitness_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC` |
| `SPRING_DATASOURCE_USERNAME` | Utilisateur MySQL | `root` |
| `SPRING_DATASOURCE_PASSWORD` | Mot de passe MySQL | vide |
| `SPRING_JPA_SHOW_SQL` | Active l'affichage SQL de JPA | `false` |

Le fichier `.env.example` sert de modèle aux variables consommées par `docker-compose.yml` :

| Variable | Rôle dans Compose | Valeur d'exemple |
| --- | --- | --- |
| `MYSQL_DATABASE` | Base créée par le conteneur MySQL et utilisée par l'application | `fitness_db` |
| `MYSQL_USER` | Utilisateur applicatif MySQL | `fitness_app` |
| `MYSQL_PASSWORD` | Mot de passe de cet utilisateur | `replace-with-a-unique-password` |
| `MYSQL_ROOT_PASSWORD` | Mot de passe root du conteneur MySQL | `replace-with-a-different-root-password` |
| `APP_PORT` | Port publié sur la machine hôte | `8081` (Compose utilise aussi `8081` si absent) |

Compose construit l'URL JDBC de l'application à partir de `MYSQL_DATABASE`, et transmet `MYSQL_USER` et `MYSQL_PASSWORD` comme identifiants de la source de données. `SERVER_PORT` est fixé à `8081` dans le conteneur applicatif. Les valeurs de mot de passe d'exemple sont des valeurs à remplacer avant utilisation.

## Lancement local

1. Configurez les variables `SPRING_DATASOURCE_*` pour une instance MySQL locale (ou utilisez les paramètres par défaut si votre MySQL correspond à ceux-ci). La base `fitness_db` est demandée dans l'URL avec `createDatabaseIfNotExist=true`.
2. Depuis la racine du dépôt, lancez l'application avec le wrapper Maven :

   ```bash
   ./mvnw spring-boot:run
   ```

   Sous Windows PowerShell :

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. Ouvrez `http://localhost:8081/`. La racine redirige vers `/login`.

## Lancement avec Docker Compose

1. Créez le fichier `.env` à partir du modèle et définissez des mots de passe adaptés :

   ```bash
   cp .env.example .env
   ```

   Sous Windows PowerShell :

   ```powershell
   Copy-Item .env.example .env
   ```

2. Construisez et démarrez les services :

   ```bash
   docker compose up --build
   ```

   Compose démarre `mysql` (image `mysql:8.4`) et `app`. L'application attend que le contrôle de santé MySQL réussisse. Les données MySQL sont conservées dans le volume nommé `mysql_data`. Le Dockerfile construit le WAR avec Maven et Java 17, puis l'exécute dans une image Java 17 JRE; le processus tourne sous l'utilisateur `spring`. Le port hôte est `APP_PORT` (8081 par défaut) et le port du conteneur est 8081.

3. Accédez à `http://localhost:<APP_PORT>/`, par défaut `http://localhost:8081/`.

## Tests

Les tests sont des tests JUnit 5 exécutés par Maven et utilisent la configuration de `src/test/resources/application.properties` : base H2 en mémoire en mode MySQL, schéma recréé pour les tests, initialisation SQL désactivée et sessions JDBC désactivées. Ils couvrent l'inscription et l'encodage des mots de passe, les opérations de performance (validation, modification/suppression limitée à l'utilisateur, filtres et résumé) ainsi que des parcours HTTP et règles d'accès/sécurité.

Pour lancer la suite :

```bash
./mvnw test
```

Sous Windows PowerShell :

```powershell
.\mvnw.cmd test
```

Le plugin JaCoCo est configuré pour produire un rapport de couverture pendant la phase `test`.
