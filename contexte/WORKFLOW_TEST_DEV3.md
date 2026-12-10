# Workflow de test — Dev3 Magasin et Direction

Ce guide couvre les fonctionnalités Dev3 qui ont un contrôleur et un traitement métier dans le dépôt : consultations Direction, décision d'offre, réception, retour, stock, mouvements et notifications. Il s'appuie sur le schéma PostgreSQL `achats`.

## 1. Préparer l'environnement

1. Démarrer PostgreSQL et l'application Spring Boot avec une base de développement.
2. Charger le schéma et les données de démonstration, puis le jeu Dev3 complémentaire :

   ```psql
   \i 'database/achats_database.sql'
   \i 'contexte/DEV3_DONNEES_TEST_COMPLEMENTAIRES.sql'
   ```

   Adapter les chemins à l'endroit où `psql` est lancé. Le script complémentaire définit lui-même `search_path` sur `achats, public`.
3. Se connecter avec les utilisateurs du jeu SQL (`USR-MAG-001`, `USR-DIR-001`, `USR-ACH-001`, etc.). Le SQL ne définit pas de mots de passe; utiliser ceux configurés localement par l'application.
4. La Direction et le Magasin doivent être testés avec leurs comptes respectifs. Le Magasin ne voit que les réceptions et retours de son département.

### Données de départ du scénario Dev3

| Code | État initial | Utilisation |
|---|---|---|
| `BC-DEV3-TEST-RECEPTION` | Commande avec une livraison attendue de 5, aucun BR | Créer une réception depuis le compte Magasin |
| `BR-DEV3-TEST-RETOUR` | 5 reçues, 4 acceptées, 1 refusée | Créer et suivre des retours; vérifier le stock |
| `RET-DEV3-TEST-ATTENTE` | Retour `EN_ATTENTE`, quantité 1 | Valider ou annuler |
| `RET-DEV3-TEST-VALIDE` | Retour `VALIDE`, quantité 1 | Effectuer le retour |
| `DA-001`, `BC-001`, `BR-001`, `RET-001` | Scénario de démonstration du SQL de base | Consultations Direction et données préexistantes |

Le script de données complémentaire est rejouable, mais les actions ci-dessous font évoluer les états. Pour retrouver le scénario initial, réinitialiser la base de développement puis relancer les deux scripts.

## 2. Réception et stock — compte MAGASIN

### 2.1. Lister et consulter les réceptions

1. Ouvrir `/magasin/bons-reception`.
2. Vérifier que les réceptions accessibles au département sont affichées, notamment `BR-DEV3-TEST-RETOUR`.
3. Ouvrir le détail de cette réception. Vérifier commande, date, lignes, quantités reçues, acceptées et refusées.
4. Ouvrir `/magasin/creer-bon-reception?bonCommandeId={id}` pour la commande `BC-DEV3-TEST-RECEPTION`. Son identifiant peut être obtenu avec :

   ```sql
   SELECT id FROM achats.bons_commande WHERE code = 'BC-DEV3-TEST-RECEPTION';
   ```

   Vérifier que la ligne clavier indique 5 à recevoir.

### 2.2. Enregistrer une réception complète, avec refus partiel

Dans le formulaire de création, choisir la commande de test et saisir pour la ligne : reçue `5`, acceptée `4`, refusée `1`, puis enregistrer.

Résultats attendus :

- Le formulaire revient à la liste avec un message contenant le code `BR-...` généré.
- Le nouveau BR apparaît dans la liste et son détail présente les quantités saisies.
- Seules les 4 unités acceptées créent un mouvement `RECEPTION` et augmentent le stock.
- Une nouvelle tentative de réception au-delà du restant est refusée; le stock ne doit pas être crédité deux fois.
- Le bon de livraison de la commande de test est `ATTENDUE`; il sert de quantité annoncée.

Contrôles SQL :

```sql
SELECT br.code, brl.quantite_recue, brl.quantite_acceptee, brl.quantite_refusee
FROM achats.bons_reception br
JOIN achats.bons_reception_lignes brl ON brl.bon_reception_id = br.id
WHERE br.bon_commande_id = (SELECT id FROM achats.bons_commande WHERE code = 'BC-DEV3-TEST-RECEPTION');

SELECT ms.type_mouvement, ms.variation, a.code AS article
FROM achats.mouvements_stock ms
JOIN achats.articles a ON a.id = ms.article_id
WHERE ms.commentaire LIKE '%réception%' OR ms.commentaire LIKE '%Reception%'
ORDER BY ms.id DESC;
```

### 2.3. Vérifier les validations de saisie

Sur une autre tentative de création, vérifier les erreurs pour ces valeurs invalides : quantité reçue négative; acceptée + refusée supérieure à reçue; quantité reçue supérieure au restant commandé/annoncé; commande sans quantité restante. Aucune ligne de réception ni mouvement ne doit être ajouté en cas de rejet.

## 3. Retours — compte MAGASIN

### 3.1. Consulter et créer un retour

1. Ouvrir `/magasin/bons-retour` et consulter `RET-DEV3-TEST-ATTENTE` et `RET-DEV3-TEST-VALIDE`.
2. Ouvrir `/magasin/ajouter-bon-retour?bonReceptionId={id}` pour `BR-DEV3-TEST-RETOUR`. L'id se récupère avec :

   ```sql
   SELECT id FROM achats.bons_reception WHERE code = 'BR-DEV3-TEST-RETOUR';
   ```

3. Vérifier que le formulaire ne propose que les unités acceptées encore disponibles. Créer un retour d'une unité avec un motif valide (par exemple `PRODUIT_ENDOMMAGE`) et un commentaire.
4. Vérifier qu'il apparaît en `EN_ATTENTE`, et que sa ligne est visible dans le détail.
5. Tenter une quantité supérieure au reliquat disponible : l'enregistrement doit être refusé. Les unités refusées lors de la réception ne peuvent pas être retournées.

Les motifs valides sont `PRODUIT_ENDOMMAGE`, `PRODUIT_DEFECTUEUX`, `PRODUIT_NON_CONFORME`, `PRODUIT_PERIME`, `ERREUR_LIVRAISON` et `AUTRE`.

### 3.2. Tester les transitions

Pour `RET-DEV3-TEST-ATTENTE`, essayer **Valider** et vérifier le statut `VALIDE`; recommencer avec un autre reset pour tester **Annuler** depuis `EN_ATTENTE` et vérifier `ANNULE`.

Pour `RET-DEV3-TEST-VALIDE`, choisir **Effectuer**. Résultats attendus : statut `EFFECTUE`, mouvement `RETOUR_FOURNISSEUR` de variation négative et stock diminué d'une unité. Recharger la page et vérifier qu'aucun second mouvement n'est créé. L'exécution directe depuis `EN_ATTENTE` doit être refusée; un retour terminé ne peut pas être exécuté/annulé une nouvelle fois.

Contrôle SQL :

```sql
SELECT r.code, r.statut, rl.quantite_a_retourner,
       ms.type_mouvement, ms.variation
FROM achats.bons_retour r
JOIN achats.bons_retour_lignes rl ON rl.bon_retour_id = r.id
LEFT JOIN achats.mouvements_stock ms ON ms.ligne_retour_id = rl.id
WHERE r.code LIKE 'RET-DEV3-TEST-%'
ORDER BY r.code;
```

## 4. Consulter stock et mouvements — compte MAGASIN

1. Ouvrir `/magasin/stocks`. Vérifier les quantités disponibles et le statut de l'article après réception et retour.
2. Ouvrir `/magasin/mouvements-stock`. Vérifier les lignes `RECEPTION` positives et `RETOUR_FOURNISSEUR` négatives, avec article, magasin, utilisateur et commentaire.
3. Comparer le stock affiché à la somme des variations des mouvements de l'article dans le magasin `MAG-LOG`.

```sql
SELECT a.code, s.quantite_disponible, COALESCE(SUM(ms.variation), 0) AS somme_mouvements
FROM achats.stocks s
JOIN achats.magasins m ON m.id = s.magasin_id AND m.code = 'MAG-LOG'
JOIN achats.articles a ON a.id = s.article_id
LEFT JOIN achats.mouvements_stock ms ON ms.magasin_id = s.magasin_id AND ms.article_id = s.article_id
GROUP BY a.code, s.quantite_disponible
ORDER BY a.code;
```

## 5. Notifications

Après une réception, ouvrir `/notifications` avec les comptes Service Achat et demandeur : vérifier la notification de réception. Après création ou transition d'un retour, vérifier les notifications du Service Achat et du Comptable. Une notification de décision Direction est aussi créée pour le Service Achat et le demandeur.

Vérification SQL facultative :

```sql
SELECT n.message, r.code AS retour, d.code AS demande
FROM achats.notifications n
LEFT JOIN achats.bons_reception br ON br.id = n.bon_reception_id
LEFT JOIN achats.demandes_achat d ON d.id = n.demande_id
LEFT JOIN achats.bons_retour r ON n.message LIKE '%' || r.code || '%'
WHERE br.code LIKE 'BR-DEV3-TEST-%' OR d.code LIKE 'DA-DEV3-TEST-%'
ORDER BY n.id DESC;
```

## 6. Direction — compte DIRECTION

### 6.1. Consultations

Vérifier que les pages s'ouvrent et présentent des données cohérentes :

| Fonction | URL | Vérification |
|---|---|---|
| Liste des demandes | `/direction/demandes` | Demandes, demandeurs, départements |
| Détail d'une demande | `/direction/demandes/{id}` | Lignes, historique, validations |
| Liste des commandes | `/direction/bons-commande` | BC-001 et commandes Dev3 |
| Détail d'une commande | `/direction/bons-commande/{id}` | Fournisseur et lignes |
| Liste des réceptions | `/direction/bons-reception` | BR de tous départements |
| Détail d'une réception | `/direction/bons-reception/{id}` | Lignes reçues et acceptées/refusées |
| Factures | `/direction/factures` | FAC-001 et agrégats de paiement |
| Détail facture | `/direction/factures/{id}` | Lignes et totaux |
| Paiements | `/direction/paiements` | PAY-001 et PAY-002 |
| Détail paiement | `/direction/paiements/{id}` | Montant, référence, statut |

Les paramètres `{id}` sont des identifiants numériques de base, pas les codes métier. Exemple pour `DA-001` :

```sql
SELECT id FROM achats.demandes_achat WHERE code = 'DA-001';
```

### 6.2. Décider une offre

Le scénario SQL de base a déjà une décision pour `DA-001`; il ne constitue donc pas une offre en attente. Pour tester ce parcours, préparer une demande/offre/choix actif non encore présent dans `decisions_direction` via les modules Dev1/Dev2, puis :

1. Ouvrir `/direction/validation-offres` et vérifier que ce choix est listé.
2. Ouvrir son détail et vérifier fournisseur, montant et lignes.
3. Enregistrer **Accepter** avec un commentaire. Vérifier le retour à la liste, la disparition du choix en attente et la décision `ACCEPTER`.
4. Refaire avec un autre choix en attente et **Refuser**; vérifier `REFUSER`.
5. Vérifier que le même choix ne peut pas recevoir une seconde décision et que les notifications au Service Achat/demandeur sont créées.

Si les parcours d'approbation amont ne sont pas encore branchés, cette partie nécessite la création contrôlée d'un choix actif sans décision dans la base de développement. La consultation de Direction reste testable avec les données préchargées.

### 6.3. Créer une demande depuis Direction

Ouvrir `/direction/ajouter-demande`, vérifier les articles et centres de coût proposés, puis soumettre une demande valide. La création délègue à `DemandeService` de Dev1 : le test d'écriture n'est possible que lorsque ce service est fourni dans l'application. Vérifier ensuite la nouvelle demande dans `/direction/demandes`.

## 7. Contrôles d'accès et erreurs

- Un compte non autorisé ne doit pas accéder aux routes Magasin ou Direction (réponse interdite/403 selon la configuration).
- Un compte Magasin d'un autre département ne doit pas ouvrir le détail d'une réception/retour hors périmètre.
- Un identifiant inexistant pour un détail doit afficher une erreur maîtrisée, sans exposer de trace technique.
- Après chaque action qui échoue, contrôler qu'aucun état partiel (BR, statut, mouvement ou notification) n'a été enregistré.

## 8. Périmètre / dépendances à garder en tête

- La page actuellement branchée pour créer une réception sélectionne un **bon de commande** (`bonCommandeId`); le scénario de test utilise la ligne BL correspondante pour limiter la quantité annoncée. Le contrat de mission mentionne une entrée par bon de livraison, alors que le contrôleur actif ne prend pas `livraison` en paramètre.
- La liste Direction des réceptions est en lecture seule; les actions d'écriture de réception/retour sont réservées au Magasin.
- La création de demande Direction dépend de `DemandeService` de Dev1. Les listes et détails de données qui existent déjà sont testables séparément.
- Les validations de décision Direction doivent être alimentées par une offre sélectionnée sans décision, préparée par les modules amont.
- Ce document est un parcours manuel; il ne remplace pas des tests automatisés ni une recette sur les comptes et permissions de l'environnement cible.
