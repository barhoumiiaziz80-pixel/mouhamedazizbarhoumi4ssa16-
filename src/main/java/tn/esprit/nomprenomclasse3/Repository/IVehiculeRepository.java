package tn.esprit.nomprenomclasse3.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.nomprenomclasse3.Domain.CategorieVehicule;
import tn.esprit.nomprenomclasse3.Domain.StatutVehicule;
import tn.esprit.nomprenomclasse3.Domain.Vehicule;
import tn.esprit.nomprenomclasse3.web.dto.NbVehiculesAgenceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    // ---------- Atelier 3 : méthodes existantes ----------

    List<Vehicule> findByCategorie(CategorieVehicule categorie);
    List<Vehicule> findByCategorieAndTarifJournalierBetween(CategorieVehicule categorie, BigDecimal min, BigDecimal max);

    // ---------- Keywords K1 à K10 ----------

    // K1
    List<Vehicule> findByMarque(String marque);

    // K2
    List<Vehicule> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    // K3
    List<Vehicule> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max);

    // K4
    List<Vehicule> findByModeleContainingIgnoreCase(String modele);

    // K5
    List<Vehicule> findByCategorieIn(List<CategorieVehicule> categories);

    // K6
    boolean existsByImmatriculation(String immatriculation);

    // K7
    long countByStatut(StatutVehicule statut);

    // K8
    List<Vehicule> findTop3ByOrderByTarifJournalierAsc();

    // K9
    List<Vehicule> findByAgence_IdAgence(Long agenceId);

    // K10
    List<Vehicule> findByAgenceIsNull();

    // ---------- Jointures JPQL J1 à J8 ----------

    // J1 : véhicules des agences d'une ville
    @Query("SELECT v FROM Vehicule v JOIN v.agence a WHERE a.ville = :ville")
    List<Vehicule> findVehiculesParVilleAgence(@Param("ville") String ville);

    // J2 : véhicules possédant un équipement donné
    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.equipements e WHERE e.libelle = :libelle")
    List<Vehicule> findVehiculesParEquipement(@Param("libelle") String libelle);

    // J3 : véhicules possédant au moins N équipements (GROUP BY + HAVING)
    @Query("""
            SELECT v FROM Vehicule v
            WHERE v.idVehicule IN (
                SELECT v2.idVehicule FROM Vehicule v2 JOIN v2.equipements e
                GROUP BY v2.idVehicule
                HAVING COUNT(e) >= :n
            )
            """)
    List<Vehicule> findVehiculesAvecAuMoinsNEquipements(@Param("n") long n);

    // J4 : véhicules déjà réservés par un client
    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            JOIN v.reservations r
            JOIN r.client c
            WHERE c.idClient = :clientId
            """)
    List<Vehicule> findVehiculesReservesParClient(@Param("clientId") Long clientId);

    // J5 : véhicules jamais réservés (LEFT JOIN)
    @Query("SELECT v FROM Vehicule v LEFT JOIN v.reservations r WHERE r IS NULL")
    List<Vehicule> findVehiculesJamaisReserves();

    // J6 : véhicules en maintenance à une date donnée
    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            JOIN v.maintenances m
            WHERE :date BETWEEN m.dateDebut AND m.dateFin
            """)
    List<Vehicule> findVehiculesEnMaintenance(@Param("date") LocalDate date);

    // J7 : véhicule avec son agence et ses équipements (JOIN FETCH)
    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            LEFT JOIN FETCH v.agence
            LEFT JOIN FETCH v.equipements
            WHERE v.idVehicule = :id
            """)
    Optional<Vehicule> findByIdAvecEquipements(@Param("id") Long id);

    // J8 : nombre de véhicules par agence, y compris les agences sans véhicule
    @Query("""
            SELECT new tn.esprit.nomprenomclasse3.web.dto.NbVehiculesAgenceDTO(a.nom, COUNT(v))
            FROM Agence a
            LEFT JOIN Vehicule v ON v.agence = a
            GROUP BY a.idAgence, a.nom
            ORDER BY COUNT(v) DESC, a.nom ASC
            """)
    List<NbVehiculesAgenceDTO> countVehiculesParAgence();
}
