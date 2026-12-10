package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Equipement;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.Repository.IEquipementRepository;
import tn.esprit.nomprenomclasse3.Services.IEquipementService;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.EquipementDTO;
import tn.esprit.nomprenomclasse3.web.mapper.EquipementMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipementService implements IEquipementService {
    private final IEquipementRepository equipementRepository;
    private final EquipementMapper equipementMapper;

    @Override
    @Transactional
    public EquipementDTO addEquipement(EquipementDTO dto) {
        Equipement equipement = equipementMapper.toEntity(dto);
        equipement.setIdEquipement(0);            // toujours une création
        return equipementMapper.toDto(equipementRepository.save(equipement));
    }

    @Override
    @Transactional
    public EquipementDTO updateEquipement(Long id, EquipementDTO dto) {
        Equipement equipement = findEquipement(id);
        equipementMapper.updateEntity(dto, equipement);
        return equipementMapper.toDto(equipement);
    }

    @Override
    @Transactional
    public void deleteEquipement(Long id) {
        Equipement equipement = findEquipement(id);
        // Côté inverse du ManyToMany : on retire d'abord l'équipement de chaque véhicule
        for (Vehicule vehicule : List.copyOf(equipement.getVehicules())) {
            vehicule.removeEquipement(equipement);
        }
        equipementRepository.delete(equipement);
    }

    @Override
    @Transactional(readOnly = true)
    public EquipementDTO getEquipement(Long id) {
        return equipementMapper.toDto(findEquipement(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipementDTO> findAll() {
        return equipementMapper.toDtoList(equipementRepository.findAll());
    }

    private Equipement findEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
