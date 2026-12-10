# Contrats du socle

Les entités et repositories sont communs. Les identifiants FK sont les colonnes
persistées ; les associations JPA correspondantes sont disponibles en lecture.
Les clés composées utilisent `@IdClass`. Les vues `v_*` se consultent par
DTO/projection ou par `ConsultationRepository`, sans entité modifiable de vue.
Les montants utilisent `BigDecimal`. Aucun workflow métier n'est livré sur `dev`.

Les interfaces `service/*` décrivent les points d'entrée à implémenter. Les
contrôleurs présents n'exposent que les écrans GET. Un développeur remplace le
contrat de son module par son implémentation, ajoute ses contrôleurs POST et
connecte les DTO/templates existants sans dupliquer les packages ou entités.

Les ports de `service/integration` servent aux dépendances entre modules :

| Port | Responsabilité |
|---|---|
| `ValidationMontantPort` | Dev 2 : transmission au circuit SQL et consultation du résultat |
| `ConsultationBudgetPort` | Dev 2 : budget par centre, département et exercice |
| `ConsultationStockPort` | Dev 3 : disponibilité réelle d'un article |
| `OffreApprouveePort` | Adaptation Dev 2/3 : choix actif et accord explicite de la Direction |

Les beans de repli d'`IntegrationConfig` signalent l'absence du service par une
exception explicite. Ils ne créent ni validation, ni approbation, ni stock fictif.
Les futurs beans implémentant les ports remplacent automatiquement ces replis.
Les opérations d'intégration d'un workflow doivent participer à la transaction
appelante et verrouiller les données de décision nécessaires.

`ConsultationBudgetPort.consulter` retourne des lignes dont les clés suivent
`v_budget_centres_cout` (`libelle`, `departement`, `exercice`, `budget_alloue`,
`budget_consomme`, `budget_restant`). Les paramètres financiers et le nombre
maximal d'offres se lisent dans les tables de configuration SQL.

L'identité, le rôle et le département viennent de l'utilisateur authentifié.
Les futures mutations doivent vérifier leur périmètre côté service et rester
transactionnelles. Les services propriétaires gèrent seuls leurs écritures.
