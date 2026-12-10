# Workflow Finance et Comptabilité

## Parcours général

Demande d’achat → validation du montant par Finance → comparaison des offres et choix par Finance ou Comptable → décision finale de la Direction → bon de commande → réception → facture → avoir éventuel → paiement.

Les nouvelles validations de montant sont affectées à Finance. Le Comptable ne valide plus cette étape ; il intervient ensuite sur les factures, avoirs et paiements.

Finance et Comptable peuvent proposer une offre. La proposition la plus récente devient la proposition active présentée à la Direction ; les propositions précédentes restent enregistrées. La Direction accepte ou refuse l’offre selon le traitement prévu par DEV3. L’application ne doit pas créer de bon de commande avant la décision de la Direction.

## Finance

1. Examiner les montants estimés et les centres de coût sur `/finance/validation-demandes`.
2. Valider ou refuser la demande selon le circuit configuré.
3. Comparer les offres sur `/finance/validation-offres` et éventuellement proposer une offre.
4. Traiter les avoirs et les paiements comptables en attente sur `/finance/validations-comptables`.
5. Motiver chaque refus. Le compte Finance qui a créé l’avoir ou le paiement ne peut pas approuver sa propre pièce.

Un avoir validé diminue le montant net dû. Un paiement validé augmente le montant payé. Les pièces refusées ne sont pas incluses dans les soldes de facture.

## Comptable

1. Examiner les demandes qui lui sont affectées par le circuit de validation.
2. Comparer les offres et proposer une offre, si nécessaire.
3. Créer une facture à partir des quantités acceptées dans les bons de réception.
4. Pour un avoir, sélectionner la facture, indiquer les lignes et quantités à créditer, préciser le motif et rattacher un bon de retour validé si disponible.
5. Saisir un paiement et son justificatif ou sa référence. L’avoir ou le paiement reste en attente jusqu’à la décision de Finance.
6. Suivre les montants initiaux, les avoirs validés, les paiements validés, le reste à payer et les éventuels trop-perçus.

Les quantités d’avoir sont plafonnées côté serveur au reliquat de la ligne de facture. Si un bon de retour est rattaché, il doit être validé ou effectué, correspondre aux lignes concernées et couvrir la quantité créditée.

## Décision de la Direction

La Direction reste responsable de la décision finale sur la proposition active. L’écran et les règles d’acceptation/refus définitifs sont coordonnés avec DEV3 et ne sont pas modifiés dans ce lot.

## Routes principales

| Rôle | Route | Usage |
|---|---|---|
| Finance | `/finance/validation-demandes` | Demandes à valider |
| Finance | `/finance/validation-offres` | Comparer et proposer une offre |
| Finance | `/finance/validations-comptables` | Valider ou refuser avoirs et paiements |
| Comptable | `/comptable/validation-demandes` | Demandes affectées au Comptable |
| Comptable | `/comptable/validation-offres` | Comparer et proposer une offre |
| Comptable | `/comptable/factures` | Factures, soldes et avoirs |
| Comptable | `/comptable/factures/nouvelle` | Créer une facture |
| Comptable | `/comptable/avoirs/nouveau` | Saisir un avoir |
| Comptable | `/comptable/paiements` | Suivre les paiements |
| Comptable | `/comptable/paiements/nouveau` | Saisir un paiement |

## Mise à niveau de la base

Sur une base existante, appliquer une fois la migration additive avant de démarrer la nouvelle version :

```powershell
psql -U votre_utilisateur -d gestionachats -v ON_ERROR_STOP=1 -f database/Dev2-comptabilite-validation.sql
```

Pour une nouvelle base, le script `database/achats_database.sql` inclut déjà les colonnes d’approbation et les statuts `REFUSE`.

## Tests réalisés

Les tests d’intégration vérifient la séparation des rôles Finance/Comptable, l’approbation et le refus de pièces, et le rejet d’une quantité d’avoir excessive. Les tests s’exécutent sur `gestionachats_test`, une base distincte de la base partagée de développement.
