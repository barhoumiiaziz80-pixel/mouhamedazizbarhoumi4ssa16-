package tn.esprit.nomprenomclasse3.web.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.Named;
import tn.esprit.nomprenomclasse3.Domain.Agence;
import tn.esprit.nomprenomclasse3.web.dto.AgenceDTO;

import java.util.List;

@Mapper(componentModel = "spring", uses = EmployeMapper.class)
public interface AgenceMapper {

    /** Agence complète, avec la liste de ses employés */
    AgenceDTO toDto(Agence agence);

    /** Agence sans employés : utilisée quand l'agence est imbriquée dans un VehiculeDTO */
    @Named("agenceSansEmployes")
    @Mapping(target = "employes", ignore = true)
    AgenceDTO toDtoSansEmployes(Agence agence);

    List<AgenceDTO> toDtoList(List<Agence> agences);

    @Mapping(target = "employes", ignore = true)
    Agence toEntity(AgenceDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "idAgence", ignore = true)
    @Mapping(target = "employes", ignore = true)
    void updateEntity(AgenceDTO dto, @MappingTarget Agence agence);
}
