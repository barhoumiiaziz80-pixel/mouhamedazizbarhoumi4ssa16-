package tn.esprit.nomprenomclasse3.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.nomprenomclasse3.Domain.Contrat;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
}
