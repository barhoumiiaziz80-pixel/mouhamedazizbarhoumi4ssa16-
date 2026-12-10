package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Agence;
import tn.esprit.nomprenomclasse3.Domain.CategorieVehicule;
import tn.esprit.nomprenomclasse3.Domain.Equipement;
import tn.esprit.nomprenomclasse3.Domain.StatutVehicule;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.Repository.IAgenceRepository;
import tn.esprit.nomprenomclasse3.Repository.IEquipementRepository;
import tn.esprit.nomprenomclasse3.Repository.IVehiculeRepository;
import tn.esprit.nomprenomclasse3.Services.IVehiculeServices;
import tn.esprit.nomprenomclasse3.exception.BusinessRuleException;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeRequestDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResponseDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResumeDTO;
import tn.esprit.nomprenomclasse3.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServices implements IVehiculeServices {
    private final IVehiculeRepository iVehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    // ---------- Ateliers précédents ----------

    @Override
    @Transactional
    public VehiculeDTO addVehicule(VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toLegacyEntity(dto);
        vehicule.setIdVehicule(null);
        return vehiculeMapper.toLegacyDto(iVehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO updateVehicule(Long id, VehiculeDTO dto) {
        Vehicule vehicule = findVehicule(id);
        vehiculeMapper.updateEntity(dto, vehicule);
        return vehiculeMapper.toLegacyDto(vehicule);
    }

    @Override
    @Transactional
    public void deleteVehicule(Long id) {
        Vehicule vehicule = findVehicule(id);
        if (vehicule.getReservations() != null && !vehicule.getReservations().isEmpty()) {
            throw new BusinessRuleException("Le véhicule " + id + " a des réservations : suppression impossible");
        }
        if (vehicule.getMaintenances() != null && !vehicule.getMaintenances().isEmpty()) {
            throw new BusinessRuleException("Le véhicule " + id + " a des maintenances : suppression impossible");
        }
        for (Equipement equipement : List.copyOf(vehicule.getEquipements())) {
            vehicule.removeEquipement(equipement);
        }
        iVehiculeRepository.delete(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAll() {
        return vehiculeMapper.toLegacyDtoList(iVehiculeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO getVehicule(Long id) {
        return vehiculeMapper.toLegacyDto(findVehicule(id));
    }

    @Override
    @Transactional
    public VehiculeDTO assignToAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findVehicule(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
        vehicule.setAgence(agence);
        return vehiculeMapper.toLegacyDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeDTO unassigneToAgence(Long idVehicule) {
        Vehicule vehicule = findVehicule(idVehicule);
        if (vehicule.getAgence() == null) {
            throw new BusinessRuleException("Le véhicule " + idVehicule + " n'est affecté à aucune agence");
        }
        vehicule.setAgence(null);
        return vehiculeMapper.toLegacyDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeDTO affecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = findVehicule(vehiculeId);
        Equipement equipement = findEquipement(equipementId);
        if (vehicule.getEquipements().contains(equipement)) {
            throw new BusinessRuleException("L'équipement " + equipementId
                    + " est déjà affecté au véhicule " + vehiculeId);
        }
        vehicule.addEquipement(equipement);
        return vehiculeMapper.toLegacyDto(vehicule);
    }

    @Override
    @Transactional
    public VehiculeDTO desaffecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = findVehicule(vehiculeId);
        Equipement equipement = findEquipement(equipementId);
        if (!vehicule.getEquipements().contains(equipement)) {
            throw new BusinessRuleException("L'équipement " + equipementId
                    + " n'est pas affecté au véhicule " + vehiculeId);
        }
        vehicule.removeEquipement(equipement);
        return vehiculeMapper.toLegacyDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> afficherVehiculeCategorie(CategorieVehicule categorie) {
        return vehiculeMapper.toLegacyDtoList(iVehiculeRepository.findByCategorie(categorie));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> getVehiculeCategorie(CategorieVehicule categorie, BigDecimal min, BigDecimal max) {
        if (min == null || max == null) {
            throw new BusinessRuleException("Les paramètres min et max sont obligatoires");
        }
        if (min.compareTo(max) > 0) {
            throw new BusinessRuleException("Le tarif min (" + min + ") est supérieur au tarif max (" + max + ")");
        }
        return vehiculeMapper.toLegacyDtoList(
                iVehiculeRepository.findByCategorieAndTarifJournalierBetween(categorie, min, max));
    }

    // ---------- Atelier DTO / MapStruct ----------

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAllResume() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO getVehiculeDetail(Long id) {
        return vehiculeMapper.toDto(findVehicule(id));
    }

    @Override
    @Transactional
    public VehiculeResponseDTO createVehicule(VehiculeRequestDTO dto) {
        if (iVehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new BusinessRuleException("L'immatriculation " + dto.immatriculation() + " existe déjà");
        }
        Agence agence = agenceRepository.findById(dto.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.agenceId()));

        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        vehicule.setAgence(agence);
        return vehiculeMapper.toDto(iVehiculeRepository.save(vehicule));
    }

    // ---------- Keywords K1 à K10 ----------

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> rechercherParMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> rechercherParCategorieEtStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> rechercherParTarifEntre(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(
                iVehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> rechercherParModele(String modele) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByModeleContainingIgnoreCase(modele));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> rechercherParCategories(List<CategorieVehicule> categories) {
        if (categories == null || categories.isEmpty()) {
            return List.of();
        }
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean immatriculationExiste(String immatriculation) {
        return iVehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    @Transactional(readOnly = true)
    public long compterParStatut(StatutVehicule statut) {
        return iVehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> top3TarifAsc() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesParAgence(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByAgence_IdAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesSansAgence() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByAgenceIsNull());
    }

    // ---------- Jointures JPQL J1 à J8 ----------

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesParVille(String ville) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findVehiculesParVilleAgence(ville));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesParEquipement(String libelle) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findVehiculesParEquipement(libelle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesAvecAuMoinsNEquipements(long n) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findVehiculesAvecAuMoinsNEquipements(n));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesReservesParClient(Long clientId) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findVehiculesReservesParClient(clientId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesJamaisReserves() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findVehiculesJamaisReserves());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> vehiculesEnMaintenance(LocalDate date) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findVehiculesEnMaintenance(date));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO vehiculeAvecJointures(Long id) {
        Vehicule vehicule = iVehiculeRepository.findByIdAvecEquipements(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NbVehiculesAgenceDTO> nombreVehiculesParAgence() {
        return iVehiculeRepository.countVehiculesParAgence();
    }

    private Vehicule findVehicule(Long id) {
        return iVehiculeRepository.findByIdAvecEquipements(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Equipement findEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
