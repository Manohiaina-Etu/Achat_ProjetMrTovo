# Achats 

## Role : 

- Demandeur : chef de departement/service de direction
- Achats : Service achats
- validation montant : 
  - direction financier
  - chef comptable
- validation final du fournisseur/admin : direction general 
- gerer le BR et stock : magasin (dept logistique)  
  
## 1. Demande d' Achats 

  - exprimer par le service de direction (chef de departement)
  - champ 
    - iD demandeur : remplit automatique (user connecter)
    - iD departement : remplit automatique (departement de l user connecter)
    - Saisir besoin : liste deroulante 
    - quantite 
    - date souhaite 
    - centre de cout : departement qui charge le depende 
    - justification : pourquoi avez-vous besoin de cette article
  
## 2. Acheteur 

  - traiter par le service achats
  - consulter le stock
    - Si stock suffisant :
        - demande terminé : statut demande = materiel dispo dans stock
    - Si stock insuffisant 
      - la demande continue
  - il enleve le prix `pu` du besoin dans le stock (min et max historique d achat)
  => ex : 100 unites a 1000 Ar ou 9500

### 2-1. validation de la demande 

  - montant = pu x quantite  
  - si montant > 1000000 AR : valider par directeur financier 
  - else : valider par chef comptable
  - les deux validateur consulte le montant dans demande.centre de cout 
    - le centre de cout peuvent changer 

### 2-2. critere suggerer par le systeme pour le choix du systeme(configurable en background mais les donnes sont saisit)

  - selon la priorite : 
    -  **disponibilite :** definit par le demandeur 
    - **payement :** definit par le finance 
    - **delai de livraison :** service achats 
  
### 2-3. Consulter le fourniseur (service achats)

  - inferieur ou egale a 3
  - consulter dans la base le fournisseur dans la cattegoirie du besoin 
  - on saisit 
    - prix ( HT,TVA)
    - delai de livraison 
    - delai de payements 

### 2-4. Choix du fournisseur 

  - liste de fournisseur choisie avec :
      - difference de prix 
      - livraison (defference du jour)
      - payements (diff du jour)
  - Choix sont effectuer par : 
      - demandeur 
      - receptioneur 
      - fincance 
      - direction generale 

### 2-5. Si l 'offre du fournisseur valider par le direction generale 

  - saissir le Bon de commande  (service achats)
  - Bon de livraison : le livreur declare ce qui est livre (magassinier)
  - Bon de reception  (magassinier )
    - controlle : quantite reellement recue
    -  Stock 
       - quarantaine : produit recue mais pas autoriser a utiliser
       -  disponible
 - lors d'une anomalie
    - le service achats dans BR saissit: 
      - Bon de retour : excedant ou non conforme a la commande 
      - Reste a livrer 
      -  surplus
       - donner le produit a stocker au magassiner
                            
      - Reclamation (achats)
        - Id Commande 
        - ligne de commande 
        - saisir le reclamation 
        - type : mauvaise qualite , detorioration , autre
        - commentaire
        - envoyer par email
      
### 2-6. Facture  (finance)

  - compare le BC et BR 
  - calculer HT,TVA et TTC 

### 2-7.  Payements 

  - peuvent partielle 
  - facture distinctes

