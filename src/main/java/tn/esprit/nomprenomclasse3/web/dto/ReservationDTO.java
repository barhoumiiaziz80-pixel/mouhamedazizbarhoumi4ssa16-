package tn.esprit.nomprenomclasse3.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.nomprenomclasse3.Domain.StatutReservation;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {
    private Long idReservation;
    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;
    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;
    @NotNull(message = "Le statut est obligatoire")
    private StatutReservation statut;

    // Relations aplaties. Lecture seule (client et véhicule passent dans l'URL)
    private Long idClient;
    private String nomClient;
    private Long idVehicule;
    private String immatriculationVehicule;
    private Long idContrat;
}
