package tn.esprit.nomprenomclasse3.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.nomprenomclasse3.Domain.CategorieVehicule;
import tn.esprit.nomprenomclasse3.Domain.StatutVehicule;
import tn.esprit.nomprenomclasse3.Services.IVehiculeServices;
import tn.esprit.nomprenomclasse3.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeRequestDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResponseDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Vehicule")
public class VehiculeRestController {

    private final IVehiculeServices iVehiculeServices;

    // ---------- Atelier DTO : endpoints /vehicules ----------

    @GetMapping("vehicules")
    @Operation(operationId = "D1_listerVehicules", summary = "Lister les véhicules (DTO résumé)")
    public List<VehiculeResumeDTO> listerVehicules() {
        return iVehiculeServices.findAllResume();
    }

    @GetMapping("vehicules/{id}")
    @Operation(operationId = "D2_vehiculeDetail", summary = "Lire un véhicule (DTO détaillé : agence + équipements)")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    public VehiculeResponseDTO vehiculeDetail(@PathVariable Long id) {
        return iVehiculeServices.getVehiculeDetail(id);
    }

    @PostMapping("vehicules")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "D4_creerVehicule", summary = "Créer un véhicule (statut DISPONIBLE)")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @ApiResponse(responseCode = "409", description = "Immatriculation déjà existante")
    public VehiculeResponseDTO creerVehicule(@Valid @RequestBody VehiculeRequestDTO dto) {
        return iVehiculeServices.createVehicule(dto);
    }

    // ---------- Keywords K1 à K10 ----------

    @GetMapping("vehicules/marque/{marque}")
    @Operation(operationId = "K01_findByMarque", summary = "K1 - findByMarque")
    public List<VehiculeResumeDTO> k1(@PathVariable String marque) {
        return iVehiculeServices.rechercherParMarque(marque);
    }

    @GetMapping("vehicules/categorie/{categorie}/statut/{statut}")
    @Operation(operationId = "K02_findByCategorieAndStatut", summary = "K2 - findByCategorieAndStatut")
    public List<VehiculeResumeDTO> k2(@PathVariable CategorieVehicule categorie,
                                      @PathVariable StatutVehicule statut) {
        return iVehiculeServices.rechercherParCategorieEtStatut(categorie, statut);
    }

    @GetMapping("vehicules/tarif-between/{min}/{max}")
    @Operation(operationId = "K03_findByTarifJournalierBetween", summary = "K3 - tarif entre min et max, tri croissant")
    public List<VehiculeResumeDTO> k3(@PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return iVehiculeServices.rechercherParTarifEntre(min, max);
    }

    @GetMapping("vehicules/modele/{modele}")
    @Operation(operationId = "K04_findByModeleContaining", summary = "K4 - findByModeleContainingIgnoreCase")
    public List<VehiculeResumeDTO> k4(@PathVariable String modele) {
        return iVehiculeServices.rechercherParModele(modele);
    }

    @GetMapping("vehicules/categories/{categories}")
    @Operation(operationId = "K05_findByCategorieIn", summary = "K5 - findByCategorieIn (catégories séparées par des virgules)")
    public List<VehiculeResumeDTO> k5(@PathVariable List<CategorieVehicule> categories) {
        return iVehiculeServices.rechercherParCategories(categories);
    }

    @GetMapping("vehicules/exists/{immatriculation}")
    @Operation(operationId = "K06_existsByImmatriculation", summary = "K6 - existsByImmatriculation")
    public boolean k6(@PathVariable String immatriculation) {
        return iVehiculeServices.immatriculationExiste(immatriculation);
    }

    @GetMapping("vehicules/count/{statut}")
    @Operation(operationId = "K07_countByStatut", summary = "K7 - countByStatut")
    public long k7(@PathVariable StatutVehicule statut) {
        return iVehiculeServices.compterParStatut(statut);
    }

    @GetMapping("vehicules/top3")
    @Operation(operationId = "K08_findTop3TarifAsc", summary = "K8 - findTop3ByOrderByTarifJournalierAsc")
    public List<VehiculeResumeDTO> k8() {
        return iVehiculeServices.top3TarifAsc();
    }

    @GetMapping("vehicules/agence/{agenceId}")
    @Operation(operationId = "K09_findByAgenceId", summary = "K9 - findByAgence_Id")
    public List<VehiculeResumeDTO> k9(@PathVariable Long agenceId) {
        return iVehiculeServices.vehiculesParAgence(agenceId);
    }

    @GetMapping("vehicules/sans-agence")
    @Operation(operationId = "K10_findByAgenceIsNull", summary = "K10 - findByAgenceIsNull")
    public List<VehiculeResumeDTO> k10() {
        return iVehiculeServices.vehiculesSansAgence();
    }

    // ---------- Jointures JPQL J1 à J8 ----------

    @GetMapping("vehicules/jpql/ville/{ville}")
    @Operation(operationId = "J01_vehiculesParVille", summary = "J1 - véhicules des agences d'une ville")
    public List<VehiculeResumeDTO> j1(@PathVariable String ville) {
        return iVehiculeServices.vehiculesParVille(ville);
    }

    @GetMapping("vehicules/jpql/equipement/{libelle}")
    @Operation(operationId = "J02_vehiculesParEquipement", summary = "J2 - véhicules possédant un équipement")
    public List<VehiculeResumeDTO> j2(@PathVariable String libelle) {
        return iVehiculeServices.vehiculesParEquipement(libelle);
    }

    @GetMapping("vehicules/jpql/min-equipements/{n}")
    @Operation(operationId = "J03_auMoinsNEquipements", summary = "J3 - véhicules avec au moins N équipements (GROUP BY/HAVING)")
    public List<VehiculeResumeDTO> j3(@PathVariable long n) {
        return iVehiculeServices.vehiculesAvecAuMoinsNEquipements(n);
    }

    @GetMapping("vehicules/jpql/client/{clientId}")
    @Operation(operationId = "J04_reservesParClient", summary = "J4 - véhicules réservés par un client")
    public List<VehiculeResumeDTO> j4(@PathVariable Long clientId) {
        return iVehiculeServices.vehiculesReservesParClient(clientId);
    }

    @GetMapping("vehicules/jpql/jamais-reserves")
    @Operation(operationId = "J05_jamaisReserves", summary = "J5 - véhicules jamais réservés (LEFT JOIN)")
    public List<VehiculeResumeDTO> j5() {
        return iVehiculeServices.vehiculesJamaisReserves();
    }

    @GetMapping("vehicules/jpql/maintenance/{date}")
    @Operation(operationId = "J06_enMaintenance", summary = "J6 - véhicules en maintenance à une date (AAAA-MM-JJ)")
    public List<VehiculeResumeDTO> j6(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return iVehiculeServices.vehiculesEnMaintenance(date);
    }

    @GetMapping("vehicules/jpql/join-fetch/{id}")
    @Operation(operationId = "J07_joinFetch", summary = "J7 - véhicule avec agence et équipements (JOIN FETCH)")
    @ApiResponse(responseCode = "200", description = "Véhicule avec agence et équipements")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    public VehiculeResponseDTO j7(@PathVariable Long id) {
        return iVehiculeServices.vehiculeAvecJointures(id);
    }

    @GetMapping("vehicules/jpql/par-agence")
    @Operation(operationId = "J08_nombreParAgence", summary = "J8 - nombre de véhicules par agence (agences vides incluses)")
    public List<NbVehiculesAgenceDTO> j8() {
        return iVehiculeServices.nombreVehiculesParAgence();
    }

    // ---------- Endpoints historiques (ateliers précédents) ----------

    @PostMapping("vehicule/add")
    @Operation(operationId = "legacy_creerVehicule", summary = "Créer un véhicule (ancien format)")
    public VehiculeDTO createVehicule(@Valid @RequestBody VehiculeDTO vehicule) {
        return iVehiculeServices.addVehicule(vehicule);
    }

    @GetMapping("vehicule/get/{id}")
    @Operation(operationId = "legacy_lireVehicule", summary = "Lire un véhicule (ancien format)")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    public VehiculeDTO afficherVehicule(@PathVariable Long id) {
        return iVehiculeServices.getVehicule(id);
    }

    @PutMapping("vehicule/update/{id}")
    @Operation(operationId = "legacy_modifierVehicule", summary = "Modifier un véhicule (agence et équipements conservés)")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    public VehiculeDTO updateVehicule(@PathVariable Long id, @RequestBody VehiculeDTO vehicule) {
        return iVehiculeServices.updateVehicule(id, vehicule);
    }

    @DeleteMapping("vehicule/delete/{id}")
    @Operation(operationId = "legacy_supprimerVehicule", summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @ApiResponse(responseCode = "409", description = "Le véhicule a des réservations ou des maintenances")
    public void deleteVehicule(@PathVariable Long id) {
        iVehiculeServices.deleteVehicule(id);
    }

    @GetMapping("vehicule")
    @Operation(operationId = "legacy_listerVehicules", summary = "Lister les véhicules (ancien format)")
    public List<VehiculeDTO> afficherVehicules() {
        return iVehiculeServices.findAll();
    }

    @PutMapping("vehicule/{idVehicule}/agence/{idAgence}")
    @Operation(operationId = "legacy_affecterAgence", summary = "Affecter un véhicule à une agence")
    public VehiculeDTO assignToAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return iVehiculeServices.assignToAgence(idVehicule, idAgence);
    }

    @DeleteMapping("vehicule/{idVehicule}/agence")
    @Operation(operationId = "legacy_retirerAgence", summary = "Retirer le véhicule de son agence")
    public VehiculeDTO unassigneToAgence(@PathVariable Long idVehicule) {
        return iVehiculeServices.unassigneToAgence(idVehicule);
    }

    @PostMapping("vehicule/{idVehicule}/equipements/{idEquipement}")
    @Operation(operationId = "legacy_affecterEquipement", summary = "Affecter un équipement à un véhicule")
    @ApiResponse(responseCode = "200", description = "Équipement affecté")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    @ApiResponse(responseCode = "409", description = "Équipement déjà affecté")
    public VehiculeDTO affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return iVehiculeServices.affecterEquipement(idVehicule, idEquipement);
    }

    @DeleteMapping("vehicule/{idVehicule}/equipements/{idEquipement}")
    @Operation(operationId = "legacy_desaffecterEquipement", summary = "Retirer un équipement d'un véhicule (l'équipement est conservé)")
    @ApiResponse(responseCode = "200", description = "Équipement retiré")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    @ApiResponse(responseCode = "409", description = "Équipement non affecté à ce véhicule")
    public VehiculeDTO desaffecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return iVehiculeServices.desaffecterEquipement(idVehicule, idEquipement);
    }

    @GetMapping("vehicule/Listbycategorie/{categorie}")
    @Operation(operationId = "legacy_listByCategorie", summary = "Lister les véhicules d'une catégorie (ECONOMIQUE, SUV, LUXE)")
    public List<VehiculeDTO> afficherVehiculeParCategorie(@PathVariable CategorieVehicule categorie) {
        return iVehiculeServices.afficherVehiculeCategorie(categorie);
    }

    @GetMapping("vehicule/tarif/{categorie}/{min}/{max}")
    @Operation(operationId = "legacy_tarifCategorie", summary = "Véhicules d'une catégorie dont le tarif journalier est entre min et max")
    @ApiResponse(responseCode = "409", description = "min supérieur à max")
    public List<VehiculeDTO> afficherVehiculeParCategorieEtTarif(@PathVariable CategorieVehicule categorie,
                                                                 @PathVariable BigDecimal min,
                                                                 @PathVariable BigDecimal max) {
        return iVehiculeServices.getVehiculeCategorie(categorie, min, max);
    }
}
