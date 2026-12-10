package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Services.IClientService;
import tn.esprit.nomprenomclasse3.web.dto.ClientDTO;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("client")
@Tag(name = "Client")
public class ClientRestController {
    private final IClientService clientService;

    @PostMapping("add")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un client")
    public ClientDTO add(@Valid @RequestBody ClientDTO dto) {
        return clientService.addClient(dto);
    }

    @GetMapping
    @Operation(summary = "Lister")
    public List<ClientDTO> findAll() {
        return clientService.findAll();
    }

    @GetMapping("get/{id}")
    @Operation(summary = "Lire par identifiant")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public ClientDTO get(@PathVariable Long id) {
        return clientService.getClient(id);
    }

    @PutMapping("update/{id}")
    @Operation(summary = "Modifier (seuls les champs envoyés sont modifiés)")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    public ClientDTO update(@PathVariable Long id, @RequestBody ClientDTO dto) {
        return clientService.updateClient(id, dto);
    }

    @DeleteMapping("delete/{id}")
    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "404", description = "Introuvable")
    @ApiResponse(responseCode = "409", description = "Le client a des réservations ou des contrats")
    public void delete(@PathVariable Long id) {
        clientService.deleteClient(id);
    }
}
