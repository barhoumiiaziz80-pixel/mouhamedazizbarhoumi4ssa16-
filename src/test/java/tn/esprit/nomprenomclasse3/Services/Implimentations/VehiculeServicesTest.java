package tn.esprit.nomprenomclasse3.Services.Implimentations;

import org.junit.jupiter.api.Test;
import tn.esprit.nomprenomclasse3.Domain.Agence;
import tn.esprit.nomprenomclasse3.Domain.Equipement;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.web.dto.VehiculeDTO;
import tn.esprit.nomprenomclasse3.web.mapper.AgenceMapperImpl;
import tn.esprit.nomprenomclasse3.web.mapper.VehiculeMapper;
import tn.esprit.nomprenomclasse3.web.mapper.VehiculeMapperImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class VehiculeServicesTest {

    private final VehiculeMapper vehiculeMapper = new VehiculeMapperImpl(new AgenceMapperImpl());

    @Test
    void toDtoMapsVehicleAgencyAndEquipment() {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(7L);
        vehicule.setImmatriculation("123-TUN-456");
        vehicule.setMarque("Toyota");
        vehicule.setModele("Yaris");
        vehicule.setTarifJournalier(new BigDecimal("95.50"));

        Agence agence = new Agence();
        agence.setIdAgence(3L);
        agence.setNom("Agence Tunis");
        agence.setVille("Tunis");
        agence.setAdresse("Centre-ville");
        agence.setTelephone("71000000");
        vehicule.setAgence(agence);

        Equipement equipement = new Equipement();
        equipement.setLibelle("GPS");
        vehicule.setEquipements(Set.of(equipement));

        VehiculeDTO dto = vehiculeMapper.toLegacyDto(vehicule);

        assertEquals(7L, dto.getIdVehicule());
        assertEquals("123-TUN-456", dto.getImmatriculation());
        assertEquals("Toyota", dto.getMarque());
        assertEquals("Yaris", dto.getModele());
        assertEquals(3L, dto.getAgence().getIdAgence());
        assertEquals("Agence Tunis", dto.getAgence().getNom());
        assertEquals("Tunis", dto.getAgence().getVille());
        assertEquals("Centre-ville", dto.getAgence().getAdresse());
        assertEquals("71000000", dto.getAgence().getTelephone());
        assertEquals(new BigDecimal("95.50"), dto.getTarif());
        assertEquals(List.of("GPS"), dto.getEquipements());
    }

    @Test
    void toDtoAllowsVehicleWithoutAgency() {
        Vehicule vehicule = new Vehicule();
        vehicule.setModele("Yaris");

        VehiculeDTO dto = vehiculeMapper.toLegacyDto(vehicule);

        assertEquals("Yaris", dto.getModele());
        assertNull(dto.getAgence());
    }

    @Test
    void toDtoListMapsEveryVehicle() {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("123-TUN-456");

        List<VehiculeDTO> dtos = vehiculeMapper.toLegacyDtoList(List.of(vehicule));

        assertEquals(1, dtos.size());
        assertEquals("123-TUN-456", dtos.get(0).getImmatriculation());
    }
}
