package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.EmployeDTO;

import java.util.List;

public interface IEmployeService {
    EmployeDTO addEmploye(EmployeDTO dto);
    EmployeDTO updateEmploye(Long id, EmployeDTO dto);
    void deleteEmploye(Long id);
    EmployeDTO getEmploye(Long id);
    List<EmployeDTO> findAll();
}
