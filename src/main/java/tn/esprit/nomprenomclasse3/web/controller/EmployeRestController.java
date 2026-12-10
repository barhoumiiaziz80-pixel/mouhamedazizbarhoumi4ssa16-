package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Services.IEmployeService;
import tn.esprit.nomprenomclasse3.web.dto.EmployeDTO;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("employe")
@Tag(name = "Employe")
public class EmployeRestController {
    private final IEmployeService employeService;

    @PostMapping("add")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un employé")
    public EmployeDTO add(@Valid @RequestBody EmployeDTO dto) {
        return employeService.addEmploye(dto);
    }

    @GetMapping
    @Operation(summary = "Lister")
    public List<EmployeDTO> findAll() {
        return employeService.findAll();
    }

    @GetMapping("get/{id}")
    @Operation(summary = "Lire par identifiant")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public EmployeDTO get(@PathVariable Long id) {
        return employeService.getEmploye(id);
    }

    @PutMapping("update/{id}")
    @Operation(summary = "Modifier (seuls les champs envoyés sont modifiés)")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public EmployeDTO update(@PathVariable Long id, @RequestBody EmployeDTO dto) {
        return employeService.updateEmploye(id, dto);
    }

    @DeleteMapping("delete/{id}")
    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public void delete(@PathVariable Long id) {
        employeService.deleteEmploye(id);
    }
}
