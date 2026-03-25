-- ============================================================
--  APPROVISIONNEMENT DATABASE — appro_db
--  Gestion des fournisseurs et des commandes d'achat
--  Émet LivraisonRecue → consommé par Inventaire via ACL
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE SCHEMA IF NOT EXISTS appro;

-- Copie locale minimale des produits (ACL Catalogue)
CREATE TABLE appro.produit_ref (
    id              UUID         PRIMARY KEY,
    reference       VARCHAR(50)  NOT NULL,
    nom             VARCHAR(255) NOT NULL,
    prix_achat_cible NUMERIC(12,4),
    unite           VARCHAR(30)  NOT NULL DEFAULT 'piece',
    synced_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE appro.fournisseur (
    id                      UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    nom                     VARCHAR(200) NOT NULL,
    email                   VARCHAR(255),
    telephone               VARCHAR(20),
    adresse                 TEXT,
    code_postal             VARCHAR(10),
    ville                   VARCHAR(100),
    pays                    VARCHAR(100) NOT NULL DEFAULT 'France',
    siret                   VARCHAR(17),
    iban                    VARCHAR(34),
    conditions_paiement     VARCHAR(100),
    delai_paiement_jours    INT          NOT NULL DEFAULT 30,
    note                    TEXT,
    score_evaluation        NUMERIC(3,1),
    actif                   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE appro.contact_fournisseur (
    id              UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    fournisseur_id  UUID         NOT NULL REFERENCES appro.fournisseur(id) ON DELETE CASCADE,
    nom             VARCHAR(100) NOT NULL,
    prenom          VARCHAR(100),
    email           VARCHAR(255),
    telephone       VARCHAR(20),
    poste           VARCHAR(100),
    principal       BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE appro.fournisseur_produit (
    id              UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    fournisseur_id  UUID          NOT NULL REFERENCES appro.fournisseur(id),
    produit_id      UUID          NOT NULL REFERENCES appro.produit_ref(id),
    prix            NUMERIC(12,4) NOT NULL,
    delai_livraison INT           NOT NULL DEFAULT 5,
    ref_fournisseur VARCHAR(100),
    principal       BOOLEAN       NOT NULL DEFAULT FALSE,
    actif           BOOLEAN       NOT NULL DEFAULT TRUE,
    UNIQUE (fournisseur_id, produit_id)
);

CREATE TABLE appro.commande_achat (
    id                      UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    numero                  VARCHAR(30)   NOT NULL UNIQUE,
    fournisseur_id          UUID          NOT NULL REFERENCES appro.fournisseur(id),
    cree_par                UUID,  -- utilisateur_id
    date_commande           TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    date_livraison_prevue   DATE,
    date_livraison_reelle   DATE,
    statut                  VARCHAR(30)   NOT NULL DEFAULT 'BROUILLON'
                                CHECK (statut IN ('BROUILLON','ENVOYEE','CONFIRMEE','PARTIELLEMENT_RECUE','RECUE','ANNULEE')),
    montant_ht              NUMERIC(14,4) NOT NULL DEFAULT 0,
    montant_ttc             NUMERIC(14,4) NOT NULL DEFAULT 0,
    notes                   TEXT,
    created_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE appro.ligne_commande_achat (
    id                  UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    commande_achat_id   UUID          NOT NULL REFERENCES appro.commande_achat(id) ON DELETE CASCADE,
    produit_id          UUID          NOT NULL REFERENCES appro.produit_ref(id),
    quantite_commandee  NUMERIC(12,3) NOT NULL CHECK (quantite_commandee > 0),
    prix_unitaire_ht    NUMERIC(12,4) NOT NULL,
    quantite_recue      NUMERIC(12,3) NOT NULL DEFAULT 0,
    statut_ligne        VARCHAR(20)   NOT NULL DEFAULT 'EN_ATTENTE'
                            CHECK (statut_ligne IN ('EN_ATTENTE','PARTIELLE','SOLDEE','ANNULEE'))
);

CREATE TABLE appro.outbox_event (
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
INSERT INTO appro.produit_ref (id, reference, nom, prix_achat_cible, unite) VALUES
('a0000001-0001-0001-0001-000000000001','ORD-001','Laptop ProBook 15 Core i7',  649.00,'piece'),
('a0000001-0001-0001-0001-000000000002','ORD-002','Laptop UltraSlim 14 Core i5',489.00,'piece'),
('a0000001-0001-0001-0001-000000000003','ORD-003','Station de travail Tower i9',1199.00,'piece'),
('a0000001-0001-0001-0001-000000000005','ORD-005','Laptop Gaming 17 RTX 4060',  999.00,'piece'),
('a0000001-0001-0001-0001-000000000006','PER-001','Ecran 27 4K IPS',            279.00,'piece'),
('a0000001-0001-0001-0001-000000000007','PER-002','Clavier mecanique',           55.00,'piece'),
('a0000001-0001-0001-0001-000000000008','PER-003','Souris ergonomique',          29.00,'piece'),
('a0000001-0001-0001-0001-000000000012','RES-001','Switch 24 ports PoE',        349.00,'piece'),
('a0000001-0001-0001-0001-000000000013','RES-002','Routeur Wi-Fi 6',            119.00,'piece'),
('a0000001-0001-0001-0001-000000000016','STK-001','SSD NVMe 1To',               69.00,'piece'),
('a0000001-0001-0001-0001-000000000017','STK-002','HDD externe 2To',            44.00,'piece'),
('a0000001-0001-0001-0001-000000000018','STK-003','Cle USB 128Go',               9.00,'piece'),
('a0000001-0001-0001-0001-000000000020','PAP-001','Ramette papier A4 80g',       3.20,'ramette'),
('a0000001-0001-0001-0001-000000000021','PAP-002','Ramette papier A4 90g',       4.50,'ramette'),
('a0000001-0001-0001-0001-000000000027','CON-001','Toner noir HP',              24.00,'piece'),
('a0000001-0001-0001-0001-000000000028','CON-002','Kit toner couleur HP',       59.00,'kit'),
('a0000001-0001-0001-0001-000000000029','MOB-001','Bureau droit 160x80',       239.00,'piece'),
('a0000001-0001-0001-0001-000000000032','SIE-001','Chaise ergonomique',        179.00,'piece'),
('a0000001-0001-0001-0001-000000000033','SIE-002','Chaise visiteur',            55.00,'piece'),
('a0000001-0001-0001-0001-000000000036','HYG-001','Gel hydroalcoolique 5L',     12.00,'bidon'),
('a0000001-0001-0001-0001-000000000037','HYG-002','Masques chirurgicaux',        4.50,'boite');

INSERT INTO appro.fournisseur (id, nom, email, telephone, ville, pays, siret, conditions_paiement, delai_paiement_jours) VALUES
('f0000001-0001-0001-0001-000000000001','TechDistrib SAS',      'contact@techdistrib.fr',    '01 23 45 67 89','Paris',     'France','12345678901234','30 jours fin de mois',30),
('f0000001-0001-0001-0001-000000000002','BuroConcept SARL',     'achats@buroconcept.fr',     '04 56 78 90 12','Lyon',      'France','23456789012345','45 jours',            45),
('f0000001-0001-0001-0001-000000000003','EcoFournitures SA',    'info@ecofournitures.com',   '05 67 89 01 23','Bordeaux',  'France','34567890123456','30 jours',            30),
('f0000001-0001-0001-0001-000000000004','ElecPro Distribution', 'ventes@elecpro.fr',         '02 34 56 78 90','Nantes',    'France','45678901234567','60 jours',            60),
('f0000001-0001-0001-0001-000000000005','MediaTech GmbH',       'kontakt@mediatech.de',      '+49 30 1234567','Berlin',    'Allemagne','67890123456789','30 jours nets',    30),
('f0000001-0001-0001-0001-000000000006','Papeterie du Midi',    'commandes@papeterie-midi.fr','04 91 23 45 67','Marseille', 'France','78901234567890','30 jours fin de mois',30),
('f0000001-0001-0001-0001-000000000007','Mobilier Pro France',  'pro@mobilierpro.fr',        '03 20 34 56 78','Lille',     'France','89012345678901','45 jours fin de mois',45),
('f0000001-0001-0001-0001-000000000008','GreenSupply SCOP',     'contact@greensupply.coop',  '05 63 45 67 89','Toulouse',  'France','90123456789012','30 jours',            30);

INSERT INTO appro.contact_fournisseur (fournisseur_id, nom, prenom, email, poste, principal) VALUES
('f0000001-0001-0001-0001-000000000001','Renard','Marc',    'marc.renard@techdistrib.fr',  'Responsable commercial',TRUE),
('f0000001-0001-0001-0001-000000000002','Blanc', 'Henri',   'henri.blanc@buroconcept.fr',  'Directeur commercial', TRUE),
('f0000001-0001-0001-0001-000000000003','Vidal', 'Anne',    'anne.vidal@ecofournitures.com','Commerciale',          TRUE),
('f0000001-0001-0001-0001-000000000004','Mercier','Julien', 'julien.mercier@elecpro.fr',   'Charge de compte',     TRUE),
('f0000001-0001-0001-0001-000000000005','Schmidt','Klaus',  'k.schmidt@mediatech.de',      'Vertrieb',             TRUE),
('f0000001-0001-0001-0001-000000000006','Faure', 'Nicolas', 'nicolas.faure@papeterie-midi.fr','Commercial',        TRUE),
('f0000001-0001-0001-0001-000000000007','Guerin','Isabelle','isabelle.guerin@mobilierpro.fr','Resp. grands comptes',TRUE),
('f0000001-0001-0001-0001-000000000008','Rolland','Theo',   'theo.rolland@greensupply.coop','Coordinateur achats', TRUE);

INSERT INTO appro.fournisseur_produit (fournisseur_id, produit_id, prix, delai_livraison, ref_fournisseur, principal) VALUES
('f0000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000001', 645.00,3,'TD-LPB15I7', TRUE),
('f0000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000002', 485.00,3,'TD-LPUS14', TRUE),
('f0000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000005', 995.00,5,'TD-LPGMR17',TRUE),
('f0000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000006', 275.00,4,'TD-MON27K4',TRUE),
('f0000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000007',  53.00,3,'TD-KBMEC',  TRUE),
('f0000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000008',  27.00,2,'TD-SOERGO', TRUE),
('f0000001-0001-0001-0001-000000000004','a0000001-0001-0001-0001-000000000012', 345.00,7,'EP-SW24POE',TRUE),
('f0000001-0001-0001-0001-000000000004','a0000001-0001-0001-0001-000000000013', 115.00,4,'EP-RWIFI6', TRUE),
('f0000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000016',  67.00,4,'MT-SSD1T4', TRUE),
('f0000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000017',  42.00,3,'MT-HDD2T',  TRUE),
('f0000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000018',   8.50,2,'MT-USB128', TRUE),
('f0000001-0001-0001-0001-000000000006','a0000001-0001-0001-0001-000000000020',   3.10,1,'PM-RAM80',  TRUE),
('f0000001-0001-0001-0001-000000000006','a0000001-0001-0001-0001-000000000021',   4.30,1,'PM-RAM90',  TRUE),
('f0000001-0001-0001-0001-000000000002','a0000001-0001-0001-0001-000000000027',  22.50,3,'BC-TONHPN', TRUE),
('f0000001-0001-0001-0001-000000000002','a0000001-0001-0001-0001-000000000028',  57.00,3,'BC-TONHPC4',TRUE),
('f0000001-0001-0001-0001-000000000007','a0000001-0001-0001-0001-000000000029', 235.00,10,'MP-BD160', TRUE),
('f0000001-0001-0001-0001-000000000007','a0000001-0001-0001-0001-000000000032', 175.00,10,'MP-CHERG', TRUE),
('f0000001-0001-0001-0001-000000000007','a0000001-0001-0001-0001-000000000033',  52.00,7, 'MP-CHVIS', TRUE),
('f0000001-0001-0001-0001-000000000003','a0000001-0001-0001-0001-000000000036',  11.50,2,'EF-GEL5L',  TRUE),
('f0000001-0001-0001-0001-000000000003','a0000001-0001-0001-0001-000000000037',   4.20,2,'EF-MSK50',  TRUE),
('f0000001-0001-0001-0001-000000000008','a0000001-0001-0001-0001-000000000036',  11.80,3,'GS-GEL5L',  FALSE),
('f0000001-0001-0001-0001-000000000008','a0000001-0001-0001-0001-000000000037',   4.40,2,'GS-MSK50',  FALSE);

INSERT INTO appro.commande_achat (id,numero,fournisseur_id,date_commande,date_livraison_prevue,date_livraison_reelle,statut,montant_ht,montant_ttc) VALUES
('ca000001-0001-0001-0001-000000000001','CA-2024-001','f0000001-0001-0001-0001-000000000001','2024-01-10','2024-01-15','2024-01-15','RECUE',   34160.00,40992.00),
('ca000001-0001-0001-0001-000000000002','CA-2024-002','f0000001-0001-0001-0001-000000000004','2024-01-18','2024-01-25','2024-01-27','RECUE',    8975.00,10770.00),
('ca000001-0001-0001-0001-000000000003','CA-2024-003','f0000001-0001-0001-0001-000000000006','2024-01-20','2024-01-23','2024-01-22','RECUE',    3560.00, 4272.00),
('ca000001-0001-0001-0001-000000000004','CA-2024-004','f0000001-0001-0001-0001-000000000005','2024-02-08','2024-02-14','2024-02-15','RECUE',    5880.00, 7056.00),
('ca000001-0001-0001-0001-000000000005','CA-2024-005','f0000001-0001-0001-0001-000000000007','2024-04-05','2024-04-20','2024-04-22','RECUE',   13550.00,16260.00),
('ca000001-0001-0001-0001-000000000006','CA-2024-006','f0000001-0001-0001-0001-000000000001','2024-05-15','2024-05-22', NULL,        'CONFIRMEE',28750.00,34500.00);

INSERT INTO appro.ligne_commande_achat (commande_achat_id,produit_id,quantite_commandee,prix_unitaire_ht,quantite_recue,statut_ligne) VALUES
('ca000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000001', 20, 645.00, 20,'SOLDEE'),
('ca000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000002', 30, 485.00, 30,'SOLDEE'),
('ca000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000007', 50,  53.00, 50,'SOLDEE'),
('ca000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000008', 80,  27.00, 80,'SOLDEE'),
('ca000001-0001-0001-0001-000000000002','a0000001-0001-0001-0001-000000000012',  8, 345.00,  8,'SOLDEE'),
('ca000001-0001-0001-0001-000000000002','a0000001-0001-0001-0001-000000000013', 15, 115.00, 15,'SOLDEE'),
('ca000001-0001-0001-0001-000000000003','a0000001-0001-0001-0001-000000000020',600,   3.10,600,'SOLDEE'),
('ca000001-0001-0001-0001-000000000003','a0000001-0001-0001-0001-000000000021',200,   4.30,200,'SOLDEE'),
('ca000001-0001-0001-0001-000000000004','a0000001-0001-0001-0001-000000000016', 60,  67.00, 60,'SOLDEE'),
('ca000001-0001-0001-0001-000000000004','a0000001-0001-0001-0001-000000000017', 50,  42.00, 50,'SOLDEE'),
('ca000001-0001-0001-0001-000000000004','a0000001-0001-0001-0001-000000000018',200,   8.50,200,'SOLDEE'),
('ca000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000029', 10, 235.00, 10,'SOLDEE'),
('ca000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000032', 25, 175.00, 25,'SOLDEE'),
('ca000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000033', 40,  52.00, 40,'SOLDEE'),
('ca000001-0001-0001-0001-000000000006','a0000001-0001-0001-0001-000000000001', 20, 645.00,  0,'EN_ATTENTE'),
('ca000001-0001-0001-0001-000000000006','a0000001-0001-0001-0001-000000000005', 10, 995.00,  0,'EN_ATTENTE'),
('ca000001-0001-0001-0001-000000000006','a0000001-0001-0001-0001-000000000006', 15, 275.00,  0,'EN_ATTENTE');

-- INDEX
CREATE INDEX idx_fournisseur_actif ON appro.fournisseur(actif);
CREATE INDEX idx_fp_fournisseur    ON appro.fournisseur_produit(fournisseur_id);
CREATE INDEX idx_fp_produit        ON appro.fournisseur_produit(produit_id);
CREATE INDEX idx_fp_principal      ON appro.fournisseur_produit(produit_id) WHERE principal;
CREATE INDEX idx_ca_fournisseur    ON appro.commande_achat(fournisseur_id);
CREATE INDEX idx_ca_statut         ON appro.commande_achat(statut);
CREATE INDEX idx_ca_date           ON appro.commande_achat(date_commande DESC);
CREATE INDEX idx_outbox_appro      ON appro.outbox_event(published, created_at) WHERE NOT published;
