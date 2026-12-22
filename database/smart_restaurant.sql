-- ============================================================
-- Smart Restaurant Management - Script de création MySQL
-- ============================================================
DROP DATABASE IF EXISTS smart_restaurant;
CREATE DATABASE smart_restaurant CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_restaurant;

-- ============================================================
-- MODULE KHAWLA : utilisateurs, tables, réservations
-- ============================================================
CREATE TABLE roles (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    nom  ENUM('GERANT','SERVEUR','CUISINIER','CAISSIER') NOT NULL UNIQUE
);

CREATE TABLE utilisateurs (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(60)  NOT NULL,
    prenom        VARCHAR(60)  NOT NULL,
    login         VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(255) NOT NULL,           -- hash (BCrypt)
    role_id       INT NOT NULL,
    actif         BOOLEAN NOT NULL DEFAULT TRUE,   -- désactivation du compte
    date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE tables_restaurant (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    numero    INT NOT NULL UNIQUE,
    capacite  INT NOT NULL CHECK (capacite > 0),
    statut    ENUM('LIBRE','OCCUPEE','RESERVEE') NOT NULL DEFAULT 'LIBRE'
);

CREATE TABLE reservations (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    table_id         INT NOT NULL,
    nom_client       VARCHAR(100) NOT NULL,
    telephone        VARCHAR(20),
    nb_personnes     INT NOT NULL CHECK (nb_personnes > 0),
    date_reservation DATETIME NOT NULL,
    statut           ENUM('CONFIRMEE','ANNULEE','TERMINEE') NOT NULL DEFAULT 'CONFIRMEE',
    cree_par         INT,
    CONSTRAINT fk_res_table FOREIGN KEY (table_id) REFERENCES tables_restaurant(id),
    CONSTRAINT fk_res_user  FOREIGN KEY (cree_par) REFERENCES utilisateurs(id) ON DELETE SET NULL
);

-- ============================================================
-- MODULE WISSAL : menus, recettes, stocks, fournisseurs
-- ============================================================
CREATE TABLE categories (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE plats (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    categorie_id INT NOT NULL,
    nom          VARCHAR(100) NOT NULL,
    description  VARCHAR(255),
    prix         DECIMAL(10,2) NOT NULL CHECK (prix >= 0),
    disponible   BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_plat_cat FOREIGN KEY (categorie_id) REFERENCES categories(id)
);

CREATE TABLE ingredients (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL UNIQUE,
    unite          VARCHAR(20)  NOT NULL,              -- kg, g, L, pièce...
    quantite_stock DECIMAL(10,2) NOT NULL DEFAULT 0,
    seuil_alerte   DECIMAL(10,2) NOT NULL DEFAULT 0
);

CREATE TABLE recettes (
    plat_id       INT NOT NULL,
    ingredient_id INT NOT NULL,
    quantite      DECIMAL(10,3) NOT NULL CHECK (quantite > 0),
    PRIMARY KEY (plat_id, ingredient_id),
    CONSTRAINT fk_rec_plat FOREIGN KEY (plat_id) REFERENCES plats(id) ON DELETE CASCADE,
    CONSTRAINT fk_rec_ing  FOREIGN KEY (ingredient_id) REFERENCES ingredients(id)
);

CREATE TABLE fournisseurs (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nom       VARCHAR(100) NOT NULL,
    telephone VARCHAR(20),
    email     VARCHAR(100),
    adresse   VARCHAR(255)
);

CREATE TABLE mouvements_stock (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id  INT NOT NULL,
    fournisseur_id INT NULL,
    utilisateur_id INT NULL,
    type           ENUM('ENTREE','PERTE','SORTIE') NOT NULL,
    quantite       DECIMAL(10,2) NOT NULL CHECK (quantite > 0),
    date_mouvement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    commentaire    VARCHAR(255),
    CONSTRAINT fk_mvt_ing  FOREIGN KEY (ingredient_id)  REFERENCES ingredients(id),
    CONSTRAINT fk_mvt_four FOREIGN KEY (fournisseur_id) REFERENCES fournisseurs(id) ON DELETE SET NULL,
    CONSTRAINT fk_mvt_user FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id) ON DELETE SET NULL
);

-- Alertes : ingrédients dont le stock est sous le seuil
CREATE VIEW v_stock_faible AS
SELECT id, nom, unite, quantite_stock, seuil_alerte
FROM ingredients
WHERE quantite_stock <= seuil_alerte;

-- ============================================================
-- MODULE ABDELHADI : commandes, cuisine, facturation
-- ============================================================
CREATE TABLE commandes (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    table_id      INT NOT NULL,
    serveur_id    INT NOT NULL,
    statut        ENUM('EN_ATTENTE','EN_PREPARATION','PRETE','SERVIE','ANNULEE')
                  NOT NULL DEFAULT 'EN_ATTENTE',
    total         DECIMAL(10,2) NOT NULL DEFAULT 0,
    date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cmd_table   FOREIGN KEY (table_id)   REFERENCES tables_restaurant(id),
    CONSTRAINT fk_cmd_serveur FOREIGN KEY (serveur_id) REFERENCES utilisateurs(id)
);

CREATE TABLE lignes_commande (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    commande_id   INT NOT NULL,
    plat_id       INT NOT NULL,
    quantite      INT NOT NULL CHECK (quantite > 0),
    prix_unitaire DECIMAL(10,2) NOT NULL,          -- prix figé au moment de la commande
    remarque      VARCHAR(255),
    CONSTRAINT fk_lc_cmd  FOREIGN KEY (commande_id) REFERENCES commandes(id) ON DELETE CASCADE,
    CONSTRAINT fk_lc_plat FOREIGN KEY (plat_id)     REFERENCES plats(id)
);

CREATE TABLE factures (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    commande_id  INT NOT NULL UNIQUE,
    caissier_id  INT NOT NULL,
    sous_total   DECIMAL(10,2) NOT NULL,
    taux_tva     DECIMAL(5,2)  NOT NULL DEFAULT 10.00,
    montant_tva  DECIMAL(10,2) NOT NULL,
    remise       DECIMAL(10,2) NOT NULL DEFAULT 0,
    total        DECIMAL(10,2) NOT NULL,
    date_facture DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    chemin_pdf   VARCHAR(255),
    CONSTRAINT fk_fac_cmd  FOREIGN KEY (commande_id) REFERENCES commandes(id),
    CONSTRAINT fk_fac_user FOREIGN KEY (caissier_id) REFERENCES utilisateurs(id)
);

CREATE TABLE paiements (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    facture_id    INT NOT NULL,
    mode          ENUM('ESPECES','CARTE') NOT NULL,
    montant_paye  DECIMAL(10,2) NOT NULL,
    monnaie_rendue DECIMAL(10,2) NOT NULL DEFAULT 0,
    date_paiement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pai_fac FOREIGN KEY (facture_id) REFERENCES factures(id)
);

-- ============================================================
-- VUES STATISTIQUES (Khawla)
-- ============================================================
CREATE VIEW v_chiffre_affaires_jour AS
SELECT DATE(date_facture) AS jour, COUNT(*) AS nb_factures, SUM(total) AS chiffre_affaires
FROM factures
GROUP BY DATE(date_facture);

CREATE VIEW v_classement_plats AS
SELECT p.id, p.nom, SUM(lc.quantite) AS quantite_vendue,
       SUM(lc.quantite * lc.prix_unitaire) AS revenu
FROM lignes_commande lc
JOIN plats p     ON p.id = lc.plat_id
JOIN commandes c ON c.id = lc.commande_id
WHERE c.statut <> 'ANNULEE'
GROUP BY p.id, p.nom
ORDER BY quantite_vendue DESC;

-- ============================================================
-- DONNÉES INITIALES
-- ============================================================
INSERT INTO roles (nom) VALUES ('GERANT'), ('SERVEUR'), ('CUISINIER'), ('CAISSIER');

-- Compte gérant par défaut : login admin / mot de passe admin123 (hash BCrypt). À changer après la première connexion.
INSERT INTO utilisateurs (nom, prenom, login, mot_de_passe, role_id)
VALUES ('Admin', 'Admin', 'admin', '$2a$10$4SOz.7w8Ml1R2xmXc/d3Kuz7fXzHzNw4D9.JItK5wiCICPxi1eI7a', 1);

INSERT INTO tables_restaurant (numero, capacite) VALUES (1,2),(2,4),(3,4),(4,6);

INSERT INTO categories (nom) VALUES ('Entrées'), ('Plats principaux'), ('Desserts'), ('Boissons');
