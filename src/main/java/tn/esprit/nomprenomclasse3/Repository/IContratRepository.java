package tn.esprit.nomprenomclasse3.Repository;

import org.springframework.data.repository.CrudRepository;
import tn.esprit.nomprenomclasse3.Domain.Contrat;

public interface IContratRepository extends CrudRepository<Contrat, Long> {
}
