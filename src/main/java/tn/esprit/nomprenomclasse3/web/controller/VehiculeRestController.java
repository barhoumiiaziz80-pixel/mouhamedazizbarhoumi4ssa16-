package tn.esprit.nomprenomclasse3.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.Services.IVehiculeServices;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("vehicule")
public class VehiculeRestController {

    private final IVehiculeServices iVehiculeServices;

    @PostMapping("add")
    String createVehicule(@RequestBody String body) {
        log.info("BODY = {}", body);
        return body;
    }

    @GetMapping("get/{id}")
    Vehicule afficherVehicule(@PathVariable Long id) {
        return iVehiculeServices.getVehicule(id);
    }
}