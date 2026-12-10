# Correspondance SQL

| Entité | Table achats | Clé primaire | Relations FK |
|---|---|---|---|
| Role | roles | id |  |
| Utilisateur | utilisateurs | id | role_id → roles; departement_id → departements |
| CategorieArticle | categories_articles | id |  |
| Article | articles | id | categorie_id → categories_articles |
| CentreDeCout | centres_de_cout | id | departement_id → departements |
| Magasin | magasins | id | departement_id → departements |
| Stock | stocks | magasin_id, article_id | magasin_id → magasins; article_id → articles |
| EtatAchat | etats_achat | id |  |
| StatutDemande | statuts_demande | id |  |
| ParametresAchats | parametres_achats | id |  |
| CircuitValidationMontant | circuits_validation_montant | id | role_id → roles |
| Fournisseur | fournisseurs | id |  |
| DemandeAchat | demandes_achat | id | demandeur_id → utilisateurs; departement_id → departements; centre_cout_id → centres_de_cout |
| DemandeAchatLigne | demandes_achat_lignes | id | demande_id → demandes_achat; article_id → articles; centre_cout_id → centres_de_cout |
| HistoriqueDemande | historique_demandes | id | demande_id → demandes_achat; etat_id → etats_achat; statut_id → statuts_demande; utilisateur_id → utilisateurs; role_id → roles |
| ValidationMontant | validations_montant | id | demande_id → demandes_achat; circuit_id → circuits_validation_montant; role_validateur_id → roles; statut_id → statuts_demande; valide_par_id → utilisateurs |
| AffectationCentreCout | affectations_centre_cout | id | demande_ligne_id → demandes_achat_lignes; centre_cout_id → centres_de_cout; affecte_par_id → utilisateurs |
| OffreFournisseur | offres_fournisseur | id | demande_id → demandes_achat; fournisseur_id → fournisseurs; cree_par_id → utilisateurs |
| OffreFournisseurLigne | offres_fournisseur_lignes | id | offre_id, demande_id → offres_fournisseur; demande_ligne_id, demande_id → demandes_achat_lignes |
| ChoixOffre | choix_offres | id | demande_id → demandes_achat; choisi_par_id → utilisateurs; centre_cout_id → centres_de_cout; offre_id, demande_id → offres_fournisseur |
| DecisionDirection | decisions_direction | id | choix_offre_id → choix_offres; decide_par_id → utilisateurs |
| BonCommande | bons_commande | id | demande_id → demandes_achat; fournisseur_id → fournisseurs; cree_par_id → utilisateurs; choix_offre_id, demande_id → choix_offres |
| BonCommandeLigne | bons_commande_lignes | id | bon_commande_id → bons_commande; demande_ligne_id → demandes_achat_lignes; offre_ligne_id → offres_fournisseur_lignes |
| BonLivraison | bons_livraison | id | bon_commande_id → bons_commande |
| BonLivraisonLigne | bons_livraison_lignes | id | bon_livraison_id → bons_livraison; bon_commande_ligne_id → bons_commande_lignes |
| BonReception | bons_reception | id | bon_commande_id → bons_commande; cree_par_id → utilisateurs |
| BonReceptionLigne | bons_reception_lignes | id | bon_reception_id → bons_reception; bon_commande_ligne_id → bons_commande_lignes |
| BonRetour | bons_retour | id | bon_reception_id → bons_reception; cree_par_id → utilisateurs |
| BonRetourLigne | bons_retour_lignes | id | bon_retour_id → bons_retour; bon_reception_ligne_id → bons_reception_lignes |
| Facture | factures | id | bon_commande_id → bons_commande; fournisseur_id → fournisseurs |
| FactureBonReception | facture_bons_reception | facture_id, bon_reception_id | facture_id → factures; bon_reception_id → bons_reception |
| FactureLigne | facture_lignes | id | facture_id → factures; bon_reception_ligne_id → bons_reception_lignes; article_id → articles |
| Avoir | avoirs | id | facture_id → factures; bon_reception_id → bons_reception; bon_retour_id → bons_retour; cree_par_id → utilisateurs |
| AvoirLigne | avoir_lignes | id | avoir_id → avoirs; facture_ligne_id → facture_lignes |
| Paiement | paiements | id | facture_id → factures; cree_par_id → utilisateurs |
| MouvementStock | mouvements_stock | id | magasin_id → magasins; article_id → articles; ligne_reception_id → bons_reception_lignes; ligne_retour_id → bons_retour_lignes; utilisateur_id → utilisateurs |
| Notification | notifications | id | destinataire_role_id → roles; destinataire_user_id → utilisateurs; demande_id → demandes_achat; bon_reception_id → bons_reception |
| Departement | departements | id |  |
