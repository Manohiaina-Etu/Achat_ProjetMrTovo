CREATE OR REPLACE VIEW v_factures AS
WITH lignes AS (
    SELECT facture_id,
           sum(quantite * prix_unitaire_ht)::NUMERIC(16,2) AS total_ht,
           sum(quantite * prix_unitaire_ht * taux_tva / 100)::NUMERIC(16,2) AS total_tva,
           sum(quantite * prix_unitaire_ht * (1 + taux_tva / 100))::NUMERIC(16,2) AS total_ttc
      FROM facture_lignes GROUP BY facture_id
), avoirs_valides AS (
    SELECT a.facture_id,
           sum(al.quantite * al.prix_unitaire_ht * (1 + al.taux_tva / 100))::NUMERIC(16,2) AS total_avoirs
      FROM avoirs a JOIN avoir_lignes al ON al.avoir_id = a.id
     WHERE a.statut = 'VALIDE'
     GROUP BY a.facture_id
), paiements_valides AS (
    SELECT facture_id, sum(montant_paye)::NUMERIC(16,2) AS total_paye
      FROM paiements WHERE statut = 'VALIDE' GROUP BY facture_id
)
SELECT f.id, f.code AS id_facture, bc.code AS bon_de_commande,
       fr.nom AS fournisseur, f.date_facture, f.date_creation,
       COALESCE(l.total_ht, 0)::NUMERIC(16,2) AS total_ht,
       COALESCE(l.total_tva, 0)::NUMERIC(16,2) AS total_tva,
       COALESCE(l.total_ttc, 0)::NUMERIC(16,2) AS montant_initial_ttc,
       COALESCE(av.total_avoirs, 0)::NUMERIC(16,2) AS total_avoirs,
       GREATEST(COALESCE(l.total_ttc, 0) - COALESCE(av.total_avoirs, 0), 0)::NUMERIC(16,2) AS montant_net_a_payer,
       COALESCE(p.total_paye, 0)::NUMERIC(16,2) AS total_paye,
       GREATEST(COALESCE(l.total_ttc, 0) - COALESCE(av.total_avoirs, 0) - COALESCE(p.total_paye, 0), 0)::NUMERIC(16,2) AS reste_a_payer,
       CASE
         WHEN COALESCE(p.total_paye, 0) > GREATEST(COALESCE(l.total_ttc, 0) - COALESCE(av.total_avoirs, 0), 0) THEN U&'Trop-pay\00E9'
         WHEN COALESCE(l.total_ttc, 0) > 0 AND COALESCE(p.total_paye, 0) >= GREATEST(COALESCE(l.total_ttc, 0) - COALESCE(av.total_avoirs, 0), 0) THEN U&'Pay\00E9e'
         WHEN COALESCE(p.total_paye, 0) > 0 THEN U&'Partiellement pay\00E9e'
         ELSE 'En attente'
       END AS statut_paiement,
       GREATEST(COALESCE(p.total_paye, 0) - GREATEST(COALESCE(l.total_ttc, 0) - COALESCE(av.total_avoirs, 0), 0), 0)::NUMERIC(16,2) AS montant_trop_paye
  FROM factures f
  JOIN bons_commande bc ON bc.id = f.bon_commande_id
  JOIN fournisseurs fr ON fr.id = f.fournisseur_id
  LEFT JOIN lignes l ON l.facture_id = f.id
  LEFT JOIN avoirs_valides av ON av.facture_id = f.id
  LEFT JOIN paiements_valides p ON p.facture_id = f.id;
