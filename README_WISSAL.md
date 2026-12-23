# Module de Wissal — Menus, recettes, stocks, fournisseurs

Smart Restaurant Management · JavaFX 17 · Java 17+ · MySQL 8 · JDBC

## Ce qui est livré

| Fonctionnalité (cahier des charges) | Écran | Classes principales |
|---|---|---|
| F-20 Catégories | `categories.fxml` | CategoryController, CategoryService, CategoryDAO |
| F-21/22/25 Plats, activation, recherche/filtres | `menu.fxml` (cartes) | MenuController, DishService, DishDAO |
| F-24 Recettes (ingrédients par portion) | `recipes.fxml` | RecipeController, RecipeService, RecipeDAO |
| F-70 Ingrédients, unités, seuils | `ingredients.fxml` | IngredientController, IngredientService, IngredientDAO |
| F-72 Entrées de stock et pertes | `stock.fxml` (onglet 1) | StockController, StockService |
| F-73 Alertes stock faible | bannière + onglet 3 de `stock.fxml` | AlertService (vue `v_stock_faible`) |
| F-75 Historique des mouvements (filtres) | `stock.fxml` (onglet 2) | StockMovementDAO |
| F-74 Fournisseurs | `suppliers.fxml` | SupplierController, SupplierService, SupplierDAO |
| F-71 / RG-03 / RG-04 Décrémentation auto selon recette | — (appelé par les commandes) | StockService |

Tests : `src/test/java/...` (JUnit 5). Les tests de validation tournent sans base ;
les tests d'intégration sont **ignorés automatiquement** si MySQL n'est pas joignable.

## Lancer

```bash
mysql -u root -p < database/smart_restaurant.sql          # script commun
mysql -u root -p < database/wissal_demo_data.sql          # données de démo (optionnel)
cp src/main/resources/db.properties.example src/main/resources/db.properties   # puis adapter user/mot de passe
mvn javafx:run      # ouvre les 6 écrans dans des onglets (WissalDemoApp)
mvn test
```

Photos des plats : déposer `src/main/resources/images/dishes/<id_du_plat>.jpg` (ou `.png`) ;
sans photo, un cadre gris est affiché (aucune colonne SQL ajoutée).

## Intégration avec les autres modules

**Fichiers de Khawla utilisés** : seulement `DatabaseConnection.getConnection()`.
Une version temporaire est fournie ; gardez la sienne quand elle arrive.
Pour l'historique des mouvements, remplacer `UiUtil.currentUserId()` par l'utilisateur de `UserSession`.
Navigation : charger mes `.fxml` depuis `Navigation` (un `FXMLLoader.load("/fxml/menu.fxml")` suffit).

**API pour Abdelhadi (commandes)** — `StockService` :

```java
StockService stock = new StockService();

// 1) Avant d'ajouter un plat à la commande (F-36) : liste vide = OK
List<String> manque = stock.checkDishStock(platId, quantite);

// 2) À l'envoi en cuisine (RG-04) : décrémente selon les recettes. Tout ou rien.
stock.consumeForOrder(Map.of(platId1, 2, platId2, 1), userId, "Commande #" + commandeId);

// 3) Annulation avant préparation (RG-04) : restitue le stock
stock.restoreForOrder(Map.of(platId1, 2, platId2, 1), userId, "Annulation commande #" + commandeId);
```
Si un ingrédient manque, `ServiceException` est levée avec un message lisible et **rien** n'est modifié.
Après chaque mouvement, les plats dont un ingrédient devient insuffisant sont passés en indisponible (RG-03).

> Décision à valider ensemble (point du document d'architecture) : qui appelle `consumeForOrder` ?
> Proposition : `OrderService` d'Abdelhadi, au moment où la commande passe à « envoyée en cuisine ».

## Points à connaître

- **Réactivation** : un plat désactivé automatiquement (stock insuffisant) n'est PAS réactivé tout seul
  (on ne sait pas s'il avait été désactivé à la main). Après un réapprovisionnement, le gérant clique « Activer »
  sur la carte ; l'activation est refusée tant que le stock reste insuffisant.
- **Précision** : `recettes.quantite` a 3 décimales mais `quantite_stock` / `mouvements_stock.quantite` en ont 2.
  Les consommations sont arrondies à 0,01. Pour de très petites quantités (ex. 5 g), utilisez le **g** comme unité
  ou décidez ensemble de passer les colonnes de stock en `DECIMAL(10,3)`.
- La quantité d'un ingrédient ne se modifie **jamais** directement : uniquement par mouvement (traçabilité).
- Supprimer un plat déjà commandé est refusé (FK) : utilisez « Désactiver ».
- Le `StockService` verrouille la ligne ingrédient (`SELECT ... FOR UPDATE`) : deux serveurs ne peuvent pas
  corrompre le stock en parallèle.

## Git (rappel)

```bash
git checkout develop && git pull origin develop
git checkout -b feature/wissal-menus
git add . && git commit -m "feat(wissal): module menus, recettes et stocks"
git push origin feature/wissal-menus      # puis Pull Request vers develop
```
Fichiers [COMMUN]/[TOUS] touchés par ce livrable : `pom.xml` (version de travail), `css/wissal.css` (nouveau),
`database/wissal_demo_data.sql` (nouveau, données de test). Le script `smart_restaurant.sql` n'est PAS modifié.
