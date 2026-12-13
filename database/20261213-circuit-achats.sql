BEGIN;
SET LOCAL search_path TO achats, public;

UPDATE circuits_validation_montant c SET actif = FALSE
  FROM roles r
 WHERE r.id = c.role_id AND (r.code = 'COMPTABLE' OR r.code = 'FINANCE');

INSERT INTO circuits_validation_montant (role_id, montant_min, montant_max, actif)
SELECT r.id, v.minimum, v.maximum, TRUE
FROM (VALUES ('COMPTABLE', 0::numeric, 999999.99::numeric),
             ('FINANCE', 1000000::numeric, NULL::numeric)) v(code, minimum, maximum)
JOIN roles r ON r.code=v.code
ON CONFLICT (role_id, montant_min) DO UPDATE SET montant_max = EXCLUDED.montant_max, actif = TRUE;

CREATE OR REPLACE FUNCTION verifier_quantite_avoir()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    facturee NUMERIC(14,3);
    deja_creditee NUMERIC(14,3);
BEGIN
    PERFORM 1 FROM facture_lignes WHERE id = NEW.facture_ligne_id FOR UPDATE;
    SELECT quantite INTO facturee FROM facture_lignes WHERE id = NEW.facture_ligne_id;
    IF facturee IS NULL THEN
        RAISE EXCEPTION 'Ligne de facture % introuvable', NEW.facture_ligne_id;
    END IF;
    SELECT COALESCE(sum(al.quantite), 0) INTO deja_creditee
      FROM avoir_lignes al JOIN avoirs a ON a.id = al.avoir_id
     WHERE al.facture_ligne_id = NEW.facture_ligne_id
       AND al.id IS DISTINCT FROM NEW.id
       AND a.statut IN ('EN_ATTENTE','VALIDE');
    IF NEW.quantite > facturee - deja_creditee THEN
        RAISE EXCEPTION 'La quantité créditée dépasse la quantité facturée restant à créditer';
    END IF;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION verifier_montant_paiement()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    total_facture NUMERIC(16,2);
    total_avoirs NUMERIC(16,2);
    deja_paye NUMERIC(16,2);
BEGIN
    PERFORM 1 FROM factures WHERE id = NEW.facture_id FOR UPDATE;
    SELECT COALESCE(sum(fl.quantite * fl.prix_unitaire_ht * (1 + fl.taux_tva / 100)), 0)
      INTO total_facture FROM facture_lignes fl WHERE fl.facture_id = NEW.facture_id;
    SELECT COALESCE(sum(al.quantite * al.prix_unitaire_ht * (1 + al.taux_tva / 100)), 0)
      INTO total_avoirs
      FROM avoirs a JOIN avoir_lignes al ON al.avoir_id = a.id
     WHERE a.facture_id = NEW.facture_id AND a.statut = 'VALIDE';
    SELECT COALESCE(sum(p.montant_paye), 0) INTO deja_paye
      FROM paiements p
     WHERE p.facture_id = NEW.facture_id
       AND p.id IS DISTINCT FROM NEW.id
       AND p.statut IN ('EN_ATTENTE','VALIDE');
    IF NEW.statut IN ('EN_ATTENTE','VALIDE')
       AND NEW.montant_paye > GREATEST(total_facture - total_avoirs - deja_paye, 0) THEN
        RAISE EXCEPTION 'Le paiement dépasse le reste à payer de la facture';
    END IF;
    RETURN NEW;
END;
$$;

COMMIT;
