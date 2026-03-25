-- ============================================================
--  VENTES & FACTURATION DATABASE — ventes_db
--  Clients, commandes, factures, paiements, avoirs
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE SCHEMA IF NOT EXISTS ven;

-- Snapshot produit au moment de la commande (dénormalisé intentionnel)
CREATE TABLE ven.produit_snapshot (
    id              UUID          PRIMARY KEY,
    reference       VARCHAR(50)   NOT NULL,
    nom             VARCHAR(255)  NOT NULL,
    unite           VARCHAR(30)   NOT NULL DEFAULT 'piece',
    tva_id          INTEGER       NOT NULL,
    taux_tva        NUMERIC(5,2)  NOT NULL,
    synced_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE ven.client (
    id              UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    nom             VARCHAR(200)  NOT NULL,
    prenom          VARCHAR(100),
    email           VARCHAR(255)  UNIQUE,
    telephone       VARCHAR(20),
    adresse         TEXT,
    code_postal     VARCHAR(10),
    ville           VARCHAR(100),
    pays            VARCHAR(100)  NOT NULL DEFAULT 'France',
    siret           VARCHAR(17),
    tva_intracom    VARCHAR(20),
    type_client     VARCHAR(20)   NOT NULL DEFAULT 'PROFESSIONNEL'
                        CHECK (type_client IN ('PARTICULIER','PROFESSIONNEL','ASSOCIATION','ADMINISTRATION')),
    remise_pct      NUMERIC(5,2)  NOT NULL DEFAULT 0,
    plafond_credit  NUMERIC(14,4),
    solde_du        NUMERIC(14,4) NOT NULL DEFAULT 0,
    actif           BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE ven.commande_client (
    id                      UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    numero                  VARCHAR(30)  NOT NULL UNIQUE,
    client_id               UUID         NOT NULL REFERENCES ven.client(id),
    traite_par              UUID,  -- utilisateur_id
    date_commande           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    date_livraison_souhaitee DATE,
    date_livraison_reelle    DATE,
    statut                  VARCHAR(20)  NOT NULL DEFAULT 'NOUVEAU'
                                CHECK (statut IN ('NOUVEAU','EN_COURS','PREPARATION','EXPEDIE','LIVRE','ANNULE','RETOUR')),
    adresse_livraison       TEXT,
    notes                   TEXT,
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE ven.ligne_commande (
    id                  UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    commande_client_id  UUID          NOT NULL REFERENCES ven.commande_client(id) ON DELETE CASCADE,
    produit_id          UUID          NOT NULL REFERENCES ven.produit_snapshot(id),
    nom_produit         VARCHAR(255)  NOT NULL,  -- snapshot au moment de la commande
    quantite            NUMERIC(12,3) NOT NULL CHECK (quantite > 0),
    prix_unitaire_ht    NUMERIC(12,4) NOT NULL,
    taux_tva            NUMERIC(5,2)  NOT NULL,
    remise_pct          NUMERIC(5,2)  NOT NULL DEFAULT 0
);

CREATE TABLE ven.facture (
    id                  UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    numero              VARCHAR(30)   NOT NULL UNIQUE,
    commande_client_id  UUID          UNIQUE REFERENCES ven.commande_client(id),
    client_id           UUID          NOT NULL REFERENCES ven.client(id),
    date_emission       DATE          NOT NULL,
    date_echeance       DATE          NOT NULL,
    montant_ht          NUMERIC(14,4) NOT NULL DEFAULT 0,
    montant_tva         NUMERIC(14,4) NOT NULL DEFAULT 0,
    montant_ttc         NUMERIC(14,4) NOT NULL DEFAULT 0,
    statut              VARCHAR(20)   NOT NULL DEFAULT 'EMISE'
                            CHECK (statut IN ('BROUILLON','EMISE','PARTIELLEMENT_PAYEE','PAYEE','EN_RETARD','ANNULEE')),
    notes               TEXT,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE ven.paiement (
    id              UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    facture_id      UUID          NOT NULL REFERENCES ven.facture(id),
    date_paiement   DATE          NOT NULL,
    montant         NUMERIC(14,4) NOT NULL CHECK (montant > 0),
    mode_paiement   VARCHAR(20)   NOT NULL
                        CHECK (mode_paiement IN ('VIREMENT','PRELEVEMENT','CHEQUE','CARTE_BANCAIRE','ESPECES','LCR')),
    reference       VARCHAR(100),
    notes           TEXT,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE ven.avoir (
    id          UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    numero      VARCHAR(30)   NOT NULL UNIQUE,
    facture_id  UUID          NOT NULL REFERENCES ven.facture(id),
    client_id   UUID          NOT NULL REFERENCES ven.client(id),
    date_avoir  DATE          NOT NULL,
    montant_ht  NUMERIC(14,4) NOT NULL DEFAULT 0,
    montant_tva NUMERIC(14,4) NOT NULL DEFAULT 0,
    montant_ttc NUMERIC(14,4) NOT NULL DEFAULT 0,
    motif       TEXT          NOT NULL,
    statut      VARCHAR(15)   NOT NULL DEFAULT 'EMIS'
                    CHECK (statut IN ('EMIS','IMPUTE','REMBOURSE')),
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE ven.outbox_event (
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
INSERT INTO ven.produit_snapshot (id, reference, nom, unite, tva_id, taux_tva) VALUES
('a0000001-0001-0001-0001-000000000001','ORD-001','Laptop ProBook 15 Core i7',  'piece',1,20.00),
('a0000001-0001-0001-0001-000000000002','ORD-002','Laptop UltraSlim 14 Core i5','piece',1,20.00),
('a0000001-0001-0001-0001-000000000003','ORD-003','Station de travail Tower i9','piece',1,20.00),
('a0000001-0001-0001-0001-000000000004','ORD-004','Chromebook Etudiant 11.6',   'piece',1,20.00),
('a0000001-0001-0001-0001-000000000005','ORD-005','Laptop Gaming 17 RTX 4060',  'piece',1,20.00),
('a0000001-0001-0001-0001-000000000006','PER-001','Ecran 27 4K IPS',            'piece',1,20.00),
('a0000001-0001-0001-0001-000000000007','PER-002','Clavier mecanique',          'piece',1,20.00),
('a0000001-0001-0001-0001-000000000008','PER-003','Souris ergonomique',         'piece',1,20.00),
('a0000001-0001-0001-0001-000000000010','PER-005','Hub USB-C 12 en 1',          'piece',1,20.00),
('a0000001-0001-0001-0001-000000000011','PER-006','Docking station TB4',        'piece',1,20.00),
('a0000001-0001-0001-0001-000000000012','RES-001','Switch 24 ports PoE',        'piece',1,20.00),
('a0000001-0001-0001-0001-000000000016','STK-001','SSD NVMe 1To M.2',           'piece',1,20.00),
('a0000001-0001-0001-0001-000000000019','STK-004','NAS 4 baies',                'piece',1,20.00),
('a0000001-0001-0001-0001-000000000020','PAP-001','Ramette papier A4 80g',      'ramette',3,5.50),
('a0000001-0001-0001-0001-000000000027','CON-001','Toner noir HP',              'piece',1,20.00),
('a0000001-0001-0001-0001-000000000028','CON-002','Kit toner couleur HP',       'kit',  1,20.00),
('a0000001-0001-0001-0001-000000000029','MOB-001','Bureau droit 160x80',        'piece',1,20.00),
('a0000001-0001-0001-0001-000000000030','MOB-002','Table reunion 200x100',      'piece',1,20.00),
('a0000001-0001-0001-0001-000000000032','SIE-001','Chaise ergonomique',         'piece',1,20.00),
('a0000001-0001-0001-0001-000000000033','SIE-002','Chaise visiteur',            'piece',1,20.00),
('a0000001-0001-0001-0001-000000000034','RAN-001','Armoire rideau 100x198',     'piece',1,20.00),
('a0000001-0001-0001-0001-000000000035','RAN-002','Caisson mobile 3 tiroirs',   'piece',1,20.00),
('a0000001-0001-0001-0001-000000000036','HYG-001','Gel hydroalcoolique 5L',     'bidon',2,10.00),
('a0000001-0001-0001-0001-000000000037','HYG-002','Masques chirurgicaux bte50', 'boite',2,10.00);

INSERT INTO ven.client (id, nom, prenom, email, telephone, code_postal, ville, siret, type_client, remise_pct, plafond_credit) VALUES
('aa000001-0001-0001-0001-000000000001','Cabinet Audit Plus',   NULL,       'achats@auditplus.fr',        '01 40 00 11 22','75008','Paris',   '11122233300001','PROFESSIONNEL',  5.00,20000),
('aa000001-0001-0001-0001-000000000002','StartupHub SARL',      NULL,       'ops@startuphub.io',          '01 75 00 22 33','75011','Paris',   '22233344400001','PROFESSIONNEL',  3.00,15000),
('aa000001-0001-0001-0001-000000000003','College Saint-Exupery',NULL,       'direction@cse-edu.fr',       '03 80 00 33 44','21000','Dijon',   '33344455500001','ADMINISTRATION', 8.00,30000),
('aa000001-0001-0001-0001-000000000004','Marie Fontaine',       'Marie',    'marie.fontaine@gmail.com',   '06 12 34 56 78','44300','Nantes',  NULL,            'PARTICULIER',    0.00, 2000),
('aa000001-0001-0001-0001-000000000005','Agence Crea et Co',    NULL,       'contact@crea-co.fr',         '04 72 00 44 55','69001','Lyon',    '44455566600001','PROFESSIONNEL',  5.00,25000),
('aa000001-0001-0001-0001-000000000006','Pharmacie Centrale',   NULL,       'commandes@pharmcentrale.fr', '05 56 00 55 66','33700','Merignac','55566677700001','PROFESSIONNEL',  2.00,10000),
('aa000001-0001-0001-0001-000000000007','TechSolutions BTP',    NULL,       'appro@ts-btp.fr',            '01 64 00 77 88','77185','Lognes',  '77788899900001','PROFESSIONNEL', 10.00,50000),
('aa000001-0001-0001-0001-000000000008','Hotel Grand Palais',   NULL,       'achats@grandpalais-hotel.fr','04 93 00 88 99','06000','Nice',    '88899900011100','PROFESSIONNEL',  7.00,40000),
('aa000001-0001-0001-0001-000000000009','Ecole Nationale Admin',NULL,       'si@ena-admin.gouv.fr',       '01 43 00 99 00','75007','Paris',   '99900011100001','ADMINISTRATION', 5.00,100000),
('aa000001-0001-0001-0001-000000000010','Groupe Media Horizon', NULL,       'logistique@groupe-horizon.fr','01 58 00 01 12','75009','Paris',  '00011122200001','PROFESSIONNEL',  8.00,60000),
('aa000001-0001-0001-0001-000000000011','Association SportLife', NULL,      'admin@sportlife.asso.fr',    '02 40 00 66 77','44000','Nantes',  '66677788800001','ASSOCIATION',    5.00, 8000);

INSERT INTO ven.commande_client (id,numero,client_id,date_commande,date_livraison_souhaitee,date_livraison_reelle,statut,adresse_livraison) VALUES
('ac000001-0001-0001-0001-000000000001','CC-2024-0001','aa000001-0001-0001-0001-000000000001','2024-01-25','2024-02-01','2024-02-02','LIVRE',  '18 Rue des Financiers, 75008 Paris'),
('ac000001-0001-0001-0001-000000000002','CC-2024-0002','aa000001-0001-0001-0001-000000000002','2024-02-05','2024-02-12','2024-02-13','LIVRE',  '5 Passage de l Innovation, 75011 Paris'),
('ac000001-0001-0001-0001-000000000003','CC-2024-0003','aa000001-0001-0001-0001-000000000003','2024-02-10','2024-02-20','2024-02-19','LIVRE',  '12 Rue des Ecoles, 21000 Dijon'),
('ac000001-0001-0001-0001-000000000004','CC-2024-0004','aa000001-0001-0001-0001-000000000005','2024-02-14','2024-02-21','2024-02-22','LIVRE',  '88 Quai de la Creativite, 69001 Lyon'),
('ac000001-0001-0001-0001-000000000005','CC-2024-0005','aa000001-0001-0001-0001-000000000007','2024-03-01','2024-03-10','2024-03-09','LIVRE',  '100 Avenue de l Industrie, 77185 Lognes'),
('ac000001-0001-0001-0001-000000000006','CC-2024-0006','aa000001-0001-0001-0001-000000000008','2024-03-15','2024-03-25','2024-03-26','LIVRE',  '2 Promenade des Anglais, 06000 Nice'),
('ac000001-0001-0001-0001-000000000007','CC-2024-0007','aa000001-0001-0001-0001-000000000009','2024-03-20','2024-04-01','2024-03-31','LIVRE',  '13 Rue de l Universite, 75007 Paris'),
('ac000001-0001-0001-0001-000000000008','CC-2024-0008','aa000001-0001-0001-0001-000000000010','2024-04-08','2024-04-18','2024-04-18','LIVRE',  '42 Rue de la Presse, 75009 Paris'),
('ac000001-0001-0001-0001-000000000009','CC-2024-0009','aa000001-0001-0001-0001-000000000007','2024-05-02','2024-05-12', NULL,       'EXPEDIE','100 Avenue de l Industrie, 77185 Lognes'),
('ac000001-0001-0001-0001-000000000010','CC-2024-0010','aa000001-0001-0001-0001-000000000001','2024-05-10','2024-05-20', NULL,       'PREPARATION','18 Rue des Financiers, 75008 Paris');

INSERT INTO ven.ligne_commande (commande_client_id,produit_id,nom_produit,quantite,prix_unitaire_ht,taux_tva,remise_pct) VALUES
('ac000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000001','Laptop ProBook 15 Core i7',    3, 1099.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000006','Ecran 27 4K IPS',              3,  449.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000001','a0000001-0001-0001-0001-000000000007','Clavier mecanique',            3,   89.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000002','a0000001-0001-0001-0001-000000000002','Laptop UltraSlim 14 Core i5',  5,  799.00,20.00, 3.00),
('ac000001-0001-0001-0001-000000000002','a0000001-0001-0001-0001-000000000010','Hub USB-C 12 en 1',           10,   69.00,20.00, 3.00),
('ac000001-0001-0001-0001-000000000003','a0000001-0001-0001-0001-000000000020','Ramette papier A4 80g',       50,    5.90, 5.50, 8.00),
('ac000001-0001-0001-0001-000000000003','a0000001-0001-0001-0001-000000000027','Toner noir HP',               10,   44.90,20.00, 8.00),
('ac000001-0001-0001-0001-000000000004','a0000001-0001-0001-0001-000000000006','Ecran 27 4K IPS',              4,  449.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000004','a0000001-0001-0001-0001-000000000011','Docking station TB4',          2,  299.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000029','Bureau droit 160x80',          5,  399.00,20.00,10.00),
('ac000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000032','Chaise ergonomique',          10,  299.00,20.00,10.00),
('ac000001-0001-0001-0001-000000000005','a0000001-0001-0001-0001-000000000001','Laptop ProBook 15 Core i7',    5, 1099.00,20.00,10.00),
('ac000001-0001-0001-0001-000000000006','a0000001-0001-0001-0001-000000000033','Chaise visiteur',             20,   99.00,20.00, 7.00),
('ac000001-0001-0001-0001-000000000006','a0000001-0001-0001-0001-000000000030','Table reunion 200x100',        3,  599.00,20.00, 7.00),
('ac000001-0001-0001-0001-000000000007','a0000001-0001-0001-0001-000000000001','Laptop ProBook 15 Core i7',   10, 1099.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000007','a0000001-0001-0001-0001-000000000006','Ecran 27 4K IPS',             10,  449.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000007','a0000001-0001-0001-0001-000000000012','Switch 24 ports PoE',          2,  599.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000008','a0000001-0001-0001-0001-000000000005','Laptop Gaming 17 RTX 4060',    3, 1599.00,20.00, 8.00),
('ac000001-0001-0001-0001-000000000008','a0000001-0001-0001-0001-000000000006','Ecran 27 4K IPS',              6,  449.00,20.00, 8.00),
('ac000001-0001-0001-0001-000000000009','a0000001-0001-0001-0001-000000000002','Laptop UltraSlim 14 Core i5',  8,  799.00,20.00,10.00),
('ac000001-0001-0001-0001-000000000010','a0000001-0001-0001-0001-000000000001','Laptop ProBook 15 Core i7',    5, 1099.00,20.00, 5.00),
('ac000001-0001-0001-0001-000000000010','a0000001-0001-0001-0001-000000000011','Docking station TB4',          5,  299.00,20.00, 5.00);

INSERT INTO ven.facture (id,numero,commande_client_id,client_id,date_emission,date_echeance,montant_ht,montant_tva,montant_ttc,statut) VALUES
('fa000001-0001-0001-0001-000000000001','FA-2024-0001','ac000001-0001-0001-0001-000000000001','aa000001-0001-0001-0001-000000000001','2024-02-02','2024-03-04', 4816.50,  963.30,  5779.80,'PAYEE'),
('fa000001-0001-0001-0001-000000000002','FA-2024-0002','ac000001-0001-0001-0001-000000000002','aa000001-0001-0001-0001-000000000002','2024-02-13','2024-03-14', 4832.60,  966.52,  5799.12,'PAYEE'),
('fa000001-0001-0001-0001-000000000003','FA-2024-0003','ac000001-0001-0001-0001-000000000003','aa000001-0001-0001-0001-000000000003','2024-02-19','2024-03-21',  754.87,   77.26,   832.13,'PAYEE'),
('fa000001-0001-0001-0001-000000000004','FA-2024-0004','ac000001-0001-0001-0001-000000000004','aa000001-0001-0001-0001-000000000005','2024-02-22','2024-03-24', 2254.25,  450.85,  2705.10,'PAYEE'),
('fa000001-0001-0001-0001-000000000005','FA-2024-0005','ac000001-0001-0001-0001-000000000005','aa000001-0001-0001-0001-000000000007','2024-03-09','2024-04-08',12114.00, 2356.80, 14470.80,'PAYEE'),
('fa000001-0001-0001-0001-000000000006','FA-2024-0006','ac000001-0001-0001-0001-000000000006','aa000001-0001-0001-0001-000000000008','2024-03-26','2024-04-25', 4596.42,  882.51,  5478.93,'PAYEE'),
('fa000001-0001-0001-0001-000000000007','FA-2024-0007','ac000001-0001-0001-0001-000000000007','aa000001-0001-0001-0001-000000000009','2024-03-31','2024-04-30',18088.05, 3360.35, 21448.40,'PAYEE'),
('fa000001-0001-0001-0001-000000000008','FA-2024-0008','ac000001-0001-0001-0001-000000000008','aa000001-0001-0001-0001-000000000010','2024-04-18','2024-05-18', 8168.46, 1575.75,  9744.21,'PAYEE'),
('fa000001-0001-0001-0001-000000000009','FA-2024-0009','ac000001-0001-0001-0001-000000000009','aa000001-0001-0001-0001-000000000007','2024-05-09','2024-06-08', 7802.40, 1560.48,  9362.88,'EMISE'),
('fa000001-0001-0001-0001-000000000010','FA-2024-0010','ac000001-0001-0001-0001-000000000010','aa000001-0001-0001-0001-000000000001','2024-05-15','2024-06-14', 6917.50, 1383.50,  8301.00,'EMISE');

INSERT INTO ven.paiement (facture_id,date_paiement,montant,mode_paiement,reference) VALUES
('fa000001-0001-0001-0001-000000000001','2024-03-04',  5779.80,'VIREMENT',      'VIR-240304-0001'),
('fa000001-0001-0001-0001-000000000002','2024-03-10',  5799.12,'VIREMENT',      'VIR-240310-0001'),
('fa000001-0001-0001-0001-000000000003','2024-03-20',   832.13,'CHEQUE',         'CHQ-2024-00123'),
('fa000001-0001-0001-0001-000000000004','2024-03-24',  2705.10,'VIREMENT',      'VIR-240324-0001'),
('fa000001-0001-0001-0001-000000000005','2024-04-08', 14470.80,'VIREMENT',      'VIR-240408-0001'),
('fa000001-0001-0001-0001-000000000006','2024-04-20',  2000.00,'VIREMENT',      'VIR-240420-0001'),
('fa000001-0001-0001-0001-000000000006','2024-04-25',  3478.93,'VIREMENT',      'VIR-240425-0001'),
('fa000001-0001-0001-0001-000000000007','2024-04-30', 21448.40,'VIREMENT',      'VIR-240430-0001'),
('fa000001-0001-0001-0001-000000000008','2024-05-18',  9744.21,'VIREMENT',      'VIR-240518-0001');

INSERT INTO ven.avoir (facture_id,client_id,numero,date_avoir,montant_ht,montant_tva,montant_ttc,motif,statut) VALUES
('fa000001-0001-0001-0001-000000000002','aa000001-0001-0001-0001-000000000002','AV-2024-0001','2024-03-20',665.83,133.17, 799.00,'Retour laptop defectueux','REMBOURSE'),
('fa000001-0001-0001-0001-000000000005','aa000001-0001-0001-0001-000000000007','AV-2024-0002','2024-04-20',1090.00,218.00,1308.00,'Erreur tarif remise contractuelle','IMPUTE');

-- INDEX
CREATE INDEX idx_client_email     ON ven.client(email);
CREATE INDEX idx_client_actif     ON ven.client(actif);
CREATE INDEX idx_cc_client        ON ven.commande_client(client_id);
CREATE INDEX idx_cc_statut        ON ven.commande_client(statut);
CREATE INDEX idx_cc_date          ON ven.commande_client(date_commande DESC);
CREATE INDEX idx_facture_client   ON ven.facture(client_id);
CREATE INDEX idx_facture_statut   ON ven.facture(statut);
CREATE INDEX idx_facture_echeance ON ven.facture(date_echeance) WHERE statut NOT IN ('PAYEE','ANNULEE');
CREATE INDEX idx_outbox_ven       ON ven.outbox_event(published, created_at) WHERE NOT published;
