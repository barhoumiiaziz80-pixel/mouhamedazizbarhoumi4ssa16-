package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.Repository.IVehiculeRepository;
import tn.esprit.nomprenomclasse3.Services.IVehiculeServices;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServices implements IVehiculeServices {
    private final IVehiculeRepository iVheculeRepository;

    @Override
    public Vehicule addVehicule(Vehicule vehicule) {
        return iVheculeRepository.save(vehicule);
    }

    @Override
    public Vehicule updateVehicule(Vehicule vehicule) {
        return iVheculeRepository.save(vehicule);
    }

    @Override
    public void deleteVehicule(Long id) {
        iVheculeRepository.deleteById(id);

    }


    @Override
    public List<Vehicule> findAll() {
        return iVheculeRepository.findAll();
    }

    @Override
    public Vehicule getVehicule(Long id) {
        return iVheculeRepository.findById(id).orElse(null);
    }
}
