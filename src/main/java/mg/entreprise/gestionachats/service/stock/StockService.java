package mg.entreprise.gestionachats.service.stock;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface StockService {
    java.math.BigDecimal disponible(Long articleId);
}
