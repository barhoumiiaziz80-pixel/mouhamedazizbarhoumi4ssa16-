package tn.esprit.nomprenomclasse3.web.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import tn.esprit.nomprenomclasse3.Domain.Equipement;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeRequestDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResponseDTO;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeResumeDTO;

import java.util.List;
import java.util.Set;

@Mapper(
        componentModel = "spring",
        uses = AgenceMapper.class,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface VehiculeMapper {

    // ---------- Atelier DTO : nouveaux mappings ----------

    @Mapping(target = "id", source = "idVehicule")
    @Mapping(target = "nomAgence", source = "agence.nom")
    @Mapping(target = "libellesEquipements", source = "equipements")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    @Mapping(target = "id", source = "idVehicule")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);

    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "DISPONIBLE")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);

    default String toLibelle(Equipement equipement) {
        return equipement == null ? null : equipement.getLibelle();
    }

    // ---------- Mappings historiques (ateliers précédents) ----------

    @Mapping(target = "agence", source = "agence", qualifiedByName = "agenceSansEmployes")
    @Mapping(target = "tarif", source = "tarifJournalier")
    @Mapping(target = "equipements", source = "equipements")
    VehiculeDTO toLegacyDto(Vehicule vehicule);

    default List<VehiculeDTO> toLegacyDtoList(List<Vehicule> vehicules) {
        return vehicules == null ? null : vehicules.stream().map(this::toLegacyDto).toList();
    }

    default List<String> toEquipementLibelles(Set<Equipement> equipements) {
        return equipements == null
                ? null
                : equipements.stream().map(this::toEquipementLibelle).toList();
    }

    default String toEquipementLibelle(Equipement equipement) {
        return equipement == null ? null : equipement.getLibelle();
    }

    @Mapping(target = "tarifJournalier", source = "tarif")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Vehicule toLegacyEntity(VehiculeDTO dto);

    /** Mise à jour : copie les champs non null du DTO, garde agence et équipements */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "tarifJournalier", source = "tarif")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    void updateEntity(VehiculeDTO dto, @MappingTarget Vehicule vehicule);
}
