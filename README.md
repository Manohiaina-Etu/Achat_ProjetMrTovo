# Gestion des achats

Application web de gestion des achats, développée avec Java, Spring Boot, Spring Data JPA, Thymeleaf et PostgreSQL.

Le dépôt fournit un squelette de départ pour l’équipe. Il comprend actuellement deux exemples fonctionnels de gestion de référentiels : les départements et les catégories de besoin. Le processus complet décrit dans [`contexte/Fonctionnalite.md`](contexte/Fonctionnalite.md) reste à développer.

## Technologies et prérequis

- Java 17 ou plus récent
- PostgreSQL
- Maven Wrapper fourni dans le dépôt (`mvnw` et `mvnw.cmd`)

La version de Spring Boot est définie dans [`pom.xml`](pom.xml).

## Configuration locale

1. Créez dans PostgreSQL une base nommée `gestionachats` et un utilisateur ayant les droits nécessaires sur cette base.
2. À la racine du projet, copiez le modèle d’environnement :

   ```powershell
   Copy-Item .env.example .env
   ```

3. Modifiez `.env` avec les paramètres de votre PostgreSQL :

   ```dotenv
   DB_URL=jdbc:postgresql://localhost:5432/gestionachats
   DB_USERNAME=votre_utilisateur_postgresql
   DB_PASSWORD=votre_mot_de_passe_postgresql
   SERVER_PORT=8080
   ```

Le fichier `.env` est chargé par Spring Boot et ignoré par Git. Ne commitez pas vos identifiants. Le fichier `.env.example` est le modèle partageable.

En développement, Hibernate met à jour le schéma avec `spring.jpa.hibernate.ddl-auto=update`. Cette configuration est destinée au développement local ; une stratégie de migrations et une configuration de production restent à définir.

## Lancer l’application

Depuis la racine du projet :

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

## Tests

Pour exécuter les tests :

```powershell
.\mvnw.cmd test
```

Le test fourni vérifie actuellement le chargement du contexte Spring.

## Développement en équipe

- Ne commitez pas `.env`, les mots de passe ni les fichiers de configuration personnels de l’IDE.
- Gardez `.env.example` à jour lorsque de nouvelles variables d’environnement deviennent nécessaires.
- Ajoutez des tests pour les règles métier et les parcours importants au fur et à mesure de leur implémentation.
- Décrivez dans les commits les changements fonctionnels apportés.
