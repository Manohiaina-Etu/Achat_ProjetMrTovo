package mg.entreprise.gestionachats.repository;

import mg.entreprise.gestionachats.entity.Departement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartementRepository
        extends JpaRepository<Departement, Long> {

    /** Recherche par nom ou description, sans tenir compte de la casse. */
    @Query("""
            select d
            from Departement d
            where :texte is null
               or trim(:texte) = ''
               or lower(d.nom) like lower(concat('%', trim(:texte), '%'))
               or lower(coalesce(d.description, '')) like lower(concat('%', trim(:texte), '%'))
            """)
    Page<Departement> rechercherParTexte(@Param("texte") String texte, Pageable pageable);

}
