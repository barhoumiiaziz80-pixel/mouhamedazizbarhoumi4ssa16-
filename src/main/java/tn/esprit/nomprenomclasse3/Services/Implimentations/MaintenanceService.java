package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Maintenance;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.Repository.IMaintenanceRepository;
import tn.esprit.nomprenomclasse3.Repository.IVehiculeRepository;
import tn.esprit.nomprenomclasse3.Services.IMaintenanceService;
import tn.esprit.nomprenomclasse3.exception.BusinessRuleException;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.MaintenanceDTO;
import tn.esprit.nomprenomclasse3.web.mapper.MaintenanceMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceService implements IMaintenanceService {
    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    @Transactional
    public MaintenanceDTO addMaintenance(MaintenanceDTO dto) {
        verifierDates(dto);
        Maintenance maintenance = maintenanceMapper.toEntity(dto);
        maintenance.setIdMaintenance(0);          // toujours une création
        if (dto.getIdVehicule() != null) {
            maintenance.setVehicule(findVehicule(dto.getIdVehicule()));
        }
        return maintenanceMapper.toDto(maintenanceRepository.save(maintenance));
    }

    @Override
    @Transactional
    public MaintenanceDTO updateMaintenance(Long id, MaintenanceDTO dto) {
        verifierDates(dto);
        Maintenance maintenance = findMaintenance(id);
        maintenanceMapper.updateEntity(dto, maintenance);
        if (dto.getIdVehicule() != null) {
            maintenance.setVehicule(findVehicule(dto.getIdVehicule()));
        }
        return maintenanceMapper.toDto(maintenance);
    }

    @Override
    @Transactional
    public void deleteMaintenance(Long id) {
        maintenanceRepository.delete(findMaintenance(id));
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceDTO getMaintenance(Long id) {
        return maintenanceMapper.toDto(findMaintenance(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceDTO> findAll() {
        return maintenanceMapper.toDtoList(maintenanceRepository.findAll());
    }

    private void verifierDates(MaintenanceDTO dto) {
        if (dto.getDateDebut() != null && dto.getDateFin() != null
                && dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new BusinessRuleException("La date de fin est avant la date de début");
        }
    }

    private Maintenance findMaintenance(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }

    private Vehicule findVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }
}
