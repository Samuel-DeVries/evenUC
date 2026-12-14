DROP TABLE IF EXISTS inscription, evenement, categorie, utilisateur CASCADE;

CREATE TABLE utilisateur (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(80) NOT NULL,
    courriel VARCHAR(120) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(60) NOT NULL,
    role VARCHAR(15) NOT NULL,
    date_creation DATE NOT NULL DEFAULT CURRENT_DATE,
    CHECK (role IN ('ETUDIANT', 'ORGANISATEUR'))
);

CREATE TABLE categorie (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(30) UNIQUE NOT NULL
);

CREATE TABLE evenement (
    id SERIAL PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    description TEXT,
    lieu VARCHAR(100),
    date_debut TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_fin TIMESTAMP NOT NULL,
    capacite SMALLINT NOT NULL,
    statut VARCHAR(10) NOT NULL DEFAULT 'PUBLIE',
    organisateur_id INTEGER NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
    categorie_id INTEGER REFERENCES categorie(id),
    CHECK (date_fin > date_debut),
    CHECK (capacite > 0),
    CHECK (statut IN ('PUBLIE','ANNULE','TERMINE'))
);

CREATE TABLE inscription (
    id SERIAL PRIMARY KEY,
    etudiant_id INTEGER NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
    evenement_id INTEGER NOT NULL REFERENCES evenement(id) ON DELETE CASCADE,
    statut VARCHAR(15) NOT NULL DEFAULT 'EN_ATTENTE',
    date_demande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (statut IN ('EN_ATTENTE','CONFIRMEE','REFUSEE','ANNULEE','PRESENT','ABSENT')),
    UNIQUE (etudiant_id, evenement_id)
);