package tn.esprit.nomprenomclasse3.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.nomprenomclasse3.Domain.Employe;

public interface IEmployeRepository extends JpaRepository<Employe, Long> {
}