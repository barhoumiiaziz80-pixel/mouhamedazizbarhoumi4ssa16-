package tn.esprit.nomprenomclasse3.web.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import tn.esprit.nomprenomclasse3.Domain.Employe;
import tn.esprit.nomprenomclasse3.web.dto.EmployeDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeMapper {

    @Mapping(target = "idAgence", source = "agence.idAgence")
    @Mapping(target = "nomAgence", source = "agence.nom")
    EmployeDTO toDto(Employe employe);

    List<EmployeDTO> toDtoList(List<Employe> employes);

    // L'agence s'affecte via POST /agence/{agenceId}/employes/{employeId}
    @Mapping(target = "agence", ignore = true)
    Employe toEntity(EmployeDTO dto);

    /** Mise à jour : copie seulement les champs non null du DTO */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "idEmploye", ignore = true)
    @Mapping(target = "agence", ignore = true)
    void updateEntity(EmployeDTO dto, @MappingTarget Employe employe);
}
