
package mg.entreprise.gestionachats.service;

import mg.entreprise.gestionachats.entity.Departement;
import mg.entreprise.gestionachats.repository.DepartementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DepartementService {

    private final DepartementRepository departementRepository;

    public DepartementService(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    // Enregistrer un département
    @Transactional
    public Departement enregistrer(Departement departement) {
        return departementRepository.save(departement);
    }

    // Récupérer tous les départements
    @Transactional(readOnly = true)
    public List<Departement> obtenirTous() {
        return departementRepository.findAll();
    }

    // Rechercher un département par son ID
    @Transactional(readOnly = true)
    public Optional<Departement> obtenirParId(Long id) {
        return departementRepository.findById(id);
    }

    // Supprimer un département
    @Transactional
    public void supprimer(Long id) {
        departementRepository.deleteById(id);
    }
}
