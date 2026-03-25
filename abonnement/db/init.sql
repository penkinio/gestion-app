-- ============================================================
--  ABONNEMENT DATABASE — abonnement_db
--  Plans, souscriptions, paiements récurrents, MRR
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE SCHEMA IF NOT EXISTS abn;

-- Copie locale minimale des clients (ACL Ventes — Partnership)
CREATE TABLE abn.client_ref (
    id          UUID         PRIMARY KEY,
    nom         VARCHAR(200) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    type_client VARCHAR(20)  NOT NULL DEFAULT 'PROFESSIONNEL',
    synced_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE abn.plan_abonnement (
    id                  UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    code                VARCHAR(30)   NOT NULL UNIQUE,
    nom                 VARCHAR(100)  NOT NULL,
    description         TEXT,
    prix_mensuel        NUMERIC(10,4) NOT NULL,
    prix_annuel         NUMERIC(10,4),
    duree_jours         INT           NOT NULL DEFAULT 30,
    nb_utilisateurs_max INT,
    espace_stockage_go  INT,
    niveau_support      VARCHAR(30)   NOT NULL DEFAULT 'EMAIL'
                            CHECK (niveau_support IN ('EMAIL','EMAIL_CHAT','PRIORITAIRE_24_7')),
    fonctionnalites     JSONB,
    actif               BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE abn.abonnement (
    id                      UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    numero                  VARCHAR(30)   NOT NULL UNIQUE,
    client_id               UUID          NOT NULL REFERENCES abn.client_ref(id),
    plan_id                 UUID          NOT NULL REFERENCES abn.plan_abonnement(id),
    statut                  VARCHAR(15)   NOT NULL DEFAULT 'TRIAL'
                                CHECK (statut IN ('TRIAL','ACTIF','SUSPENDU','RESILIE','EXPIRE')),
    frequence               VARCHAR(10)   NOT NULL DEFAULT 'MENSUEL'
                                CHECK (frequence IN ('MENSUEL','ANNUEL','BIENNAL')),
    date_debut              DATE          NOT NULL,
    date_fin                DATE,
    prochaine_facturation   DATE,
    montant_periodicite     NUMERIC(10,4) NOT NULL,
    promo_pct               NUMERIC(5,2)  NOT NULL DEFAULT 0,
    renouvellement_auto     BOOLEAN       NOT NULL DEFAULT TRUE,
    nb_echecs_paiement      INT           NOT NULL DEFAULT 0,
    notes                   TEXT,
    created_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE abn.paiement_abonnement (
    id                  UUID          PRIMARY KEY DEFAULT uuid_generate_v4(),
    abonnement_id       UUID          NOT NULL REFERENCES abn.abonnement(id),
    date_paiement       DATE          NOT NULL,
    date_periode_debut  DATE          NOT NULL,
    date_periode_fin    DATE          NOT NULL,
    montant             NUMERIC(10,4) NOT NULL,
    statut              VARCHAR(15)   NOT NULL DEFAULT 'EN_ATTENTE'
                            CHECK (statut IN ('EN_ATTENTE','REUSSI','ECHOUE','REMBOURSE')),
    mode_paiement       VARCHAR(20)   NOT NULL DEFAULT 'PRELEVEMENT'
                            CHECK (mode_paiement IN ('CARTE_BANCAIRE','PRELEVEMENT','VIREMENT')),
    reference           VARCHAR(100),
    tentative_num       INT           NOT NULL DEFAULT 1,
    notes               TEXT,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Historique des changements de plan (upgrade/downgrade)
CREATE TABLE abn.historique_plan (
    id              UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    abonnement_id   UUID         NOT NULL REFERENCES abn.abonnement(id),
    ancien_plan_id  UUID         NOT NULL REFERENCES abn.plan_abonnement(id),
    nouveau_plan_id UUID         NOT NULL REFERENCES abn.plan_abonnement(id),
    motif           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE abn.outbox_event (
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
INSERT INTO abn.plan_abonnement (id, code, nom, description, prix_mensuel, prix_annuel, duree_jours, nb_utilisateurs_max, espace_stockage_go, niveau_support, fonctionnalites) VALUES
('ba000001-0001-0001-0001-000000000001','FREE_TRIAL','Free Trial',    'Essai gratuit 14 jours',  0.00,  NULL, 14,  3,   1,'EMAIL',       '{"stock":true,"entrepots":1,"produits":100,"facturation":false}'),
('ba000001-0001-0001-0001-000000000002','STARTER',   'Starter',       'Pour TPE et independants',29.00, 290.00,30, 2,   5,'EMAIL',       '{"stock":true,"entrepots":1,"produits":100,"facturation":true,"rapports":"mensuels"}'),
('ba000001-0001-0001-0001-000000000003','BUSINESS',  'Business',      'Pour PME en croissance',  79.00, 790.00,30, 10,  25,'EMAIL_CHAT', '{"stock":true,"entrepots":5,"produits":"illimites","facturation":true,"abonnements":true,"api":true}'),
('ba000001-0001-0001-0001-000000000004','ENTERPRISE','Enterprise',    'Grandes organisations',   199.00,1990.00,30,NULL,250,'PRIORITAIRE_24_7','{"stock":true,"entrepots":"illimites","multi_societes":true,"sla":"99.9%","erp":true,"rapports":"custom"}'),
('ba000001-0001-0001-0001-000000000005','ONG',       'ONG / Assos',   'Tarif solidaire',         19.00, 190.00,30,  5,  10,'EMAIL',       '{"stock":true,"entrepots":5,"produits":"illimites","facturation":true}');

INSERT INTO abn.client_ref (id, nom, email, type_client) VALUES
('ca000001-0001-0001-0001-000000000001','Cabinet Audit Plus',   'achats@auditplus.fr',        'PROFESSIONNEL'),
('ca000001-0001-0001-0001-000000000002','StartupHub SARL',      'ops@startuphub.io',          'PROFESSIONNEL'),
('ca000001-0001-0001-0001-000000000003','College Saint-Exupery','direction@cse-edu.fr',       'ADMINISTRATION'),
('ca000001-0001-0001-0001-000000000004','Marie Fontaine',       'marie.fontaine@gmail.com',   'PARTICULIER'),
('ca000001-0001-0001-0001-000000000005','Agence Crea et Co',    'contact@crea-co.fr',         'PROFESSIONNEL'),
('ca000001-0001-0001-0001-000000000006','Pharmacie Centrale',   'commandes@pharmcentrale.fr', 'PROFESSIONNEL'),
('ca000001-0001-0001-0001-000000000007','TechSolutions BTP',    'appro@ts-btp.fr',            'PROFESSIONNEL'),
('ca000001-0001-0001-0001-000000000008','Hotel Grand Palais',   'achats@grandpalais-hotel.fr','PROFESSIONNEL'),
('ca000001-0001-0001-0001-000000000009','Ecole Nationale Admin','si@ena-admin.gouv.fr',       'ADMINISTRATION'),
('ca000001-0001-0001-0001-000000000010','Groupe Media Horizon', 'logistique@groupe-horizon.fr','PROFESSIONNEL'),
('ca000001-0001-0001-0001-000000000011','Association SportLife','admin@sportlife.asso.fr',    'ASSOCIATION');

INSERT INTO abn.abonnement (id,numero,client_id,plan_id,statut,frequence,date_debut,prochaine_facturation,montant_periodicite,promo_pct,renouvellement_auto) VALUES
('ab000001-0001-0001-0001-000000000001','ABN-2024-0001','ca000001-0001-0001-0001-000000000001','ba000001-0001-0001-0001-000000000004','ACTIF','ANNUEL', '2024-01-01','2025-01-01',1990.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000002','ABN-2024-0002','ca000001-0001-0001-0001-000000000002','ba000001-0001-0001-0001-000000000003','ACTIF','MENSUEL','2024-01-15','2024-06-15',  79.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000003','ABN-2024-0003','ca000001-0001-0001-0001-000000000003','ba000001-0001-0001-0001-000000000003','ACTIF','ANNUEL', '2024-02-01','2025-02-01', 790.00,10.00,TRUE),
('ab000001-0001-0001-0001-000000000004','ABN-2024-0004','ca000001-0001-0001-0001-000000000005','ba000001-0001-0001-0001-000000000004','ACTIF','MENSUEL','2024-02-15','2024-06-15', 199.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000005','ABN-2024-0005','ca000001-0001-0001-0001-000000000006','ba000001-0001-0001-0001-000000000002','ACTIF','MENSUEL','2024-03-01','2024-06-01',  29.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000006','ABN-2024-0006','ca000001-0001-0001-0001-000000000004','ba000001-0001-0001-0001-000000000001','EXPIRE','MENSUEL','2024-03-10','2024-03-24',  0.00, 0.00,FALSE),
('ab000001-0001-0001-0001-000000000007','ABN-2024-0007','ca000001-0001-0001-0001-000000000011','ba000001-0001-0001-0001-000000000005','ACTIF','ANNUEL', '2024-01-10','2025-01-10', 190.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000008','ABN-2024-0008','ca000001-0001-0001-0001-000000000007','ba000001-0001-0001-0001-000000000004','ACTIF','ANNUEL', '2024-01-01','2025-01-01',1990.00, 5.00,TRUE),
('ab000001-0001-0001-0001-000000000009','ABN-2024-0009','ca000001-0001-0001-0001-000000000008','ba000001-0001-0001-0001-000000000003','ACTIF','MENSUEL','2024-03-01','2024-06-01',  79.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000010','ABN-2024-0010','ca000001-0001-0001-0001-000000000009','ba000001-0001-0001-0001-000000000004','ACTIF','ANNUEL', '2024-01-01','2025-01-01',1990.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000011','ABN-2024-0011','ca000001-0001-0001-0001-000000000010','ba000001-0001-0001-0001-000000000004','ACTIF','MENSUEL','2024-02-01','2024-06-01', 199.00, 0.00,TRUE),
('ab000001-0001-0001-0001-000000000012','ABN-2024-0012','ca000001-0001-0001-0001-000000000004','ba000001-0001-0001-0001-000000000002','RESILIE','MENSUEL','2024-04-01','2024-04-30', 29.00, 0.00,FALSE);

INSERT INTO abn.paiement_abonnement (abonnement_id,date_paiement,date_periode_debut,date_periode_fin,montant,statut,mode_paiement,reference) VALUES
('ab000001-0001-0001-0001-000000000001','2024-01-01','2024-01-01','2024-12-31',1990.00,'REUSSI',   'VIREMENT',       'VIR-ABN-240101-001'),
('ab000001-0001-0001-0001-000000000002','2024-01-15','2024-01-15','2024-02-14',  79.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240115-002'),
('ab000001-0001-0001-0001-000000000002','2024-02-15','2024-02-15','2024-03-14',  79.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240215-002'),
('ab000001-0001-0001-0001-000000000002','2024-03-15','2024-03-15','2024-04-14',  79.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240315-002'),
('ab000001-0001-0001-0001-000000000002','2024-04-15','2024-04-15','2024-05-14',  79.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240415-002'),
('ab000001-0001-0001-0001-000000000002','2024-05-15','2024-05-15','2024-06-14',  79.00,'EN_ATTENTE','CARTE_BANCAIRE', 'CB-ABN-240515-002'),
('ab000001-0001-0001-0001-000000000003','2024-02-01','2024-02-01','2025-01-31', 711.00,'REUSSI',   'VIREMENT',       'VIR-ABN-240201-003'),
('ab000001-0001-0001-0001-000000000004','2024-02-15','2024-02-15','2024-03-14', 199.00,'REUSSI',   'PRELEVEMENT',    'PREL-ABN-240215-004'),
('ab000001-0001-0001-0001-000000000004','2024-03-15','2024-03-15','2024-04-14', 199.00,'REUSSI',   'PRELEVEMENT',    'PREL-ABN-240315-004'),
('ab000001-0001-0001-0001-000000000004','2024-04-15','2024-04-15','2024-05-14', 199.00,'REUSSI',   'PRELEVEMENT',    'PREL-ABN-240415-004'),
('ab000001-0001-0001-0001-000000000004','2024-05-15','2024-05-15','2024-06-14', 199.00,'EN_ATTENTE','PRELEVEMENT',    'PREL-ABN-240515-004'),
('ab000001-0001-0001-0001-000000000005','2024-03-01','2024-03-01','2024-03-31',  29.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240301-005'),
('ab000001-0001-0001-0001-000000000005','2024-04-01','2024-04-01','2024-04-30',  29.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240401-005'),
('ab000001-0001-0001-0001-000000000005','2024-05-01','2024-05-01','2024-05-31',  29.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240501-005'),
('ab000001-0001-0001-0001-000000000007','2024-01-10','2024-01-10','2025-01-09', 190.00,'REUSSI',   'VIREMENT',       'VIR-ABN-240110-007'),
('ab000001-0001-0001-0001-000000000008','2024-01-01','2024-01-01','2024-12-31',1890.50,'REUSSI',   'VIREMENT',       'VIR-ABN-240101-008'),
('ab000001-0001-0001-0001-000000000009','2024-03-01','2024-03-01','2024-03-31',  79.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240301-009'),
('ab000001-0001-0001-0001-000000000009','2024-04-01','2024-04-01','2024-04-30',  79.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240401-009'),
('ab000001-0001-0001-0001-000000000009','2024-05-01','2024-05-01','2024-05-31',  79.00,'REUSSI',   'CARTE_BANCAIRE', 'CB-ABN-240501-009'),
('ab000001-0001-0001-0001-000000000010','2024-01-01','2024-01-01','2024-12-31',1990.00,'REUSSI',   'VIREMENT',       'VIR-ABN-240101-010'),
('ab000001-0001-0001-0001-000000000011','2024-02-01','2024-02-01','2024-02-29', 199.00,'REUSSI',   'PRELEVEMENT',    'PREL-ABN-240201-011'),
('ab000001-0001-0001-0001-000000000011','2024-03-01','2024-03-01','2024-03-31', 199.00,'REUSSI',   'PRELEVEMENT',    'PREL-ABN-240301-011'),
('ab000001-0001-0001-0001-000000000011','2024-04-01','2024-04-01','2024-04-30', 199.00,'REUSSI',   'PRELEVEMENT',    'PREL-ABN-240401-011'),
('ab000001-0001-0001-0001-000000000011','2024-04-15','2024-04-15','2024-04-15', 199.00,'ECHOUE',   'PRELEVEMENT',    'PREL-ABN-240415-011'),
('ab000001-0001-0001-0001-000000000011','2024-05-01','2024-05-01','2024-05-31', 199.00,'REUSSI',   'PRELEVEMENT',    'PREL-ABN-240501-011'),
('ab000001-0001-0001-0001-000000000012','2024-04-01','2024-04-01','2024-04-30',  29.00,'REMBOURSE','CARTE_BANCAIRE', 'CB-ABN-240401-012');

-- VUE MRR
CREATE OR REPLACE VIEW abn.v_mrr AS
SELECT
    a.id,
    a.numero,
    c.nom     AS client_nom,
    pl.nom    AS plan_nom,
    a.statut,
    a.frequence,
    a.montant_periodicite,
    a.promo_pct,
    ROUND(a.montant_periodicite * (1 - a.promo_pct/100), 4) AS montant_net,
    CASE a.frequence
        WHEN 'MENSUEL'  THEN ROUND(a.montant_periodicite * (1 - a.promo_pct/100), 4)
        WHEN 'ANNUEL'   THEN ROUND(a.montant_periodicite * (1 - a.promo_pct/100) / 12, 4)
        WHEN 'BIENNAL'  THEN ROUND(a.montant_periodicite * (1 - a.promo_pct/100) / 24, 4)
    END AS mrr
FROM abn.abonnement a
JOIN abn.client_ref       c  ON c.id  = a.client_id
JOIN abn.plan_abonnement  pl ON pl.id = a.plan_id
WHERE a.statut IN ('ACTIF','TRIAL');

-- INDEX
CREATE INDEX idx_abonnement_client    ON abn.abonnement(client_id);
CREATE INDEX idx_abonnement_plan      ON abn.abonnement(plan_id);
CREATE INDEX idx_abonnement_statut    ON abn.abonnement(statut);
CREATE INDEX idx_abonnement_prochaine ON abn.abonnement(prochaine_facturation) WHERE statut = 'ACTIF';
CREATE INDEX idx_pabt_abonnement      ON abn.paiement_abonnement(abonnement_id);
CREATE INDEX idx_pabt_statut          ON abn.paiement_abonnement(statut);
CREATE INDEX idx_outbox_abn           ON abn.outbox_event(published, created_at) WHERE NOT published;
