package tn.esprit.nomprenomclasse3.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.nomprenomclasse3.Domain.ModePaiement;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaiementDTO {
    private Long idPaiement;
    @NotNull(message = "Le montant est obligatoire")
    private BigDecimal montant;
    @NotNull(message = "La date de paiement est obligatoire")
    private LocalDate datePaiement;
    @NotNull(message = "Le mode de paiement est obligatoire")
    private ModePaiement modePaiement;

    // Lecture seule
    private Long idContrat;
}
