package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.MaintenanceDTO;

import java.util.List;

public interface IMaintenanceService {
    MaintenanceDTO addMaintenance(MaintenanceDTO dto);
    MaintenanceDTO updateMaintenance(Long id, MaintenanceDTO dto);
    void deleteMaintenance(Long id);
    MaintenanceDTO getMaintenance(Long id);
    List<MaintenanceDTO> findAll();
}
