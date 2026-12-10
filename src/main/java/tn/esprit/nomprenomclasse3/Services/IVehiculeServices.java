package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.Domain.CategorieVehicule;
import tn.esprit.nomprenomclasse3.Domain.StatutVehicule;
import tn.esprit.nomprenomclasse3.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeRequestDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResponseDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeServices {

    // ---------- Ateliers précédents ----------

    VehiculeDTO addVehicule(VehiculeDTO dto);
    VehiculeDTO updateVehicule(Long id, VehiculeDTO dto);
    void deleteVehicule(Long id);
    VehiculeDTO getVehicule(Long id);
    List<VehiculeDTO> findAll();
    VehiculeDTO assignToAgence(Long idVehicule, Long idAgence);
    VehiculeDTO unassigneToAgence(Long idVehicule);
    VehiculeDTO affecterEquipement(Long vehiculeId, Long equipementId);
    VehiculeDTO desaffecterEquipement(Long vehiculeId, Long equipementId);
    List<VehiculeDTO> afficherVehiculeCategorie(CategorieVehicule categorie);
    List<VehiculeDTO> getVehiculeCategorie(CategorieVehicule categorie, BigDecimal min, BigDecimal max);

    // ---------- Atelier DTO / MapStruct ----------

    List<VehiculeResumeDTO> findAllResume();
    VehiculeResponseDTO getVehiculeDetail(Long id);
    VehiculeResponseDTO createVehicule(VehiculeRequestDTO dto);

    // ---------- Keywords K1 à K10 ----------

    List<VehiculeResumeDTO> rechercherParMarque(String marque);
    List<VehiculeResumeDTO> rechercherParCategorieEtStatut(CategorieVehicule categorie, StatutVehicule statut);
    List<VehiculeResumeDTO> rechercherParTarifEntre(BigDecimal min, BigDecimal max);
    List<VehiculeResumeDTO> rechercherParModele(String modele);
    List<VehiculeResumeDTO> rechercherParCategories(List<CategorieVehicule> categories);
    boolean immatriculationExiste(String immatriculation);
    long compterParStatut(StatutVehicule statut);
    List<VehiculeResumeDTO> top3TarifAsc();
    List<VehiculeResumeDTO> vehiculesParAgence(Long agenceId);
    List<VehiculeResumeDTO> vehiculesSansAgence();

    // ---------- Jointures JPQL J1 à J8 ----------

    List<VehiculeResumeDTO> vehiculesParVille(String ville);
    List<VehiculeResumeDTO> vehiculesParEquipement(String libelle);
    List<VehiculeResumeDTO> vehiculesAvecAuMoinsNEquipements(long n);
    List<VehiculeResumeDTO> vehiculesReservesParClient(Long clientId);
    List<VehiculeResumeDTO> vehiculesJamaisReserves();
    List<VehiculeResumeDTO> vehiculesEnMaintenance(LocalDate date);
    VehiculeResponseDTO vehiculeAvecJointures(Long id);
    List<NbVehiculesAgenceDTO> nombreVehiculesParAgence();
}
