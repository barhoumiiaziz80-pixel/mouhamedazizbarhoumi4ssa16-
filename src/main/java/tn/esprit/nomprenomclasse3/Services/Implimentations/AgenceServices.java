package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Agence;
import tn.esprit.nomprenomclasse3.Domain.Employe;
import tn.esprit.nomprenomclasse3.Repository.IAgenceRepository;
import tn.esprit.nomprenomclasse3.Repository.IEmployeRepository;
import tn.esprit.nomprenomclasse3.Services.IAgenceServices;
import tn.esprit.nomprenomclasse3.exception.BusinessRuleException;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.AgenceDTO;
import tn.esprit.nomprenomclasse3.web.mapper.AgenceMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgenceServices implements IAgenceServices {
    private final IAgenceRepository agenceRepository;
    private final IEmployeRepository employeRepository;
    private final AgenceMapper agenceMapper;

    @Override
    @Transactional
    public AgenceDTO addAgence(AgenceDTO dto) {
        Agence agence = agenceMapper.toEntity(dto);
        agence.setIdAgence(null);                 // toujours une création
        return agenceMapper.toDto(agenceRepository.save(agence));
    }

    @Override
    @Transactional
    public AgenceDTO updateAgence(Long id, AgenceDTO dto) {
        Agence agence = findAgence(id);
        agenceMapper.updateEntity(dto, agence);   // dirty checking : UPDATE au commit
        return agenceMapper.toDto(agence);
    }

    @Override
    @Transactional
    public void deleteAgence(Long id) {
        Agence agence = findAgence(id);
        if (!agence.getEmployes().isEmpty()) {
            throw new BusinessRuleException("L'agence " + id
                    + " a encore des employés : désaffectez-les avant de la supprimer");
        }
        agenceRepository.delete(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDTO getAgence(Long id) {
        return agenceMapper.toDto(findAgence(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDtoList(agenceRepository.findAll());
    }

    @Override
    @Transactional
    public AgenceDTO affecterEmploye(Long agenceId, Long employeId) {
        Agence agence = findAgence(agenceId);
        Employe employe = findEmploye(employeId);
        if (employe.getAgence() != null) {
            throw new BusinessRuleException("L'employé " + employeId
                    + " est déjà affecté à l'agence " + employe.getAgence().getIdAgence());
        }
        agence.addEmploye(employe);   // dirty checking : UPDATE employe au commit
        return agenceMapper.toDto(agence);
    }

    @Override
    @Transactional
    public AgenceDTO desaffecterEmploye(Long agenceId, Long employeId) {
        Agence agence = findAgence(agenceId);
        Employe employe = findEmploye(employeId);
        if (employe.getAgence() == null || !agence.getIdAgence().equals(employe.getAgence().getIdAgence())) {
            throw new BusinessRuleException("L'employé " + employeId
                    + " n'est pas affecté à l'agence " + agenceId);
        }
        agence.removeEmploye(employe); // l'employé reste en base, sans agence
        return agenceMapper.toDto(agence);
    }

    private Agence findAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private Employe findEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }
}
