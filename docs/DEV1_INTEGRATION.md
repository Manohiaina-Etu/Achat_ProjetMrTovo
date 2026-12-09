# Livraison Dev 1 — Demandeur et Service Achat

Branche : `dev1-eddy-demande-service-achat`, issue du socle `dev` (`0b5bef4`).
Cette livraison ne modifie pas `dev` ni `master`.

## Fonctionnalités et routes

| Périmètre | Routes principales | Comportement |
|---|---|---|
| Demandeur | `/demandes`, `/demandes/nouvelle`, `/demandes/{code}` | Liste par département, création transactionnelle mère/lignes/historique, détail protégé |
| Traitement Achat | `/achats/demandes`, `/achats/demandes/{code}` | File filtrée par workflow, prix historiques, diagnostic stock/budget par contrats, estimations |
| Transmission | `POST /achats/demandes/{code}/transmettre` | Vérifie l'état, calcule les estimations puis appelle le service Dev 2 dans la transaction |
| Fournisseurs | `/achats/fournisseurs` | Coordonnées réelles des fournisseurs actifs, recherche d'une demande |
| Offres | `/achats/demandes/{code}/offres` (GET/POST) | Validation du montant préalable, prix/TVA contrôlés, totaux SQL, unicité et limite en base |
| Commandes | `/achats/bons-commande`, `/achats/bons-commande/nouveau?demande={code}`, `/achats/bons-commande/{code}` | Préparation et création après approbation, copie des prix et quantités, protection contre les doublons |
| Livraisons | `/achats/bons-livraison`, `/achats/bons-livraison/{code}` | Consultation seule, aucun contrôleur d'écriture |
| Direction | `/direction/demandes`, `/direction/ajouter-demande`, `/direction/bons-commande` | Réutilisation des services Dev 1, sans décision métier Dev 3 |

Les formulaires utilisent des DTO ; le demandeur et son département viennent du
compte authentifié. Les codes d'état/statut utilisés correspondent aux références
du SQL ; leurs identifiants sont lus en base. Aucun seuil financier ou nombre
maximal d'offres n'est fixé dans Java. Les vues SQL fournissent les consultations
et totaux. Les arrondis monétaires sont réalisés sur les sommes, comme en SQL.

## Points d'entrée fournis aux autres développeurs

- `service.demande.DemandeService.creer(login, DemandeForm)` retourne le code créé.
- `DemandeConsultationService.accessibles(login)` et `detail(code, login)` appliquent
  le périmètre. Les méthodes `lignes(code)` et `historique(demandeId)` sont des
  consultations internes à appeler après cette vérification.
- `DemandeWorkflowService.enregistrer(demandeId, evenement, etatCode, statutCode,
  acteurId, commentaire)` écrit uniquement dans `historique_demandes`, avec un
  verrou sur la demande. L'événement doit être unique pour cette demande.
- `service.achat.OffreFournisseurQueryService.offres(code)` et `lignes(code)` lisent
  les offres et leurs totaux ; `FournisseurQueryService.tous()` lit les fournisseurs.
- `service.commande.BonCommandeService.tous()`, `detail(code)` et `lignes(code)`
  permettent les consultations des commandes par les autres modules.
- `service.reception.BonLivraisonQueryService` implémente le contrat de consultation
  `BonLivraisonService` et n'expose aucune écriture.

## Dépendances à connecter

Les quatre ports existants du socle restent les points d'intégration. Aucun
résultat favorable, budget ou stock n'est simulé en production.

| Responsable | Port et obligations | Conséquence tant qu'il manque |
|---|---|---|
| Dev 2 | `ValidationMontantPort.soumettre(...)` crée la validation, choisit le circuit SQL et appelle `DemandeWorkflowService` pour tracer la transmission. `estFavorable(id)` vérifie la décision applicable. | Transmission et gestion des offres bloquées |
| Dev 2 | `ConsultationBudgetPort.consulter(centreId)` fournit les clés de `v_budget_centres_cout` | Modale budgétaire affiche l'indisponibilité |
| Dev 3 | `ConsultationStockPort.disponible(articleId)` retourne une quantité `BigDecimal` non négative et non nulle | Diagnostic stock/estimation incomplets, transmission bloquée |
| Dev 2 + Dev 3 | `OffreApprouveePort.consulter(demandeId)` retourne `Optional<Approbation(choixId, offreId)>` uniquement pour un choix actif explicitement accepté par la Direction | Préparation/création du BC bloquées |

Les beans implémentant ces ports remplacent les replis d'`IntegrationConfig`.
Ils doivent participer à la transaction appelante (`REQUIRED`), propager les
erreurs et verrouiller les validations/choix/décisions nécessaires pour préserver
leur cohérence jusqu'à la création du document. Les écritures dans
`validations_montant`, `affectations_centre_cout`, `choix_offres`,
`decisions_direction`, `bons_livraison` et `bons_livraison_lignes` restent aux
modules responsables. Cette livraison n'en effectue aucune en production.

## Vérification

```powershell
. .\scripts\Use-Java.ps1
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Configurer `.env` et une base PostgreSQL distincte dans `.env.test` selon le README.
Les secrets restent locaux et ne sont pas versionnés.

Résultats de cette livraison : **40/40 cas automatisés réussis** (5 unitaires et
35 cas d'intégration PostgreSQL, dont 22 avec contrats externes mockés). Une
recette HTTP réelle sans mocks a également vérifié les six connexions/sessions,
la création multiligne, le rollback, les consultations et les blocages des contrats
absents. Le contrôle visuel interactif n'a pas pu être finalisé dans le navigateur.
Le POST refusé par CSRF affiche désormais bien une page 403, en conservant la
méthode de la requête transférée vers le gestionnaire d'erreur.

La suite couvre les 38 mappings, l'authentification des six rôles, les 40 écrans,
la création HTTP multiligne, les identités injectées, le périmètre, les références
inactives, les rollback, les montants et arrondis, l'unicité, la limite d'offres,
l'approbation préalable au BC, la copie des prix et les créations concurrentes.
Les tests métier utilisent PostgreSQL réel et des mocks **uniquement dans les
tests** pour les contrats Dev 2/3. Ils ne remplacent pas une recette commune après
branchement des services responsables.

Les fichiers de test peuvent créer des fixtures de choix et de décision dans la
base de test ; elles sont annulées ou nettoyées. Aucun workflow Finance, Comptable,
Magasin ou Direction n'est implémenté dans les sources de production.
