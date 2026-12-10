package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.ContratDTO;
import tn.esprit.nomprenomclasse3.web.dto.PaiementDTO;

import java.util.List;

public interface IContratService {
    // Reservation - Contrat (OneToOne) + Contrat - Paiement (composition)
    ContratDTO creerContrat(Long reservationId, ContratDTO dto);
    ContratDTO updateContrat(Long contratId, ContratDTO dto);
    ContratDTO ajouterPaiement(Long contratId, PaiementDTO paiement);
    ContratDTO retirerPaiement(Long contratId, Long paiementId);
    void supprimerContrat(Long contratId);
    ContratDTO getContrat(Long contratId);
    List<ContratDTO> findAll();
}
