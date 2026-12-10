package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Client;
import tn.esprit.nomprenomclasse3.Domain.Reservation;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.Repository.IClientRepository;
import tn.esprit.nomprenomclasse3.Repository.IReservationRepository;
import tn.esprit.nomprenomclasse3.Repository.IVehiculeRepository;
import tn.esprit.nomprenomclasse3.Services.IReservationService;
import tn.esprit.nomprenomclasse3.exception.BusinessRuleException;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.ReservationDTO;
import tn.esprit.nomprenomclasse3.web.mapper.ReservationMapper;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService implements IReservationService {
    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional
    public ReservationDTO creerReservation(Long clientId, Long vehiculeId, ReservationDTO dto) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));
        Reservation reservation = reservationMapper.toEntity(dto);
        reservation.setIdReservation(0);          // toujours une création
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        return reservationMapper.toDto(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationDTO updateReservation(Long id, ReservationDTO dto) {
        Reservation reservation = findReservation(id);
        reservationMapper.updateEntity(dto, reservation); // client et véhicule inchangés
        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional
    public void deleteReservation(Long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getContrat() != null) {
            throw new BusinessRuleException("La réservation " + id + " a un contrat ("
                    + reservation.getContrat().getIdContrat() + ") : supprimez d'abord le contrat");
        }
        reservationRepository.delete(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDTO getReservation(Long id) {
        return reservationMapper.toDto(findReservation(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> findAll() {
        return reservationMapper.toDtoList(reservationRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getReservationsAvantDate(LocalDate date) {
        return reservationMapper.toDtoList(reservationRepository.findByDateDebutBefore(date));
    }

    private Reservation findReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
}
