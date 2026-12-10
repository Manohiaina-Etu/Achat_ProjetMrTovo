# Workflow Finance et Comptabilité

Ce document décrit le circuit métier prévu par `achats_database.sql` et les points d’entrée backend ajoutés au prototype.

## 1. Rôle Finance

1. Le demandeur crée une demande d’achat et la transmet au circuit de validation.
2. Le montant estimé détermine le validateur selon `circuits_validation_montant` : le jeu de données SQL affecte les montants inférieurs à 1 000 000 Ar au Comptable et les montants à partir de 1 000 000 Ar à Finance.
3. Finance consulte le détail de la demande, vérifie les montants estimés et les centres de coût, puis enregistre une décision dans `validations_montant` et l’événement associé dans `historique_demandes`.
4. Après la validation du montant et le choix d’une offre, Finance compare les offres (`v_offres_fournisseur_totaux`) et enregistre le choix dans `choix_offres`.
5. La Direction prend la décision finale sur l’offre. En cas d’acceptation, le Service Achat peut créer le bon de commande.

## 2. Rôle Comptable

1. **Facture** : à partir d’un bon de commande et des bons de réception, saisir la facture et ses lignes. Seules les quantités acceptées à la réception peuvent être facturées. Les totaux HT, TVA et TTC sont calculés à partir des lignes.
2. **Avoir** : rattacher l’avoir à la facture, et si disponible au bon de réception/retour. Les quantités créditées ne doivent pas dépasser les quantités facturées restantes. Un avoir validé réduit la dette nette ; il n’est pas un paiement.
3. **Paiement** : saisir un paiement total ou partiel en espèces, par virement ou par chèque. Le montant ne peut dépasser le reste à payer disponible. Le paiement est créé en `EN_ATTENTE` pour validation et prise en compte financière.
4. Le suivi de facture distingue montant initial, avoirs validés, net à payer, paiements validés et reste à payer.

## 3. Écrans du prototype

Les écrans Finance et Comptable sont intégrés comme vues Thymeleaf dans `src/main/resources/templates/finance/` et `.../comptable/`. Ils sont servis par Spring Boot et chargent les données du schéma.

## 4. Backend livré dans ce lot

Les entités JPA `Facture`, `Avoir` et `Paiement`, leurs repositories et le contrôleur/service de comptabilité ciblent le schéma PostgreSQL `achats`.

| Méthode | Route | Fonction |
|---|---|---|
| GET | `/api/comptabilite/factures` | Liste issue de `achats.v_factures` |
| GET | `/api/comptabilite/factures/{id}` | Détail et soldes calculés |
| GET | `/api/comptabilite/avoirs` | Liste issue de `achats.v_avoirs` |
| GET | `/api/comptabilite/paiements` | Liste détaillée issue de `achats.v_paiements_details` |
| POST | `/api/comptabilite/paiements` | Création d’un paiement en attente |

Pages intégrées : `/finance/validation-demandes`, `/finance/demandes/{code}`, `/finance/validation-offres`, `/comptable/validation-demandes`, `/comptable/demandes/{code}`, `/comptable/validation-offres`, `/comptable/factures`, `/comptable/factures/nouvelle`, `/comptable/factures/{id}`, `/comptable/avoirs/nouveau`, `/comptable/paiements`, `/comptable/paiements/nouveau` et `/comptable/paiements/{id}`.

Exemple de création (JSON) :

```json
{
  "factureId": 1,
  "datePaiement": "2026-12-10",
  "modePaiement": "VIREMENT_BANCAIRE",
  "referenceTransaction": "VIR-2026-001",
  "montantPaye": 100000,
  "justificatif": "Virement bancaire",
  "commentaire": "Acompte fournisseur",
  "utilisateurId": 4
}
```

La création refuse les références invalides, les dates futures, les modes non reconnus et les montants supérieurs au solde non engagé. Le schéma SQL conserve également ses propres contraintes et triggers.

## 5. Configuration et prochaine étape d’intégration

1. Créer la base PostgreSQL puis exécuter `achats_database.sql` (il crée le schéma `achats`, les vues, règles et données d’exemple).
2. Configurer `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` dans `.env` selon `.env.example`, puis démarrer Spring Boot.
3. Les comptes de démonstration du script SQL n’ont pas de mot de passe. Les routes Finance/Comptable sont accessibles dans ce prototype ; ajouter une authentification et des autorisations par rôle avant un déploiement.
4. Le justificatif de paiement est enregistré comme texte de référence ; le transfert de fichiers n’est pas implémenté.

Le script SQL signale lui-même que ses comptes de démonstration n’ont pas de mot de passe : ne pas exposer ces routes comme un système authentifié en production.
