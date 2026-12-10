package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.PaiementDTO;

import java.util.List;

public interface IPaiementService {
    // Les paiements se créent / suppriment via le contrat (composition) : lecture seule ici
    PaiementDTO getPaiement(Long id);
    List<PaiementDTO> findAll();
}
