package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.EquipementDTO;

import java.util.List;

public interface IEquipementService {
    EquipementDTO addEquipement(EquipementDTO dto);
    EquipementDTO updateEquipement(Long id, EquipementDTO dto);
    void deleteEquipement(Long id);
    EquipementDTO getEquipement(Long id);
    List<EquipementDTO> findAll();
}
