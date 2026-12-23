-- ============================================================
-- Données de démonstration pour le module de Wissal (menus, stocks)
-- À exécuter APRÈS smart_restaurant.sql :  mysql -u root -p < database/wissal_demo_data.sql
-- (les 4 catégories de base sont déjà créées par smart_restaurant.sql)
-- ============================================================
USE smart_restaurant;

INSERT INTO fournisseurs (nom, telephone, email, adresse) VALUES
 ('Marché Central Casablanca', '0522000001', 'contact@marche-central.ma', 'Derb Omar, Casablanca'),
 ('Boucherie Atlas',           '0522000002', NULL,                        'Maarif, Casablanca'),
 ('Laiterie du Nord',          '0522000003', 'commande@laiterie.ma',      NULL);

INSERT INTO ingredients (nom, unite, quantite_stock, seuil_alerte) VALUES
 ('Farine',        'kg',    25, 5),
 ('Tomate',        'kg',    12, 4),
 ('Mozzarella',    'kg',     6, 2),
 ('Viande hachée', 'kg',     8, 3),
 ('Pain burger',   'pièce', 40, 10),
 ('Semoule',       'kg',    15, 5),
 ('Agneau',        'kg',     3, 4),   -- sous le seuil : déclenche une alerte
 ('Pruneaux',      'kg',     2, 1),
 ('Laitue',        'pièce', 10, 4),
 ('Poulet',        'kg',     9, 3),
 ('Huile d''olive','L',      5, 2);

INSERT INTO plats (categorie_id, nom, description, prix) VALUES
 ((SELECT id FROM categories WHERE nom = 'Plats principaux'), 'Pizza Margherita', 'Tomate, mozzarella, basilic', 80.00),
 ((SELECT id FROM categories WHERE nom = 'Plats principaux'), 'Tagine Marocain',   'Agneau aux pruneaux, semoule', 90.00),
 ((SELECT id FROM categories WHERE nom = 'Plats principaux'), 'Burger Gourmet',    'Bœuf, tomate, salade',         75.00),
 ((SELECT id FROM categories WHERE nom = 'Entrées'),          'Salade César',      'Laitue, poulet, parmesan',     60.00),
 ((SELECT id FROM categories WHERE nom = 'Desserts'),         'Dessert Maison',    'Dessert du jour',              40.00);

-- Recettes : quantité par PORTION
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.250 FROM plats p, ingredients i WHERE p.nom = 'Pizza Margherita' AND i.nom = 'Farine';
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.100 FROM plats p, ingredients i WHERE p.nom = 'Pizza Margherita' AND i.nom = 'Tomate';
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.150 FROM plats p, ingredients i WHERE p.nom = 'Pizza Margherita' AND i.nom = 'Mozzarella';

INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.300 FROM plats p, ingredients i WHERE p.nom = 'Tagine Marocain' AND i.nom = 'Agneau';
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.080 FROM plats p, ingredients i WHERE p.nom = 'Tagine Marocain' AND i.nom = 'Pruneaux';
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.150 FROM plats p, ingredients i WHERE p.nom = 'Tagine Marocain' AND i.nom = 'Semoule';

INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.180 FROM plats p, ingredients i WHERE p.nom = 'Burger Gourmet' AND i.nom = 'Viande hachée';
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 1 FROM plats p, ingredients i WHERE p.nom = 'Burger Gourmet' AND i.nom = 'Pain burger';
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.050 FROM plats p, ingredients i WHERE p.nom = 'Burger Gourmet' AND i.nom = 'Tomate';

INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.500 FROM plats p, ingredients i WHERE p.nom = 'Salade César' AND i.nom = 'Laitue';
INSERT INTO recettes (plat_id, ingredient_id, quantite)
SELECT p.id, i.id, 0.120 FROM plats p, ingredients i WHERE p.nom = 'Salade César' AND i.nom = 'Poulet';

-- Historique de départ (stock initial)
INSERT INTO mouvements_stock (ingredient_id, type, quantite, commentaire)
SELECT id, 'ENTREE', quantite_stock, 'Stock initial (données de démo)' FROM ingredients WHERE quantite_stock > 0;
