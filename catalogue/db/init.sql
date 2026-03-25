-- ============================================================
--  CATALOGUE DATABASE — catalogue_db
--  Référentiel maître des produits et catégories
--  Upstream de tous les autres contextes
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

CREATE SCHEMA IF NOT EXISTS cat;

-- ============================================================
--  SCHEMA
-- ============================================================
CREATE TABLE cat.categorie (
    id          UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    nom         VARCHAR(150) NOT NULL,
    description TEXT,
    parent_id   UUID         REFERENCES cat.categorie(id) ON DELETE SET NULL,
    slug        VARCHAR(200) NOT NULL UNIQUE,
    actif       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE cat.produit (
    id              UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    reference       VARCHAR(50)   NOT NULL UNIQUE,
    nom             VARCHAR(255)  NOT NULL,
    description     TEXT,
    categorie_id    UUID          REFERENCES cat.categorie(id),
    tva_id          INTEGER       NOT NULL,  -- référence opaque vers shared-kernel
    prix_achat_ht   NUMERIC(12,4) NOT NULL DEFAULT 0,
    prix_vente_ht   NUMERIC(12,4) NOT NULL DEFAULT 0,
    unite           VARCHAR(30)   NOT NULL DEFAULT 'piece',
    poids_kg        NUMERIC(8,3),
    dimensions_cm   VARCHAR(50),
    code_ean        VARCHAR(20),
    actif           BOOLEAN       NOT NULL DEFAULT TRUE,
    version         INTEGER       NOT NULL DEFAULT 1,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Historique des changements de prix
CREATE TABLE cat.historique_prix (
    id              UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    produit_id      UUID          NOT NULL REFERENCES cat.produit(id),
    ancien_prix_ht  NUMERIC(12,4) NOT NULL,
    nouveau_prix_ht NUMERIC(12,4) NOT NULL,
    motif           TEXT,
    modifie_par     UUID          NOT NULL,  -- utilisateur_id (shared kernel)
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Outbox events
CREATE TABLE cat.outbox_event (
    id              UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    aggregate_type  VARCHAR(100) NOT NULL,
    aggregate_id    UUID         NOT NULL,
    event_type      VARCHAR(200) NOT NULL,
    payload         JSONB        NOT NULL,
    published       BOOLEAN      NOT NULL DEFAULT FALSE,
    published_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ============================================================
--  DONNÉES
-- ============================================================
INSERT INTO cat.categorie (id, nom, description, parent_id, slug) VALUES
('c0000001-0000-0000-0000-000000000001','Informatique et Electronique','Materiel informatique',            NULL,                                        'informatique-electronique'),
('c0000001-0000-0000-0000-000000000002','Fournitures de bureau',       'Papeterie et consommables',        NULL,                                        'fournitures-bureau'),
('c0000001-0000-0000-0000-000000000003','Mobilier et Amenagement',     'Bureaux, sieges, rangements',      NULL,                                        'mobilier-amenagement'),
('c0000001-0000-0000-0000-000000000004','Hygiene et Securite',         'Produits hygiene et EPI',          NULL,                                        'hygiene-securite'),
('c0000001-0000-0000-0000-000000000011','Ordinateurs et Laptops',      'PC de bureau et portables',        'c0000001-0000-0000-0000-000000000001',      'ordinateurs-laptops'),
('c0000001-0000-0000-0000-000000000012','Peripheriques',               'Claviers, souris, ecrans',         'c0000001-0000-0000-0000-000000000001',      'peripheriques'),
('c0000001-0000-0000-0000-000000000013','Reseaux et Connectivite',     'Switches, routeurs, cables',       'c0000001-0000-0000-0000-000000000001',      'reseaux-connectivite'),
('c0000001-0000-0000-0000-000000000014','Stockage',                    'SSD, HDD, cles USB, NAS',          'c0000001-0000-0000-0000-000000000001',      'stockage'),
('c0000001-0000-0000-0000-000000000021','Papier et Enveloppes',        'Ramettes, enveloppes',             'c0000001-0000-0000-0000-000000000002',      'papier-enveloppes'),
('c0000001-0000-0000-0000-000000000022','Stylos et Marqueurs',         'Stylos bille, feutres',            'c0000001-0000-0000-0000-000000000002',      'stylos-marqueurs'),
('c0000001-0000-0000-0000-000000000023','Classement et Archivage',     'Classeurs, chemises, boites',      'c0000001-0000-0000-0000-000000000002',      'classement-archivage'),
('c0000001-0000-0000-0000-000000000024','Consommables impression',     'Toners, cartouches',               'c0000001-0000-0000-0000-000000000002',      'consommables-impression'),
('c0000001-0000-0000-0000-000000000031','Bureaux et Tables',           'Bureaux individuels, tables',      'c0000001-0000-0000-0000-000000000003',      'bureaux-tables'),
('c0000001-0000-0000-0000-000000000032','Sieges et Ergonomie',         'Chaises, fauteuils ergo',          'c0000001-0000-0000-0000-000000000003',      'sieges-ergonomie'),
('c0000001-0000-0000-0000-000000000033','Rangement',                   'Armoires, caissons, etageres',     'c0000001-0000-0000-0000-000000000003',      'rangement');

INSERT INTO cat.produit (id, reference, nom, description, categorie_id, tva_id, prix_achat_ht, prix_vente_ht, unite, poids_kg, code_ean) VALUES
('a0000001-0001-0001-0001-000000000001','ORD-001','Laptop ProBook 15 Core i7',    'PC portable pro Intel i7-1265U 16Go 512Go SSD',  'c0000001-0000-0000-0000-000000000011', 1, 649.00,  1099.00,'piece',1.85,'3700000100001'),
('a0000001-0001-0001-0001-000000000002','ORD-002','Laptop UltraSlim 14 Core i5',  'Ultra-portable i5-1235U 8Go 256Go 14 FHD',       'c0000001-0000-0000-0000-000000000011', 1, 489.00,   799.00,'piece',1.35,'3700000100002'),
('a0000001-0001-0001-0001-000000000003','ORD-003','Station de travail Tower i9',  'PC puissant i9-12900 32Go 1To SSD+2To HDD',      'c0000001-0000-0000-0000-000000000011', 1,1199.00,  1899.00,'piece',8.20,'3700000100003'),
('a0000001-0001-0001-0001-000000000004','ORD-004','Chromebook Etudiant 11.6',     'Chromebook Intel Celeron 4Go 64Go',               'c0000001-0000-0000-0000-000000000011', 1, 189.00,   299.00,'piece',1.10,'3700000100004'),
('a0000001-0001-0001-0001-000000000005','ORD-005','Laptop Gaming 17 RTX 4060',    'PC gaming i7 16Go 1To NVMe RTX 4060',             'c0000001-0000-0000-0000-000000000011', 1, 999.00,  1599.00,'piece',2.90,'3700000100005'),
('a0000001-0001-0001-0001-000000000006','PER-001','Ecran 27 4K IPS 60Hz',         'Moniteur pro 3840x2160 IPS HDMI DP USB-C',        'c0000001-0000-0000-0000-000000000012', 1, 279.00,   449.00,'piece',5.60,'3700000200001'),
('a0000001-0001-0001-0001-000000000007','PER-002','Clavier mecanique sans fil',   'Cherry MX Brown Bluetooth 87 touches',            'c0000001-0000-0000-0000-000000000012', 1,  55.00,    89.00,'piece',0.85,'3700000200002'),
('a0000001-0001-0001-0001-000000000008','PER-003','Souris ergonomique verticale', 'Souris verticale sans fil 2400dpi',               'c0000001-0000-0000-0000-000000000012', 1,  29.00,    49.00,'piece',0.15,'3700000200003'),
('a0000001-0001-0001-0001-000000000009','PER-004','Imprimante laser couleur A4',  'Imprimante laser 22ppm recto-verso Wi-Fi NFC',    'c0000001-0000-0000-0000-000000000012', 1, 299.00,   499.00,'piece',18.50,'3700000200004'),
('a0000001-0001-0001-0001-000000000010','PER-005','Hub USB-C 12 en 1',            'Hub 12 ports HDMI 4K USB 3.1 Ethernet 100W',     'c0000001-0000-0000-0000-000000000012', 1,  39.00,    69.00,'piece',0.21,'3700000200005'),
('a0000001-0001-0001-0001-000000000011','PER-006','Docking station Thunderbolt 4','Dock TB4 4K dual 96W charge',                    'c0000001-0000-0000-0000-000000000012', 1, 179.00,   299.00,'piece',0.45,'3700000200006'),
('a0000001-0001-0001-0001-000000000012','RES-001','Switch manageable 24 ports PoE','Switch Gigabit 24p PoE+ 2 SFP SNMP VLAN',       'c0000001-0000-0000-0000-000000000013', 1, 349.00,   599.00,'piece',3.20,'3700000300001'),
('a0000001-0001-0001-0001-000000000013','RES-002','Routeur Wi-Fi 6 AX3000',       'Double bande Wi-Fi 6 3000Mbps 4 ports Giga',     'c0000001-0000-0000-0000-000000000013', 1, 119.00,   199.00,'piece',0.68,'3700000300002'),
('a0000001-0001-0001-0001-000000000014','RES-003','Cable RJ45 Cat6 5m lot 10',    'Lot 10 cables Cat6 FTP 5m',                      'c0000001-0000-0000-0000-000000000013', 1,  22.00,    38.00,'lot', 1.20,'3700000300003'),
('a0000001-0001-0001-0001-000000000015','RES-004','Point acces Wi-Fi 6 Plafond',  'AP Wi-Fi 6 1800Mbps PoE gestion centralisee',    'c0000001-0000-0000-0000-000000000013', 1, 149.00,   249.00,'piece',0.42,'3700000300004'),
('a0000001-0001-0001-0001-000000000016','STK-001','SSD NVMe 1To M.2 PCIe 4.0',   'M.2 2280 NVMe PCIe 4.0 1To 7000Mo/s',           'c0000001-0000-0000-0000-000000000014', 1,  69.00,   119.00,'piece',0.01,'3700000400001'),
('a0000001-0001-0001-0001-000000000017','STK-002','Disque dur externe USB 2To',   'HDD 2.5 2To USB 3.0 5400rpm',                   'c0000001-0000-0000-0000-000000000014', 1,  44.00,    79.00,'piece',0.16,'3700000400002'),
('a0000001-0001-0001-0001-000000000018','STK-003','Cle USB 3.1 128Go',            'Cle USB 3.1 128Go 130Mo/s retractable',          'c0000001-0000-0000-0000-000000000014', 1,   9.00,    18.00,'piece',0.01,'3700000400003'),
('a0000001-0001-0001-0001-000000000019','STK-004','NAS 4 baies reseau',           'NAS 4 baies Gigabit ARM 4 coeurs 2Go',           'c0000001-0000-0000-0000-000000000014', 1, 259.00,   429.00,'piece',1.85,'3700000400004'),
('a0000001-0001-0001-0001-000000000020','PAP-001','Ramette papier A4 80g 500F',   'Papier blanc A4 80g/m2 certifie FSC',            'c0000001-0000-0000-0000-000000000021', 3,   3.20,     5.90,'ramette',2.50,'3700000500001'),
('a0000001-0001-0001-0001-000000000021','PAP-002','Ramette papier A4 90g 500F',   'Papier premium A4 90g/m2 blanc ultra',           'c0000001-0000-0000-0000-000000000021', 3,   4.50,     7.90,'ramette',2.80,'3700000500002'),
('a0000001-0001-0001-0001-000000000022','PAP-003','Enveloppes DL fenetree bte 500','Enveloppes DL fenetre adhesive (500)',           'c0000001-0000-0000-0000-000000000021', 3,   9.00,    16.90,'boite', 2.00,'3700000500003'),
('a0000001-0001-0001-0001-000000000023','STY-001','Stylo bille Bic Cristal bte50','Stylo bille noir lot 50',                        'c0000001-0000-0000-0000-000000000022', 1,   5.50,    10.90,'boite', 0.25,'3700000600001'),
('a0000001-0001-0001-0001-000000000024','STY-002','Surligneur Stabilo lot 10',    'Surligneurs Boss 10 couleurs',                   'c0000001-0000-0000-0000-000000000022', 1,   5.00,     9.90,'lot',  0.12,'3700000600002'),
('a0000001-0001-0001-0001-000000000025','CLS-001','Classeur 8cm dos large lot5',  'Classeur PP dos 8cm A4 lot 5',                  'c0000001-0000-0000-0000-000000000023', 1,   8.50,    16.90,'lot',  1.80,'3700000700001'),
('a0000001-0001-0001-0001-000000000026','CLS-002','Boite archives A4 carton lot5','Boites archives carton A4 lot 5',               'c0000001-0000-0000-0000-000000000023', 1,   7.50,    13.90,'lot',  2.10,'3700000700002'),
('a0000001-0001-0001-0001-000000000027','CON-001','Toner laser noir HP compatible','Toner HP LaserJet Pro M404 3000p',             'c0000001-0000-0000-0000-000000000024', 1,  24.00,    44.90,'piece',0.58,'3700000800001'),
('a0000001-0001-0001-0001-000000000028','CON-002','Toner laser couleur CMYK set', 'Kit 4 toners HP CLJ M255',                      'c0000001-0000-0000-0000-000000000024', 1,  59.00,    99.00,'kit',  1.80,'3700000800002'),
('a0000001-0001-0001-0001-000000000029','MOB-001','Bureau droit 160x80 reglable', 'Bureau reglable 68-120cm chene/blanc',          'c0000001-0000-0000-0000-000000000031', 1, 239.00,   399.00,'piece',25.00,'3700000900001'),
('a0000001-0001-0001-0001-000000000030','MOB-002','Table de reunion 200x100',     'Table ovale 200x100 gris metal noir 8p',        'c0000001-0000-0000-0000-000000000031', 1, 349.00,   599.00,'piece',45.00,'3700000900002'),
('a0000001-0001-0001-0001-000000000031','MOB-003','Bureau angle 140x140',         'Bureau angle reversible blanc/hetre',           'c0000001-0000-0000-0000-000000000031', 1, 289.00,   489.00,'piece',32.00,'3700000900003'),
('a0000001-0001-0001-0001-000000000032','SIE-001','Chaise bureau ergonomique',    'Fauteuil ergo reglable accoudoirs mesh',        'c0000001-0000-0000-0000-000000000032', 1, 179.00,   299.00,'piece',13.50,'3700001000001'),
('a0000001-0001-0001-0001-000000000033','SIE-002','Chaise visiteur empilable',    'Chaise 4 pieds polyurethane gris',              'c0000001-0000-0000-0000-000000000032', 1,  55.00,    99.00,'piece', 4.80,'3700001000002'),
('a0000001-0001-0001-0001-000000000034','RAN-001','Armoire rideau 100x198',       'Armoire coulissante 100x46x198 alu',            'c0000001-0000-0000-0000-000000000033', 1, 299.00,   499.00,'piece',55.00,'3700001100001'),
('a0000001-0001-0001-0001-000000000035','RAN-002','Caisson mobile 3 tiroirs',     'Caisson roulettes 3 tiroirs serrure blanc',     'c0000001-0000-0000-0000-000000000033', 1,  99.00,   179.00,'piece',14.00,'3700001100002'),
('a0000001-0001-0001-0001-000000000036','HYG-001','Gel hydroalcoolique 5L',       'Gel desinfectant mains 5L pro',                 'c0000001-0000-0000-0000-000000000004', 2,  12.00,    22.00,'bidon',5.20,'3700001200001'),
('a0000001-0001-0001-0001-000000000037','HYG-002','Masques chirurgicaux bte50',   'Masques 3 plis type II EN14683 bte 50',         'c0000001-0000-0000-0000-000000000004', 2,   4.50,     8.90,'boite',0.25,'3700001200002');

-- ============================================================
--  INDEX
-- ============================================================
CREATE INDEX idx_produit_reference   ON cat.produit(reference);
CREATE INDEX idx_produit_categorie   ON cat.produit(categorie_id);
CREATE INDEX idx_produit_actif       ON cat.produit(actif);
CREATE INDEX idx_produit_nom_trgm    ON cat.produit USING gin(nom gin_trgm_ops);
CREATE INDEX idx_categorie_parent    ON cat.categorie(parent_id);
CREATE INDEX idx_categorie_slug      ON cat.categorie(slug);
CREATE INDEX idx_outbox_cat          ON cat.outbox_event(published, created_at) WHERE NOT published;
