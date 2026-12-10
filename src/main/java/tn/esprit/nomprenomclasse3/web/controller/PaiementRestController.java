package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Services.IPaiementService;
import tn.esprit.nomprenomclasse3.web.dto.PaiementDTO;

import java.util.List;

/** Lecture seule : ajout / suppression via /contrats/{id}/paiements (composition) */
@RestController
@RequiredArgsConstructor
@RequestMapping("paiements")
@Tag(name = "Contrat & Paiements")
public class PaiementRestController {
    private final IPaiementService paiementService;

    @GetMapping
    @Operation(summary = "Lister tous les paiements")
    public List<PaiementDTO> findAll() {
        return paiementService.findAll();
    }

    @GetMapping("{id}")
    @Operation(summary = "Lire un paiement")
    @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    public PaiementDTO get(@PathVariable Long id) {
        return paiementService.getPaiement(id);
    }
}
