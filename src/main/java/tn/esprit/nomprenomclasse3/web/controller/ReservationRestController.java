package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Services.IReservationService;
import tn.esprit.nomprenomclasse3.web.dto.ReservationDTO;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("reservations")
@Tag(name = "Reservation")
public class ReservationRestController {
    private final IReservationService reservationService;

    @PostMapping("client/{clientId}/vehicule/{vehiculeId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une réservation pour un client et un véhicule donnés")
    @ApiResponse(responseCode = "201", description = "Réservation créée")
    @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable")
    public ReservationDTO creer(@PathVariable Long clientId, @PathVariable Long vehiculeId,
                                @Valid @RequestBody ReservationDTO reservation) {
        return reservationService.creerReservation(clientId, vehiculeId, reservation);
    }

    @GetMapping
    @Operation(summary = "Lister les réservations")
    public List<ReservationDTO> findAll() {
        return reservationService.findAll();
    }

    @GetMapping("getDate/{date}")
    @Operation(summary = "Réservations qui commencent avant une date (format AAAA-MM-JJ)")
    @ApiResponse(responseCode = "400", description = "Format de date invalide")
    public List<ReservationDTO> getAvantDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.getReservationsAvantDate(date);
    }

    @GetMapping("{id}")
    @Operation(summary = "Lire une réservation")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    public ReservationDTO get(@PathVariable Long id) {
        return reservationService.getReservation(id);
    }

    @PutMapping("{id}")
    @Operation(summary = "Modifier dates / statut d'une réservation")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    public ReservationDTO update(@PathVariable Long id, @RequestBody ReservationDTO reservation) {
        return reservationService.updateReservation(id, reservation);
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Supprimer une réservation")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @ApiResponse(responseCode = "409", description = "La réservation a un contrat")
    public void delete(@PathVariable Long id) {
        reservationService.deleteReservation(id);
    }
}
