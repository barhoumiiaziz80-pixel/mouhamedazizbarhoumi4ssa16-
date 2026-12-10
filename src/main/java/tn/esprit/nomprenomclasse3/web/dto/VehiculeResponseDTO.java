package tn.esprit.nomprenomclasse3.web.dto;

import tn.esprit.nomprenomclasse3.Domain.CategorieVehicule;
import tn.esprit.nomprenomclasse3.Domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.List;

/** Véhicule détaillé exposé par l'API : agence aplatie et libellés des équipements. */
public record VehiculeResponseDTO(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        CategorieVehicule categorie,
        BigDecimal tarifJournalier,
        StatutVehicule statut,
        String nomAgence,
        List<String> libellesEquipements
) {
}
