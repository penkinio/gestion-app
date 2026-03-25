-- ============================================================
--  INVENTAIRE DATABASE — inventaire_db
--  Gestion physique des stocks par emplacement et entrepôt
--  Les produits ne sont référencés que par leur UUID (ref opaque)
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE SCHEMA IF NOT EXISTS inv;

-- Copie locale minimale des produits (ACL Catalogue)
CREATE TABLE inv.produit_ref (
    id          UUID         PRIMARY KEY,  -- même UUID que catalogue
    reference   VARCHAR(50)  NOT NULL,
    nom         VARCHAR(255) NOT NULL,
    unite       VARCHAR(30)  NOT NULL DEFAULT 'piece',
    synced_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE inv.entrepot (
    id              UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    nom             VARCHAR(150) NOT NULL,
    adresse         TEXT,
    code_postal     VARCHAR(10),
    ville           VARCHAR(100),
    responsable_id  UUID,  -- utilisateur_id (shared kernel)
    surface_m2      NUMERIC(10,2),
    actif           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE inv.emplacement (
    id              UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    entrepot_id     UUID        NOT NULL REFERENCES inv.entrepot(id) ON DELETE CASCADE,
    code            VARCHAR(30) NOT NULL,
    description     VARCHAR(200),
    type_emplacement VARCHAR(30) NOT NULL DEFAULT 'RAYONNAGE'
                        CHECK (type_emplacement IN ('RAYONNAGE','QUAI','ZONE_RECEPTION','ZONE_EXPEDITION','CONSIGNATION')),
    actif           BOOLEAN     NOT NULL DEFAULT TRUE,
    UNIQUE (entrepot_id, code)
);

CREATE TABLE inv.stock (
    id              UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    produit_id      UUID          NOT NULL REFERENCES inv.produit_ref(id),
    emplacement_id  UUID          NOT NULL REFERENCES inv.emplacement(id),
    quantite        NUMERIC(12,3) NOT NULL DEFAULT 0 CHECK (quantite >= 0),
    quantite_min    NUMERIC(12,3) NOT NULL DEFAULT 0,
    quantite_max    NUMERIC(12,3),
    reservee        NUMERIC(12,3) NOT NULL DEFAULT 0,
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    UNIQUE (produit_id, emplacement_id)
);

CREATE TABLE inv.mouvement_stock (
    id                  UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    produit_id          UUID          NOT NULL REFERENCES inv.produit_ref(id),
    emplacement_src_id  UUID          REFERENCES inv.emplacement(id),
    emplacement_dst_id  UUID          REFERENCES inv.emplacement(id),
    quantite            NUMERIC(12,3) NOT NULL CHECK (quantite > 0),
    type_mouvement      VARCHAR(30)   NOT NULL
                            CHECK (type_mouvement IN ('ENTREE','SORTIE','TRANSFERT','RETOUR_CLIENT','RETOUR_FOURNISSEUR','INVENTAIRE','PERTE','RESERVATION','LIBERATION')),
    reference_doc       VARCHAR(100),
    origine_service     VARCHAR(50),  -- quel service a déclenché le mouvement
    notes               TEXT,
    effectue_par        UUID,         -- utilisateur_id
    date_mouvement      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE inv.outbox_event (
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

-- Références produits (synchronisées depuis Catalogue)
INSERT INTO inv.produit_ref (id, reference, nom, unite) VALUES
('a0000001-0001-0001-0001-000000000001','ORD-001','Laptop ProBook 15 Core i7',   'piece'),
('a0000001-0001-0001-0001-000000000002','ORD-002','Laptop UltraSlim 14 Core i5', 'piece'),
('a0000001-0001-0001-0001-000000000003','ORD-003','Station de travail Tower i9', 'piece'),
('a0000001-0001-0001-0001-000000000004','ORD-004','Chromebook Etudiant 11.6',    'piece'),
('a0000001-0001-0001-0001-000000000005','ORD-005','Laptop Gaming 17 RTX 4060',   'piece'),
('a0000001-0001-0001-0001-000000000006','PER-001','Ecran 27 4K IPS',             'piece'),
('a0000001-0001-0001-0001-000000000007','PER-002','Clavier mecanique sans fil',  'piece'),
('a0000001-0001-0001-0001-000000000008','PER-003','Souris ergonomique',          'piece'),
('a0000001-0001-0001-0001-000000000009','PER-004','Imprimante laser couleur',    'piece'),
('a0000001-0001-0001-0001-000000000010','PER-005','Hub USB-C 12 en 1',           'piece'),
('a0000001-0001-0001-0001-000000000011','PER-006','Docking station TB4',         'piece'),
('a0000001-0001-0001-0001-000000000012','RES-001','Switch 24 ports PoE',         'piece'),
('a0000001-0001-0001-0001-000000000013','RES-002','Routeur Wi-Fi 6 AX3000',      'piece'),
('a0000001-0001-0001-0001-000000000014','RES-003','Cable RJ45 Cat6 lot10',       'lot'),
('a0000001-0001-0001-0001-000000000015','RES-004','Point acces Wi-Fi 6',         'piece'),
('a0000001-0001-0001-0001-000000000016','STK-001','SSD NVMe 1To M.2',            'piece'),
('a0000001-0001-0001-0001-000000000017','STK-002','Disque dur externe 2To',      'piece'),
('a0000001-0001-0001-0001-000000000018','STK-003','Cle USB 3.1 128Go',           'piece'),
('a0000001-0001-0001-0001-000000000019','STK-004','NAS 4 baies',                 'piece'),
('a0000001-0001-0001-0001-000000000020','PAP-001','Ramette papier A4 80g',       'ramette'),
('a0000001-0001-0001-0001-000000000021','PAP-002','Ramette papier A4 90g',       'ramette'),
('a0000001-0001-0001-0001-000000000029','MOB-001','Bureau droit 160x80',         'piece'),
('a0000001-0001-0001-0001-000000000030','MOB-002','Table reunion 200x100',       'piece'),
('a0000001-0001-0001-0001-000000000032','SIE-001','Chaise bureau ergonomique',   'piece'),
('a0000001-0001-0001-0001-000000000033','SIE-002','Chaise visiteur empilable',   'piece'),
('a0000001-0001-0001-0001-000000000036','HYG-001','Gel hydroalcoolique 5L',      'bidon'),
('a0000001-0001-0001-0001-000000000037','HYG-002','Masques chirurgicaux bte50',  'boite');

-- Entrepôts
INSERT INTO inv.entrepot (id, nom, adresse, code_postal, ville, surface_m2) VALUES
('e0000001-0001-0001-0001-000000000001','Entrepot Principal Paris', '45 Rue de la Logistique', '93100','Montreuil', 2500.00),
('e0000001-0001-0001-0001-000000000002','Entrepot Lyon Sud',        '12 Zone Industrielle Sud', '69800','Saint-Priest',1200.00),
('e0000001-0001-0001-0001-000000000003','Showroom Paris',           '8 Boulevard Haussmann',    '75009','Paris',       350.00);

-- Emplacements
INSERT INTO inv.emplacement (id, entrepot_id, code, description, type_emplacement) VALUES
('ea000001-0001-0001-0001-000000000001','e0000001-0001-0001-0001-000000000001','A-01-01','Allee A Informatique',      'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000002','e0000001-0001-0001-0001-000000000001','A-02-01','Allee A Peripheriques',     'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000003','e0000001-0001-0001-0001-000000000001','B-01-01','Allee B Reseau',            'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000004','e0000001-0001-0001-0001-000000000001','B-02-01','Allee B Stockage',          'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000005','e0000001-0001-0001-0001-000000000001','C-01-01','Allee C Fournitures',       'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000006','e0000001-0001-0001-0001-000000000001','C-02-01','Allee C Hygiene',           'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000007','e0000001-0001-0001-0001-000000000001','RECEP-P','Zone Reception Paris',      'ZONE_RECEPTION'),
('ea000001-0001-0001-0001-000000000008','e0000001-0001-0001-0001-000000000001','EXPED-P','Zone Expedition Paris',     'ZONE_EXPEDITION'),
('ea000001-0001-0001-0001-000000000009','e0000001-0001-0001-0001-000000000002','L-01-01','Travee 01 Mobilier Lyon',   'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000010','e0000001-0001-0001-0001-000000000002','L-01-02','Travee 01 Sieges Lyon',     'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000011','e0000001-0001-0001-0001-000000000002','L-02-01','Travee 02 Info Lyon',       'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000012','e0000001-0001-0001-0001-000000000002','RECEP-L','Zone Reception Lyon',       'ZONE_RECEPTION'),
('ea000001-0001-0001-0001-000000000013','e0000001-0001-0001-0001-000000000003','SHOW-INF','Espace demo informatique', 'RAYONNAGE'),
('ea000001-0001-0001-0001-000000000014','e0000001-0001-0001-0001-000000000003','SHOW-MOB','Espace demo mobilier',     'RAYONNAGE');

-- Stocks initiaux
INSERT INTO inv.stock (produit_id, emplacement_id, quantite, quantite_min, quantite_max) VALUES
('a0000001-0001-0001-0001-000000000001','ea000001-0001-0001-0001-000000000001', 12, 5,  50),
('a0000001-0001-0001-0001-000000000002','ea000001-0001-0001-0001-000000000001', 18, 5,  60),
('a0000001-0001-0001-0001-000000000003','ea000001-0001-0001-0001-000000000001',  5, 2,  20),
('a0000001-0001-0001-0001-000000000004','ea000001-0001-0001-0001-000000000001', 20, 5,  80),
('a0000001-0001-0001-0001-000000000005','ea000001-0001-0001-0001-000000000001',  7, 3,  25),
('a0000001-0001-0001-0001-000000000006','ea000001-0001-0001-0001-000000000002', 25, 5,  80),
('a0000001-0001-0001-0001-000000000007','ea000001-0001-0001-0001-000000000002', 40,10, 150),
('a0000001-0001-0001-0001-000000000008','ea000001-0001-0001-0001-000000000002', 50,10, 200),
('a0000001-0001-0001-0001-000000000009','ea000001-0001-0001-0001-000000000002',  8, 3,  30),
('a0000001-0001-0001-0001-000000000010','ea000001-0001-0001-0001-000000000002', 60,15, 200),
('a0000001-0001-0001-0001-000000000011','ea000001-0001-0001-0001-000000000002', 15, 5,  50),
('a0000001-0001-0001-0001-000000000012','ea000001-0001-0001-0001-000000000003', 10, 3,  30),
('a0000001-0001-0001-0001-000000000013','ea000001-0001-0001-0001-000000000003', 22, 5,  60),
('a0000001-0001-0001-0001-000000000014','ea000001-0001-0001-0001-000000000003', 80,20, 300),
('a0000001-0001-0001-0001-000000000015','ea000001-0001-0001-0001-000000000003', 18, 5,  50),
('a0000001-0001-0001-0001-000000000016','ea000001-0001-0001-0001-000000000004', 45,10, 150),
('a0000001-0001-0001-0001-000000000017','ea000001-0001-0001-0001-000000000004', 35, 8, 120),
('a0000001-0001-0001-0001-000000000018','ea000001-0001-0001-0001-000000000004',120,30, 500),
('a0000001-0001-0001-0001-000000000019','ea000001-0001-0001-0001-000000000004',  6, 2,  20),
('a0000001-0001-0001-0001-000000000020','ea000001-0001-0001-0001-000000000005',500,100,2000),
('a0000001-0001-0001-0001-000000000021','ea000001-0001-0001-0001-000000000005',300,50, 1000),
('a0000001-0001-0001-0001-000000000036','ea000001-0001-0001-0001-000000000006', 80,20, 300),
('a0000001-0001-0001-0001-000000000037','ea000001-0001-0001-0001-000000000006',200,50, 800),
('a0000001-0001-0001-0001-000000000029','ea000001-0001-0001-0001-000000000009',  8, 2,  20),
('a0000001-0001-0001-0001-000000000030','ea000001-0001-0001-0001-000000000009',  4, 1,  10),
('a0000001-0001-0001-0001-000000000032','ea000001-0001-0001-0001-000000000010', 20, 5,  60),
('a0000001-0001-0001-0001-000000000033','ea000001-0001-0001-0001-000000000010', 40,10, 120),
('a0000001-0001-0001-0001-000000000001','ea000001-0001-0001-0001-000000000013',  2, 1,   5),
('a0000001-0001-0001-0001-000000000006','ea000001-0001-0001-0001-000000000013',  3, 1,   5),
('a0000001-0001-0001-0001-000000000029','ea000001-0001-0001-0001-000000000014',  1, 1,   3),
('a0000001-0001-0001-0001-000000000032','ea000001-0001-0001-0001-000000000014',  3, 1,   5);

-- Mouvements initiaux
INSERT INTO inv.mouvement_stock (produit_id, emplacement_src_id, emplacement_dst_id, quantite, type_mouvement, reference_doc, origine_service, date_mouvement) VALUES
('a0000001-0001-0001-0001-000000000001', NULL, 'ea000001-0001-0001-0001-000000000007', 20,'ENTREE','BL-2024-001','approvisionnement','2024-01-15 09:30:00'),
('a0000001-0001-0001-0001-000000000001','ea000001-0001-0001-0001-000000000007','ea000001-0001-0001-0001-000000000001', 20,'TRANSFERT','TR-2024-001','inventaire','2024-01-15 14:00:00'),
('a0000001-0001-0001-0001-000000000006', NULL, 'ea000001-0001-0001-0001-000000000007', 30,'ENTREE','BL-2024-002','approvisionnement','2024-01-20 10:15:00'),
('a0000001-0001-0001-0001-000000000006','ea000001-0001-0001-0001-000000000007','ea000001-0001-0001-0001-000000000002', 30,'TRANSFERT','TR-2024-002','inventaire','2024-01-20 16:00:00'),
('a0000001-0001-0001-0001-000000000001','ea000001-0001-0001-0001-000000000001', NULL,  3,'SORTIE','CC-2024-0001','ventes','2024-02-10 11:00:00'),
('a0000001-0001-0001-0001-000000000020','ea000001-0001-0001-0001-000000000005', NULL, 50,'SORTIE','CC-2024-0003','ventes','2024-02-18 09:00:00'),
('a0000001-0001-0001-0001-000000000018','ea000001-0001-0001-0001-000000000004', NULL,  3,'PERTE','PERTE-2024-001','inventaire','2024-04-15 09:00:00');

-- ============================================================
--  VUES
-- ============================================================
CREATE OR REPLACE VIEW inv.v_stock_etat AS
SELECT
    s.id,
    p.reference,
    p.nom          AS produit_nom,
    e.nom          AS entrepot,
    em.code        AS emplacement,
    s.quantite,
    s.quantite_min,
    s.quantite_max,
    s.reservee,
    s.quantite - s.reservee AS disponible,
    CASE
        WHEN s.quantite = 0                   THEN 'RUPTURE'
        WHEN s.quantite <= s.quantite_min     THEN 'ALERTE'
        WHEN s.quantite_max IS NOT NULL
         AND s.quantite >= s.quantite_max     THEN 'SURSTOCK'
        ELSE 'OK'
    END AS niveau_stock
FROM inv.stock s
JOIN inv.produit_ref  p  ON p.id = s.produit_id
JOIN inv.emplacement  em ON em.id = s.emplacement_id
JOIN inv.entrepot     e  ON e.id = em.entrepot_id;

-- ============================================================
--  INDEX
-- ============================================================
CREATE INDEX idx_stock_produit        ON inv.stock(produit_id);
CREATE INDEX idx_stock_emplacement    ON inv.stock(emplacement_id);
CREATE INDEX idx_stock_alerte         ON inv.stock(produit_id) WHERE quantite <= quantite_min;
CREATE INDEX idx_mvt_produit          ON inv.mouvement_stock(produit_id);
CREATE INDEX idx_mvt_date             ON inv.mouvement_stock(date_mouvement DESC);
CREATE INDEX idx_mvt_type             ON inv.mouvement_stock(type_mouvement);
CREATE INDEX idx_outbox_inv           ON inv.outbox_event(published, created_at) WHERE NOT published;
