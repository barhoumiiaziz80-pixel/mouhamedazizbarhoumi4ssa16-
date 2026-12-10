package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Services.IAgenceServices;
import tn.esprit.nomprenomclasse3.web.dto.AgenceDTO;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("agence")
@Tag(name = "Agence")
public class AgenceRestController {
    private final IAgenceServices agenceServices;

    @PostMapping("add")
    @Operation(summary = "Créer une agence")
    public AgenceDTO createAgence(@Valid @RequestBody AgenceDTO agence) {
        return agenceServices.addAgence(agence);
    }

    @GetMapping
    @Operation(summary = "Lister les agences et leurs employés")
    public List<AgenceDTO> findAllAgences() {
        return agenceServices.findAll();
    }

    @GetMapping("get/{id}")
    @Operation(summary = "Lire une agence")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    public AgenceDTO getAgence(@PathVariable Long id) {
        return agenceServices.getAgence(id);
    }

    @PutMapping("update/{id}")
    @Operation(summary = "Modifier une agence (seuls les champs envoyés sont modifiés)")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    public AgenceDTO updateAgence(@PathVariable Long id, @RequestBody AgenceDTO agence) {
        return agenceServices.updateAgence(id, agence);
    }

    @DeleteMapping("delete/{id}")
    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @ApiResponse(responseCode = "409", description = "L'agence a encore des employés")
    public void deleteAgence(@PathVariable Long id) {
        agenceServices.deleteAgence(id);
    }

    // ---------- Atelier 8 : Agence - Employe ----------

    @PostMapping("{agenceId}/employes/{employeId}")
    @Operation(summary = "Affecter un employé à une agence")
    @ApiResponse(responseCode = "200", description = "Employé affecté")
    @ApiResponse(responseCode = "404", description = "Agence ou employé introuvable")
    @ApiResponse(responseCode = "409", description = "Employé déjà affecté")
    public AgenceDTO affecterEmploye(@PathVariable Long agenceId, @PathVariable Long employeId) {
        return agenceServices.affecterEmploye(agenceId, employeId);
    }

    @DeleteMapping("{agenceId}/employes/{employeId}")
    @Operation(summary = "Désaffecter un employé (il n'est pas supprimé)")
    @ApiResponse(responseCode = "200", description = "Employé désaffecté")
    @ApiResponse(responseCode = "404", description = "Agence ou employé introuvable")
    @ApiResponse(responseCode = "409", description = "Employé non affecté à cette agence")
    public AgenceDTO desaffecterEmploye(@PathVariable Long agenceId, @PathVariable Long employeId) {
        return agenceServices.desaffecterEmploye(agenceId, employeId);
    }
}
