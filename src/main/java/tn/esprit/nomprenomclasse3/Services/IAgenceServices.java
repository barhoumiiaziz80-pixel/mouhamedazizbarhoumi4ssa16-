package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.AgenceDTO;

import java.util.List;

public interface IAgenceServices {
    AgenceDTO addAgence(AgenceDTO dto);
    AgenceDTO updateAgence(Long id, AgenceDTO dto);
    void deleteAgence(Long id);
    AgenceDTO getAgence(Long id);
    List<AgenceDTO> findAll();

    // Atelier 8 : affectation / désaffectation Agence - Employe
    AgenceDTO affecterEmploye(Long agenceId, Long employeId);
    AgenceDTO desaffecterEmploye(Long agenceId, Long employeId);
}
