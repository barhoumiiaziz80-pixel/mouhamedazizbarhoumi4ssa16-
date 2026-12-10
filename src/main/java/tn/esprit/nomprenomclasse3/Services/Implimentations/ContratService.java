package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Contrat;
import tn.esprit.nomprenomclasse3.Domain.Paiement;
import tn.esprit.nomprenomclasse3.Domain.Reservation;
import tn.esprit.nomprenomclasse3.Repository.IContratRepository;
import tn.esprit.nomprenomclasse3.Repository.IReservationRepository;
import tn.esprit.nomprenomclasse3.Services.IContratService;
import tn.esprit.nomprenomclasse3.exception.BusinessRuleException;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.ContratDTO;
import tn.esprit.nomprenomclasse3.web.dto.PaiementDTO;
import tn.esprit.nomprenomclasse3.web.mapper.ContratMapper;
import tn.esprit.nomprenomclasse3.web.mapper.PaiementMapper;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratService implements IContratService {
    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional
    public ContratDTO creerContrat(Long reservationId, ContratDTO dto) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        if (reservation.getContrat() != null) {
            throw new BusinessRuleException("La réservation " + reservationId
                    + " a déjà un contrat (" + reservation.getContrat().getIdContrat() + ")");
        }

        Contrat contrat = contratMapper.toEntity(dto); // paiements ignorés par le mapper
        contrat.setIdContrat(0);                       // toujours une création
        contrat.setReservation(reservation);
        contrat.setClient(reservation.getClient());
        reservation.setContrat(contrat);
        Contrat saved = contratRepository.save(contrat); // INSERT contrat

        // Si un paiement est invalide au milieu, toute la transaction est annulée (scénario 9)
        List<PaiementDTO> paiementsRecus = dto.getPaiements() == null ? List.of() : dto.getPaiements();
        for (PaiementDTO p : paiementsRecus) {
            Paiement paiement = paiementMapper.toEntity(p);
            paiement.setIdPaiement(null);
            verifierPaiement(paiement);
            saved.addPaiement(paiement);                  // INSERT paiement en cascade
        }
        contratRepository.flush();                        // pour avoir les id des paiements dans la réponse
        return contratMapper.toDto(saved);
    }

    @Override
    @Transactional
    public ContratDTO updateContrat(Long contratId, ContratDTO dto) {
        Contrat contrat = findContrat(contratId);
        contratMapper.updateEntity(dto, contrat); // réservation, client et paiements inchangés
        return contratMapper.toDto(contrat);
    }

    @Override
    @Transactional
    public ContratDTO ajouterPaiement(Long contratId, PaiementDTO dto) {
        Contrat contrat = findContrat(contratId);
        Paiement paiement = paiementMapper.toEntity(dto);
        paiement.setIdPaiement(null);
        verifierPaiement(paiement);
        contrat.addPaiement(paiement);
        contratRepository.flush();                        // INSERT maintenant : id du paiement disponible
        return contratMapper.toDto(contrat);
    }

    @Override
    @Transactional
    public ContratDTO retirerPaiement(Long contratId, Long paiementId) {
        Contrat contrat = findContrat(contratId);
        Paiement paiement = contrat.getPaiements().stream()
                .filter(p -> paiementId.equals(p.getIdPaiement()))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("Le paiement " + paiementId
                        + " n'appartient pas au contrat " + contratId));
        contrat.removePaiement(paiement);   // orphanRemoval : DELETE paiement au commit
        return contratMapper.toDto(contrat);
    }

    @Override
    @Transactional
    public void supprimerContrat(Long contratId) {
        Contrat contrat = findContrat(contratId);
        if (contrat.getReservation() != null) {
            contrat.getReservation().setContrat(null);
        }
        contratRepository.delete(contrat);  // cascade : DELETE des paiements puis du contrat
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO getContrat(Long contratId) {
        return contratMapper.toDto(findContrat(contratId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {
        return contratMapper.toDtoList(contratRepository.findAll());
    }

    private Contrat findContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private void verifierPaiement(Paiement paiement) {
        if (paiement.getMontant() == null || paiement.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Montant de paiement invalide : " + paiement.getMontant());
        }
    }
}
