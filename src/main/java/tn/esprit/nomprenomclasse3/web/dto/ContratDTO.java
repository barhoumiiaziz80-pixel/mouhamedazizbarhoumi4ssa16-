package tn.esprit.nomprenomclasse3.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContratDTO {
    private Long idContrat;
    @NotNull(message = "La date de signature est obligatoire")
    private LocalDate dateSignature;
    @NotNull(message = "Le montant total est obligatoire")
    private BigDecimal montantTotal;
    private Boolean valide;

    // Lecture seule
    private Long idClient;
    private Long idReservation;

    // En entrée (création du contrat) : paiements créés avec le contrat
    @Valid   // valide aussi chaque paiement de la liste
    private List<PaiementDTO> paiements;
}
