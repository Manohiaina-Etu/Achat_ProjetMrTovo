# Gestion des achats — Dev 1

Cette branche `dev1-eddy-demande-service-achat` part du socle commun publié sur
`dev` et implémente les modules Demandeur et Service Achat : demandes multiligne,
historique, traitement et estimations, fournisseurs/offres, bons de commande et
consultation des livraisons. L'authentification des six rôles et les autres écrans
du socle sont conservés.

Les validations, budgets, stocks, choix d'offre et décisions de Direction passent
par les contrats des modules responsables. Une dépendance absente est signalée
explicitement. Voir [la note d'intégration Dev 1](docs/DEV1_INTEGRATION.md).

## Configuration

Prérequis : **JDK 17+** complet et PostgreSQL. Le Maven Wrapper est fourni.

Créer une base de développement vide, y exécuter une fois le script officiel et
copier le modèle de configuration :

```powershell
psql -U votre_utilisateur -d gestionachats -v ON_ERROR_STOP=1 -f database/achats_database.sql
Copy-Item .env.example .env
```

Renseigner `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` dans `.env`, ignoré par Git.
Hibernate utilise `ddl-auto=validate`, le schéma `achats` et
`search_path=achats,public`, nécessaire aux triggers du script officiel.

## Comptes de test

Ajouter dans `.env` un secret **distinct** de 12 caractères minimum (72 octets
UTF-8 maximum) par compte à initialiser :

| Rôle | Identifiant | Variable locale |
|---|---|---|
| Demandeur | `rakoto.jean` | `INIT_PASSWORD_USR_012` |
| Service Achat | `rasoa.marie` | `INIT_PASSWORD_USR_ACH_001` |
| Finance | `andry.hery` | `INIT_PASSWORD_USR_FIN_001` |
| Comptable | `voahangy.lalao` | `INIT_PASSWORD_USR_CPT_001` |
| Magasin | `tiana.faly` | `INIT_PASSWORD_USR_MAG_001` |
| Direction | `hery.direction` | `INIT_PASSWORD_USR_DIR_001` |

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=initialiser-mots-de-passe"
```

Le profil encode avec BCrypt uniquement les mots de passe encore `NULL`.
Il ne remplace aucun mot de passe existant. Arrêter ensuite l'application et
retirer les variables d'initialisation du fichier local.

## Démarrage et tests

```powershell
.\mvnw.cmd spring-boot:run
```

L’application écoute par défaut sur [http://localhost:8080](http://localhost:8080). Le port peut être remplacé avec `SERVER_PORT`.

## Fonctionnalités présentes

- Page d’accueil avec des liens vers les référentiels.
- CRUD des départements : liste, création, modification et suppression.
- CRUD des catégories de besoin : liste, création, modification et suppression.
- Validation des champs nom et description côté serveur.
- Requêtes de recherche paginées dans les repositories, disponibles pour être utilisées par les services et contrôleurs.
- Espaces Thymeleaf Finance et Comptable : validations, sélection des offres, factures, avoirs et paiements.
- Routes MVC sous `/finance/**` et `/comptable/**`, et API comptable sous `/api/comptabilite/**`.

Voir [`WORKFLOW_FINANCE_COMPTABLE.md`](WORKFLOW_FINANCE_COMPTABLE.md) pour le détail des parcours et des routes.

Les pages des deux référentiels et les ressources statiques sont actuellement autorisées sans authentification pour faciliter les essais. La protection CSRF reste active pour les formulaires. Cette configuration est à revoir avant tout déploiement réel.

## Structure du code

```text
src/main/java/mg/entreprise/gestionachats/
├── config/       Configuration Spring Security
├── controller/   Routes web et préparation des vues
├── entity/       Entités JPA
├── repository/   Accès aux données Spring Data
└── service/      Logique applicative et transactions

src/main/resources/
├── static/css/   Feuilles de style
├── templates/    Pages Thymeleaf
└── application.properties
```

Pour ajouter une fonctionnalité, suivez le découpage par responsabilités : entité et contraintes, repository, service pour les opérations métier, contrôleur MVC, puis vues Thymeleaf si nécessaire.
   ```powershell
   . .\scripts\Use-Java.ps1 -JdkHome 'C:\chemin\vers\jdk-17'
   ```

Ouvrir `http://localhost:8080` (port configurable avec `SERVER_PORT`). Si Windows
utilise un JRE ou un `JAVA_HOME` incorrect, charger un JDK dans le terminal :

```powershell
. .\scripts\Use-Java.ps1 -JdkHome 'C:\chemin\vers\jdk-17'
```

Créer une **base de test distincte**, y exécuter le même script SQL et copier
`.env.test.example` vers `.env.test` avec ses trois paramètres de connexion.

```powershell
.\mvnw.cmd clean test
```

La suite de **40 cas** comprend 5 tests unitaires et 35 cas d'intégration PostgreSQL.
Les 22 cas métier utilisent des mocks de contrats externes uniquement dans les
tests, pour vérifier notamment les offres, les BC, les rollback et la concurrence.
Les 13 autres cas d'intégration vérifient les mappings et la sécurité sans mocks.

## Organisation de l'équipe

```powershell
git fetch origin
git switch -c ma-branche origin/dev
```

Chaque développeur travaille sur sa branche issue de `dev`, puis propose ses
changements par pull request. Le chef de projet coordonne l'intégration dans la
branche principale, actuellement `master`. Cette livraison est poussée uniquement
sur `dev1-eddy-demande-service-achat`.

Les packages et templates suivent le squelette commun : `demande`, `achat`,
`commande`, `reception`, `validation`, etc. Les services et contrôleurs POST Dev 1
sont implémentés ; les autres workflows restent les contrats et écrans du socle.

- [Correspondance des entités et tables SQL](docs/mappings.md)
- [Pages frontend, routes et templates du socle](docs/routes-socle.csv)
- [Contrats du socle](docs/integration.md)
- [Livraison et dépendances Dev 1](docs/DEV1_INTEGRATION.md)

L'ancien exemple `CategorieBesoin` ne correspond à aucune table SQL : sa persistance
a été retirée dans le socle. `/categories-besoin` redirige vers les catégories
d'articles, réservées à la Direction. `Departement` utilise `achats.departements`.

## Mise à niveau du circuit achats

Sur une base existante, appliquer `database/20261213-circuit-achats.sql` après la migration
comptable Dev 2. Elle initialise le seuil à 1 000 000 Ar et aligne les plafonds SQL
sur les statuts des pièces. Ajuster les bornes de `achats.circuits_validation_montant`
ensemble si le seuil change. Une base neuve utilise directement `database/achats_database.sql`.

Pour activer les pièces jointes sur une base existante, appliquer aussi
`database/20261213-justificatifs-paiement.sql`. Les fichiers sont stockés en base
et téléchargés depuis les espaces Comptable, Finance et Direction.
