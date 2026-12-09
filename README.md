# Gestion des achats ? socle commun

La branche `dev` fournit le point de d?part partag? : Spring Boot MVC, PostgreSQL,
Thymeleaf, authentification BCrypt, sessions, autorisations et navigation pour les
six r?les. Les 40 ?crans du frontend sont repris dans 27 templates partag?s.
Les formulaires m?tier sont pr?par?s et d?sactiv?s : aucun workflow de demande,
offre, validation, commande, r?ception, facturation ou paiement n'est impl?ment?.

## Installation

Pr?requis : **JDK 17+** complet et PostgreSQL. Le Maven Wrapper est fourni.

1. Cr?er une base de d?veloppement vide, puis ex?cuter une fois le script officiel :

   ```powershell
   psql -U votre_utilisateur -d gestionachats -v ON_ERROR_STOP=1 -f database/achats_database.sql
   Copy-Item .env.example .env
   ```

2. Renseigner `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` dans `.env`. Ce fichier est
   ignor? par Git. Hibernate utilise `ddl-auto=validate`, le sch?ma `achats` et
   `search_path=achats,public`, n?cessaire aux triggers du script officiel.

3. Initialiser les comptes de d?monstration : ajouter dans `.env` un secret
   **distinct** de 12 caract?res minimum (72 octets UTF-8 maximum) pour chaque compte :

   | R?le | Identifiant | Variable locale |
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
   Il ne remplace aucun mot de passe existant. Arr?ter ensuite l'application et
   retirer les variables d'initialisation du fichier local.

4. D?marrer normalement et ouvrir `http://localhost:8080` :

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   Le port est configurable par `SERVER_PORT`. Si Windows utilise un JRE ou si
   `JAVA_HOME` est incorrect, charger un JDK dans le terminal courant :

   ```powershell
   . .\scripts\Use-Java.ps1 -JdkHome 'C:\chemin\vers\jdk-17'
   ```

## Tests

Cr?er une **base de test distincte**, y ex?cuter le m?me script SQL, copier
`.env.test.example` vers `.env.test` et renseigner ses trois param?tres.
Les tests utilisent PostgreSQL r?el ; leurs modifications sont annul?es par transaction.

```powershell
.\mvnw.cmd clean test
```

La suite v?rifie les 38 mappings JPA et leurs relations, les connexions des six
r?les, les redirections, les sidebars, les 40 ?crans, les refus d'acc?s, CSRF,
les comptes inactifs/sans mot de passe, les sessions et la d?connexion.
Deux tests unitaires v?rifient que les contrats non impl?ment?s ne simulent
aucune approbation ni donn?e de stock/budget.

## Organisation de l'?quipe

```powershell
git fetch origin
git switch -c ma-branche origin/dev
```

Chaque d?veloppeur travaille sur sa propre branche issue de `dev`, puis propose
ses changements par pull request. L'int?gration dans la branche principale est
coordonn?e par le chef de projet. La branche principale actuelle du d?p?t est
`master` ; ce socle ne la renomme et ne la modifie pas.

Les packages et templates suivent la convention du squelette commun : `demande`,
`achat`, `commande`, `reception`, `validation`, etc. Les routes sont `/demandes`,
`/achats/*`, `/finance/*`, `/comptable/*`, `/magasin/*` et `/direction/*`.
Les services m?tier sont des **interfaces ? impl?menter**, sans contr?leurs POST
associ?s. Le formulaire de connexion est trait? par Spring Security.

- [Correspondance des entit?s et tables SQL](docs/mappings.md)
- [Correspondance des pages frontend, routes et templates](docs/routes-socle.csv)
- [Contrats et conventions](docs/integration.md)

L'ancien exemple `CategorieBesoin` ne correspond ? aucune table SQL : sa persistance
a ?t? retir?e. `/categories-besoin` redirige vers le r?f?rentiel r?el des cat?gories
d'articles, r?serv? ? la Direction. `Departement` utilise `achats.departements`.
