package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Services.IMaintenanceService;
import tn.esprit.nomprenomclasse3.web.dto.MaintenanceDTO;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("maintenance")
@Tag(name = "Maintenance")
public class MaintenanceRestController {
    private final IMaintenanceService maintenanceService;

    @PostMapping("add")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une maintenance (idVehicule dans le corps)")
    public MaintenanceDTO add(@Valid @RequestBody MaintenanceDTO dto) {
        return maintenanceService.addMaintenance(dto);
    }

    @GetMapping
    @Operation(summary = "Lister")
    public List<MaintenanceDTO> findAll() {
        return maintenanceService.findAll();
    }

    @GetMapping("get/{id}")
    @Operation(summary = "Lire par identifiant")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public MaintenanceDTO get(@PathVariable Long id) {
        return maintenanceService.getMaintenance(id);
    }

    @PutMapping("update/{id}")
    @Operation(summary = "Modifier (seuls les champs envoyés sont modifiés)")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public MaintenanceDTO update(@PathVariable Long id, @RequestBody MaintenanceDTO dto) {
        return maintenanceService.updateMaintenance(id, dto);
    }

    @DeleteMapping("delete/{id}")
    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public void delete(@PathVariable Long id) {
        maintenanceService.deleteMaintenance(id);
    }
}
