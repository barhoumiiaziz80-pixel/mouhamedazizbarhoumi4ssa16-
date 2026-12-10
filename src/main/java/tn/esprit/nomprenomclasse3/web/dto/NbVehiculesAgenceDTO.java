package tn.esprit.nomprenomclasse3.web.dto;

/** Projection J8 : nombre de véhicules par agence. */
public record NbVehiculesAgenceDTO(
        String agenceNom,
        Long nbVehicules
) {
}
