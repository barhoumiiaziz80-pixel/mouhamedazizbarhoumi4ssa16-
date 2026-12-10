package tn.esprit.nomprenomclasse3.web.dto;

/** Vue résumée d'un véhicule pour les listes et les recherches. */
public record VehiculeResumeDTO(
        Long id,
        String immatriculation,
        String marque,
        String modele
) {
}
