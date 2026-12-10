package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Employe;
import tn.esprit.nomprenomclasse3.Repository.IEmployeRepository;
import tn.esprit.nomprenomclasse3.Services.IEmployeService;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.EmployeDTO;
import tn.esprit.nomprenomclasse3.web.mapper.EmployeMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeService implements IEmployeService {
    private final IEmployeRepository employeRepository;
    private final EmployeMapper employeMapper;

    @Override
    @Transactional
    public EmployeDTO addEmploye(EmployeDTO dto) {
        Employe employe = employeMapper.toEntity(dto);
        employe.setIdEmploye(0);                  // toujours une création
        return employeMapper.toDto(employeRepository.save(employe));
    }

    @Override
    @Transactional
    public EmployeDTO updateEmploye(Long id, EmployeDTO dto) {
        Employe employe = findEmploye(id);
        employeMapper.updateEntity(dto, employe); // l'agence n'est pas modifiée ici
        return employeMapper.toDto(employe);
    }

    @Override
    @Transactional
    public void deleteEmploye(Long id) {
        Employe employe = findEmploye(id);
        if (employe.getAgence() != null) {
            employe.getAgence().removeEmploye(employe); // garde agence.employes cohérent
        }
        employeRepository.delete(employe);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeDTO getEmploye(Long id) {
        return employeMapper.toDto(findEmploye(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findAll() {
        return employeMapper.toDtoList(employeRepository.findAll());
    }

    private Employe findEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }
}
