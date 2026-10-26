package tn.esprit.nomprenomclasse3.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.nomprenomclasse3.Domain.Agence;

public interface IMaintenanceRepository extends JpaRepository<Agence, Long> {
}