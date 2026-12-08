package mg.entreprise.gestionachats.repository;

import mg.entreprise.gestionachats.entity.CategorieBesoin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategorieBesoinRepository extends JpaRepository<CategorieBesoin, Long> {

    /** Recherche paginée avec filtres facultatifs sur le nom et la description. */
    @Query("""
            select c
            from CategorieBesoin c
            where (:nom is null
                   or trim(:nom) = ''
                   or lower(c.nom) like lower(concat('%', trim(:nom), '%')))
              and (:description is null
                   or trim(:description) = ''
                   or lower(coalesce(c.description, '')) like lower(concat('%', trim(:description), '%')))
            """)
    Page<CategorieBesoin> rechercher(
            @Param("nom") String nom,
            @Param("description") String description,
            Pageable pageable);
}
