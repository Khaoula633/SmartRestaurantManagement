# Smart Restaurant Management

Application de gestion de restaurant : **Java 17 + JavaFX + MySQL** (Maven).
Équipe : **Khawla** • **Wissal** • **Abdelhadi**

## Répartition

| Membre | Modules |
|---|---|
| **Khawla** | Authentification, utilisateurs et rôles, tables, réservations, plan de salle, statistiques et graphiques |
| **Wissal** | Catégories, menus/plats, disponibilité, recettes, ingrédients, stocks, fournisseurs, alertes, inventaire |
| **Abdelhadi** | Commandes, cuisine, statuts, facturation (TVA, remises), paiements, factures PDF, historique |
| **Tous** | UML, base de données, architecture, intégration, tests, documentation, soutenance |

Hors périmètre : réseau, sockets, architecture client-serveur.

## Prérequis

- JDK 17 ou plus
- Maven 3.8+
- MySQL 8

## Installation

1. **Cloner le dépôt**
   ```bash
   git clone https://github.com/<compte>/SmartRestaurantManagement.git
   cd SmartRestaurantManagement
   ```
2. **Créer la base de données** (dans MySQL Workbench ou en ligne de commande)
   ```bash
   mysql -u root -p < database/smart_restaurant.sql
   ```
3. **Configurer la connexion**
   Copier `src/main/resources/db.properties.example` en `src/main/resources/db.properties`
   puis renseigner votre utilisateur et mot de passe MySQL. Ce fichier est ignoré par Git.
4. **Lancer l'application**
   ```bash
   mvn javafx:run
   ```
5. **Lancer les tests**
   ```bash
   mvn test
   ```

## Structure du projet

```
src/main/java/com/restaurant/
├── app/          MainApp, Navigation              (Khawla)
├── database/     DatabaseConnection               (Khawla)
├── session/      UserSession                      (Khawla)
├── model/        entités + enums/                 (chacun les siennes)
├── dao/          accès MySQL (JDBC)               (chacun les siens)
├── service/      logique métier                   (chacun les siens)
├── controller/   contrôleurs JavaFX               (chacun les siens)
└── util/         ValidationUtil, PDFGenerator
src/main/resources/
├── fxml/         écrans
├── css/          styles
├── images/, icons/
└── db.properties.example
```

Chaque classe porte en commentaire le nom de son responsable.

## Workflow Git

```
main        version stable (protégée, merge uniquement par Pull Request)
└── develop     intégration
    ├── feature/khawla-...
    ├── feature/wissal-...
    └── feature/abdelhadi-...
```

```bash
git checkout develop
git pull origin develop
git checkout -b feature/wissal-menus
# ... développement ...
git add .
git commit -m "feat(wissal): ajout CRUD catégories"
git push origin feature/wissal-menus
# ouvrir une Pull Request vers develop
```

### Règles

- Jamais de push direct sur `main`.
- Messages de commit : `feat(...)`, `fix(...)`, `test(...)`.
- Ne jamais committer `db.properties`.
- Fichiers communs (`pom.xml`, `css/`, `ValidationUtil`, SQL, `model/enums`) : une personne à la fois, Pull Request courte, prévenir les autres.
- Tout changement du script SQL se décide ensemble.

## Ordre de travail conseillé

1. Khawla : vérifier que la connexion MySQL et la navigation fonctionnent, puis pousser sur `develop`.
2. Chacun : créer sa branche et développer model → dao → service → controller/FXML → tests.
3. Intégration commune : relier les écrans via `Navigation`, tester le parcours complet (commande → cuisine → facture).

## Note sur les noms

Le script SQL utilise des noms de tables en français (`utilisateurs`, `plats`, `commandes`...), alors que les classes Java sont en anglais (`User`, `Dish`, `Order`...). Les DAO assurent la correspondance.
