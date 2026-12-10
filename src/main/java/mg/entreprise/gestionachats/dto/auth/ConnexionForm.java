package mg.entreprise.gestionachats.dto.auth;

import jakarta.validation.constraints.NotBlank;
public record ConnexionForm(@NotBlank String nomUtilisateur, @NotBlank String password) {}
