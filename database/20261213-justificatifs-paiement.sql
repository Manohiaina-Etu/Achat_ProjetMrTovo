CREATE TABLE IF NOT EXISTS achats.justificatifs_paiement (
    paiement_id BIGINT PRIMARY KEY REFERENCES achats.paiements(id) ON DELETE CASCADE,
    nom VARCHAR(180) NOT NULL,
    contenu BYTEA NOT NULL CHECK (octet_length(contenu) BETWEEN 1 AND 1048576)
);
