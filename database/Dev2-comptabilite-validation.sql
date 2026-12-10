-- Migration additive pour les validations Finance des avoirs et paiements.
-- À exécuter une seule fois dans la base existante avant de démarrer la nouvelle version.
BEGIN;
SET search_path TO achats, public;

-- Toutes les nouvelles validations de montant sont affectées à Finance.
UPDATE circuits_validation_montant c SET actif = FALSE
  FROM roles r
 WHERE r.id = c.role_id AND (r.code = 'COMPTABLE' OR (r.code = 'FINANCE' AND c.montant_min <> 0));
INSERT INTO circuits_validation_montant (role_id, montant_min, montant_max, actif)
SELECT r.id, 0, NULL, TRUE FROM roles r WHERE r.code = 'FINANCE'
ON CONFLICT (role_id, montant_min) DO UPDATE SET montant_max = NULL, actif = TRUE;

ALTER TABLE avoirs ADD COLUMN IF NOT EXISTS valide_par_id BIGINT REFERENCES utilisateurs(id);
ALTER TABLE avoirs ADD COLUMN IF NOT EXISTS date_decision TIMESTAMPTZ;
ALTER TABLE avoirs ADD COLUMN IF NOT EXISTS commentaire_validation TEXT NOT NULL DEFAULT '';
ALTER TABLE avoirs DROP CONSTRAINT IF EXISTS avoirs_statut_check;
ALTER TABLE avoirs ADD CONSTRAINT avoirs_statut_check CHECK (statut IN ('EN_ATTENTE', 'VALIDE', 'REFUSE', 'ANNULE'));

ALTER TABLE paiements ADD COLUMN IF NOT EXISTS valide_par_id BIGINT REFERENCES utilisateurs(id);
ALTER TABLE paiements ADD COLUMN IF NOT EXISTS date_decision TIMESTAMPTZ;
ALTER TABLE paiements ADD COLUMN IF NOT EXISTS commentaire_validation TEXT NOT NULL DEFAULT '';
ALTER TABLE paiements DROP CONSTRAINT IF EXISTS paiements_statut_check;
ALTER TABLE paiements ADD CONSTRAINT paiements_statut_check CHECK (statut IN ('VALIDE', 'EN_ATTENTE', 'REFUSE', 'ANNULE'));

COMMIT;
