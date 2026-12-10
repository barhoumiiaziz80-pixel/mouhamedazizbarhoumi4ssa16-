package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.ReservationDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    ReservationDTO creerReservation(Long clientId, Long vehiculeId, ReservationDTO dto);
    ReservationDTO updateReservation(Long id, ReservationDTO dto);
    void deleteReservation(Long id);
    ReservationDTO getReservation(Long id);
    List<ReservationDTO> findAll();
    List<ReservationDTO> getReservationsAvantDate(LocalDate date);
}
