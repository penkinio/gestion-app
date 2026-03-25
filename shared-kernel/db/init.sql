-- ============================================================
--  SHARED KERNEL DATABASE — shared_kernel_db
--  Noyau partagé : Utilisateurs, TVA, rôles
--  Tous les autres services consomment via API REST ou events
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- ============================================================
--  SCHEMA
-- ============================================================
CREATE SCHEMA IF NOT EXISTS sk;

-- TVA (référentiel fiscal partagé)
CREATE TABLE sk.tva (
    id          SERIAL PRIMARY KEY,
    taux        NUMERIC(5,2)  NOT NULL CHECK (taux >= 0),
    nom         VARCHAR(50)   NOT NULL,
    description TEXT,
    actif       BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Utilisateurs (identité et rôles)
CREATE TABLE sk.utilisateur (
    id                  UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    nom                 VARCHAR(100) NOT NULL,
    prenom              VARCHAR(100) NOT NULL,
    email               VARCHAR(255) NOT NULL UNIQUE,
    role                VARCHAR(50)  NOT NULL DEFAULT 'VENDEUR'
                            CHECK (role IN ('ADMIN','GESTIONNAIRE_STOCK','COMMERCIAL','COMPTABLE','VENDEUR')),
    mot_de_passe_hash   VARCHAR(255) NOT NULL,
    actif               BOOLEAN      NOT NULL DEFAULT TRUE,
    derniere_connexion  TIMESTAMPTZ,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Sessions (JWT refresh tokens)
CREATE TABLE sk.session (
    id              UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    utilisateur_id  UUID        NOT NULL REFERENCES sk.utilisateur(id) ON DELETE CASCADE,
    refresh_token   VARCHAR(512) NOT NULL UNIQUE,
    ip_address      INET,
    user_agent      TEXT,
    expires_at      TIMESTAMPTZ NOT NULL,
    revoked         BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Audit log
CREATE TABLE sk.audit_log (
    id              BIGSERIAL   PRIMARY KEY,
    utilisateur_id  UUID        REFERENCES sk.utilisateur(id),
    action          VARCHAR(100) NOT NULL,
    entite          VARCHAR(100),
    entite_id       VARCHAR(100),
    detail          JSONB,
    ip_address      INET,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Outbox events (pattern Transactional Outbox)
CREATE TABLE sk.outbox_event (
    id              UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    aggregate_type  VARCHAR(100) NOT NULL,
    aggregate_id    VARCHAR(100) NOT NULL,
    event_type      VARCHAR(200) NOT NULL,
    payload         JSONB        NOT NULL,
    published       BOOLEAN      NOT NULL DEFAULT FALSE,
    published_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ============================================================
--  DONNÉES INITIALES
-- ============================================================
INSERT INTO sk.tva (taux, nom, description) VALUES
(20.00, 'TVA_20', 'Taux normal — biens et services courants'),
(10.00, 'TVA_10', 'Taux intermédiaire — restauration, rénovation'),
(5.50,  'TVA_5_5','Taux réduit — produits alimentaires de base'),
(2.10,  'TVA_2_1','Taux super-réduit — médicaments remboursables'),
(0.00,  'EXONERE','Exonéré — export, intracommunautaire');

INSERT INTO sk.utilisateur (id, nom, prenom, email, role, mot_de_passe_hash) VALUES
('a1b2c3d4-0001-0001-0001-000000000001','Dupont',  'Alice',    'alice@gestion.local',    'ADMIN',              '$2b$12$hash_alice'),
('a1b2c3d4-0002-0002-0002-000000000002','Martin',  'Baptiste', 'baptiste@gestion.local', 'GESTIONNAIRE_STOCK', '$2b$12$hash_baptiste'),
('a1b2c3d4-0003-0003-0003-000000000003','Leroy',   'Camille',  'camille@gestion.local',  'COMMERCIAL',         '$2b$12$hash_camille'),
('a1b2c3d4-0004-0004-0004-000000000004','Bernard', 'David',    'david@gestion.local',    'COMPTABLE',          '$2b$12$hash_david'),
('a1b2c3d4-0005-0005-0005-000000000005','Moreau',  'Elodie',   'elodie@gestion.local',   'VENDEUR',            '$2b$12$hash_elodie'),
('a1b2c3d4-0006-0006-0006-000000000006','Simon',   'Francois', 'francois@gestion.local', 'VENDEUR',            '$2b$12$hash_francois'),
('a1b2c3d4-0007-0007-0007-000000000007','Laurent', 'Gaelle',   'gaelle@gestion.local',   'GESTIONNAIRE_STOCK', '$2b$12$hash_gaelle');

-- ============================================================
--  INDEX
-- ============================================================
CREATE INDEX idx_utilisateur_email  ON sk.utilisateur(email);
CREATE INDEX idx_utilisateur_role   ON sk.utilisateur(role);
CREATE INDEX idx_session_token      ON sk.session(refresh_token);
CREATE INDEX idx_session_user       ON sk.session(utilisateur_id);
CREATE INDEX idx_outbox_published   ON sk.outbox_event(published, created_at) WHERE NOT published;
CREATE INDEX idx_audit_utilisateur  ON sk.audit_log(utilisateur_id, created_at DESC);
