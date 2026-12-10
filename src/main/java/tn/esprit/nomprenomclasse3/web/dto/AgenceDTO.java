package tn.esprit.nomprenomclasse3.web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgenceDTO {
    private Long idAgence;
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;
    @NotBlank(message = "La ville est obligatoire")
    private String ville;
    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;
    @NotBlank(message = "Le téléphone est obligatoire")
    private String telephone;

    // Lecture seule : rempli dans les réponses, ignoré en entrée
    private List<EmployeDTO> employes;
}
