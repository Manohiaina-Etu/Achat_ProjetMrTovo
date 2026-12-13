package mg.entreprise.gestionachats.service.achat;

import java.util.*;
import java.math.BigDecimal;
import jakarta.persistence.*;
import mg.entreprise.gestionachats.entity.demande.*;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import mg.entreprise.gestionachats.repository.demande.DemandeAchatRepository;
import mg.entreprise.gestionachats.service.integration.*;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import mg.entreprise.gestionachats.common.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AchatService {
    private final ConsultationRepository q; private final EntityManager em; private final DemandeAchatRepository demandes; private final ConsultationStockPort stock; private final ConsultationBudgetPort budget; private final OffreApprouveePort approbation; private final ValidationMontantPort validation; private final UtilisateurService users;
    public AchatService(ConsultationRepository q,EntityManager em,DemandeAchatRepository d,ConsultationStockPort s,ConsultationBudgetPort b,ValidationMontantPort v,UtilisateurService u,OffreApprouveePort a) {this.q=q;this.em=em;demandes=d;stock=s;budget=b;validation=v;users=u;approbation=a;}
    @Transactional(readOnly=true)
    public List<Map<String,Object>> aTraiter() {
        var candidats=q.liste("select v.* from achats.v_demandes_achat v where not exists(select 1 from achats.bons_commande bc where bc.demande_id=v.id) order by date_demande desc,id desc");
        return candidats.stream().filter(v -> {
            var etat=String.valueOf(v.get("etat_code")); var statut=String.valueOf(v.get("statut_code"));
            if(Set.of("CREATION_DMD","STOCK","CONSULTATION_OFFRE").contains(etat) && "EN_ATTENTE".equals(statut)) return true;
            if("VALIDATION_MONTANT".equals(etat) && "VALIDE".equals(statut)) return true;
            if("VALIDATION_OFFRE".equals(etat) && Set.of("EN_ATTENTE", "REFUSE").contains(statut)) return true;
            if("VALIDATION_OFFRE".equals(etat) && "VALIDE".equals(statut)) {
                try {return approbation.consulter((Long)v.get("id")).isPresent();} catch(BusinessRuleException absent) {return false;}
            }
            return false;
        }).toList();
    }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> diagnostic(Long demandeId) {
        return inspecter(demandeId, true);
    }

    private List<Map<String,Object>> inspecter(Long demandeId, boolean avecBudget) {
        var lignes=q.liste("select l.id,l.article_id,l.centre_cout_id,l.quantite,a.nom article,p.pu_min_historique,p.pu_max_historique from achats.demandes_achat_lignes l join achats.articles a on a.id=l.article_id join achats.v_historique_prix_articles p on p.article_id=l.article_id where l.demande_id=? order by l.numero_ligne",demandeId);
        Map<Long,BigDecimal> restants=new HashMap<>();
        Map<Long,String> indisponibilites=new HashMap<>();
        for(var ligne:lignes) {
            Long articleId=(Long)ligne.get("article_id");
            BigDecimal quantite=(BigDecimal)ligne.get("quantite");
            ligne.put("stock",null); ligne.put("stock_message",null);
            ligne.put("budgets",List.of()); ligne.put("budget_message",null);
            ligne.put("statut_stock_calcule",null);
            ligne.put("montant_min_calcule",null); ligne.put("montant_max_calcule",null);
            if(!restants.containsKey(articleId) && !indisponibilites.containsKey(articleId)) {
                try {
                    BigDecimal disponible=stock.disponible(articleId);
                    if(disponible==null || disponible.signum()<0) throw new BusinessRuleException("Le contrat de stock n'a pas retourné de quantité exploitable.");
                    restants.put(articleId,disponible);
                } catch(BusinessRuleException e) {indisponibilites.put(articleId,e.getMessage());}
            }
            if(indisponibilites.containsKey(articleId)) ligne.put("stock_message",indisponibilites.get(articleId));
            else {
                BigDecimal disponible=restants.get(articleId);
                boolean couvert=disponible.compareTo(quantite)>=0;
                ligne.put("stock",disponible);
                ligne.put("statut_stock_calcule",couvert ? "DISPONIBLE" : "INDISPONIBLE");
                // Une quantité ne couvre pas deux lignes du même article.
                if(couvert) restants.put(articleId,disponible.subtract(quantite));
                if(couvert) {
                    ligne.put("montant_min_calcule",BigDecimal.ZERO.setScale(2));
                    ligne.put("montant_max_calcule",BigDecimal.ZERO.setScale(2));
                } else if(ligne.get("pu_min_historique")!=null && ligne.get("pu_max_historique")!=null) {
                    ligne.put("montant_min_calcule",quantite.multiply((BigDecimal)ligne.get("pu_min_historique")).setScale(2,java.math.RoundingMode.HALF_UP));
                    ligne.put("montant_max_calcule",quantite.multiply((BigDecimal)ligne.get("pu_max_historique")).setScale(2,java.math.RoundingMode.HALF_UP));
                }
            }
            if(avecBudget && ligne.get("centre_cout_id")!=null) {
                try {ligne.put("budgets",budget.consulter((Long)ligne.get("centre_cout_id")));}
                catch(BusinessRuleException e) {ligne.put("budget_message",e.getMessage());}
            }
        }
        return lignes;
    }

    public Map<String,Object> estimation(List<Map<String,Object>> lignes) {
        BigDecimal minimum=BigDecimal.ZERO,maximum=BigDecimal.ZERO;
        boolean complete=!lignes.isEmpty();
        for(var ligne:lignes) {
            if(ligne.get("montant_min_calcule")==null || ligne.get("montant_max_calcule")==null) {complete=false;continue;}
            if("INDISPONIBLE".equals(ligne.get("statut_stock_calcule"))) {
                BigDecimal quantite=(BigDecimal)ligne.get("quantite");
                minimum=minimum.add(quantite.multiply((BigDecimal)ligne.get("pu_min_historique")));
                maximum=maximum.add(quantite.multiply((BigDecimal)ligne.get("pu_max_historique")));
            }
        }
        return Map.of("complete",complete,"minimum",minimum.setScale(2,java.math.RoundingMode.HALF_UP),"maximum",maximum.setScale(2,java.math.RoundingMode.HALF_UP));
    }

    public boolean transmissible(Map<String,Object> demande) {
        return Set.of("CREATION_DMD","STOCK","CONSULTATION_OFFRE").contains(demande.get("etat_code")) && "EN_ATTENTE".equals(demande.get("statut_code"));
    }

    @Transactional
    public void modifierQuantite(String code, Long ligneId, BigDecimal quantite) {
        if (quantite.signum() <= 0 || quantite.stripTrailingZeros().scale() > 3
                || quantite.compareTo(new BigDecimal("99999999999.999")) > 0) {
            throw new BusinessRuleException("Saisissez une quantité positive avec au plus trois décimales.");
        }
        var demande = demandes.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Demande introuvable"));
        em.lock(demande, LockModeType.PESSIMISTIC_WRITE);
        if (!transmissible(q.un("select * from achats.v_demandes_achat where id=?", demande.getId()))) {
            throw new BusinessRuleException("La quantité ne peut plus être modifiée après transmission.");
        }
        var ligne = em.find(DemandeAchatLigne.class, ligneId);
        if (ligne == null || !ligne.getDemandeId().equals(demande.getId())) {
            throw new ResourceNotFoundException("Ligne de demande introuvable");
        }
        ligne.setQuantite(quantite);
    }

    @Transactional
    public void transmettre(String code,String login,String commentaire) {
        var acteur=users.courant(login);
        if(!Boolean.TRUE.equals(acteur.getActif()) || !"SERVICE_ACHAT".equals(acteur.getRole().getCode())) throw new org.springframework.security.access.AccessDeniedException("Action réservée au Service Achat");
        if(commentaire==null || commentaire.length()>8000) throw new BusinessRuleException("Commentaire invalide (8000 caractères maximum).");
        var demande=demandes.findByCode(code).orElseThrow(()->new ResourceNotFoundException("Demande introuvable"));
        em.lock(demande,LockModeType.PESSIMISTIC_WRITE);
        var etat=q.un("select * from achats.v_demandes_achat where id=?",demande.getId());
        if(!transmissible(etat)) throw new BusinessRuleException("La demande n'est plus transmissible");
        var diagnostic=inspecter(demande.getId(),false);
        if(!Boolean.TRUE.equals(estimation(diagnostic).get("complete"))) throw new BusinessRuleException("Estimation incomplète : stock indisponible ou historique de prix insuffisant. Aucune transmission effectuée.");
        for(var ligne:diagnostic) {
            var entite=em.find(DemandeAchatLigne.class,ligne.get("id"));
            entite.setStatutStock((String)ligne.get("statut_stock_calcule"));
            entite.setPuMinEstime((BigDecimal)ligne.get("pu_min_historique"));
            entite.setPuMaxEstime((BigDecimal)ligne.get("pu_max_historique"));
        }
        em.flush();
        var totaux=q.un("select * from achats.v_demandes_achat_totaux where demande_id=?",demande.getId());
        validation.soumettre(demande.getId(),acteur.getId(),(BigDecimal)totaux.get("total_min"),(BigDecimal)totaux.get("total_max"),commentaire);
    }
}
