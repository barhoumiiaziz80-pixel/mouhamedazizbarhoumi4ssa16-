package tn.esprit.nomprenomclasse3.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.nomprenomclasse3.Domain.RoleEmploye;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeDTO {
    private Long idEmploye;
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;
    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;
    @NotNull(message = "Le rôle est obligatoire")
    private RoleEmploye role;

    // Agence aplatie (évite la boucle Agence <-> Employe). Lecture seule.
    private Long idAgence;
    private String nomAgence;
}
