package mg.entreprise.gestionachats.service;

import mg.entreprise.gestionachats.entity.CategorieBesoin;
import mg.entreprise.gestionachats.repository.CategorieBesoinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategorieBesoinService {

    private final CategorieBesoinRepository categorieBesoinRepository;

    public CategorieBesoinService(CategorieBesoinRepository categorieBesoinRepository) {
        this.categorieBesoinRepository = categorieBesoinRepository;
    }

    @Transactional(readOnly = true)
    public List<CategorieBesoin> obtenirToutes() {
        return categorieBesoinRepository.findAll();
    }

    @Transactional
    public CategorieBesoin enregistrer(CategorieBesoin categorieBesoin) {
        return categorieBesoinRepository.save(categorieBesoin);
    }

    @Transactional(readOnly = true)
    public Optional<CategorieBesoin> obtenirParId(Long id) {
        return categorieBesoinRepository.findById(id);
    }

    @Transactional
    public void supprimer(Long id) {
        categorieBesoinRepository.deleteById(id);
    }
}
