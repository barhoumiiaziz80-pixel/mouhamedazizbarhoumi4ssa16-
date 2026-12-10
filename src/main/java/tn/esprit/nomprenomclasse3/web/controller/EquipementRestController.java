package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Services.IEquipementService;
import tn.esprit.nomprenomclasse3.web.dto.EquipementDTO;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("equipement")
@Tag(name = "Equipement")
public class EquipementRestController {
    private final IEquipementService equipementService;

    @PostMapping("add")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un équipement")
    public EquipementDTO add(@Valid @RequestBody EquipementDTO dto) {
        return equipementService.addEquipement(dto);
    }

    @GetMapping
    @Operation(summary = "Lister")
    public List<EquipementDTO> findAll() {
        return equipementService.findAll();
    }

    @GetMapping("get/{id}")
    @Operation(summary = "Lire par identifiant")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public EquipementDTO get(@PathVariable Long id) {
        return equipementService.getEquipement(id);
    }

    @PutMapping("update/{id}")
    @Operation(summary = "Modifier (seuls les champs envoyés sont modifiés)")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public EquipementDTO update(@PathVariable Long id, @RequestBody EquipementDTO dto) {
        return equipementService.updateEquipement(id, dto);
    }

    @DeleteMapping("delete/{id}")
    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public void delete(@PathVariable Long id) {
        equipementService.deleteEquipement(id);
    }
}
