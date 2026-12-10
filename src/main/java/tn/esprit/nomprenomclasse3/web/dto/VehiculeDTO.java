package tn.esprit.nomprenomclasse3.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonAlias;
import tn.esprit.nomprenomclasse3.Domain.CategorieVehicule;
import tn.esprit.nomprenomclasse3.Domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiculeDTO {
    private Long idVehicule;
    @NotBlank(message = "L'immatriculation est obligatoire")
    private String immatriculation;
    @NotBlank(message = "La marque est obligatoire")
    private String marque;
    @NotBlank(message = "Le modèle est obligatoire")
    private String modele;
    @NotNull(message = "La catégorie est obligatoire")
    private CategorieVehicule categorie;
    @NotNull(message = "Le statut est obligatoire")
    private StatutVehicule statut;

    // Lecture seule : l'affectation passe par PUT /vehicule/{id}/agence/{idAgence}
    private AgenceDTO agence;

    // Accepte aussi "tarifJournalier" en entrée (ancien format JSON)
    @NotNull(message = "Le tarif est obligatoire")
    @JsonAlias("tarifJournalier")
    private BigDecimal tarif;

    // Lecture seule : libellés des équipements
    private List<String> equipements;
}
