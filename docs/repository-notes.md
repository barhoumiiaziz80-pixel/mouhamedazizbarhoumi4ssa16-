# Atelier 3 : couche Repository Spring Data JPA

## Choix d'interface

| Interface | Étend | Justification |
|---|---|---|
| IContratRepository | JpaRepository<Contrat, Long> | CRUD complet, findAll renvoie une List, saveAndFlush disponible |
| IAgenceRepository | JpaRepository<Agence, Long> | CRUD complet, listes, tri et pagination en une seule interface |
| IEmployeRepository | JpaRepository<Employe, Long> | Même besoin : CRUD, listes, tri et pagination |
| IVehiculeRepository | JpaRepository<Vehicule, Long> | CRUD complet, findAll renvoie une List utilisée par la couche service |
| IEquipementRepository | JpaRepository<Equipement, Long> | Même besoin : CRUD, listes, tri et pagination |
| IClientRepository | JpaRepository<Client, Long> | Même besoin : CRUD, listes, tri et pagination |
| IReservationRepository | JpaRepository<Reservation, Long> | Même besoin : CRUD, listes, tri et pagination |
| IPaiementRepository | JpaRepository<Paiement, Long> | Lecture des paiements ; création et suppression via le Contrat (composition) |
| IMaintenanceRepository | JpaRepository<Maintenance, Long> | Même besoin : CRUD, listes, tri et pagination |

JpaRepository est retenue pour toutes les entités : elle réunit CRUD, listes, tri, pagination et méthodes JPA (flush, saveAndFlush). Attention : les suppressions en lot (deleteAllInBatch) contournent la cascade et l'orphanRemoval.

## Anomalies SonarQube for IDE

| Anomalie | Règle / explication | Correction apportée |
|---|---|---|
| Import inutilisé `java.util.List` dans Agence.java | java:S1128 : un import inutilisé alourdit le code | Import supprimé (le Set est conservé) |
| Import inutilisé `javax.annotation.processing.Generated` dans Vehicule.java | java:S1128 : import ajouté automatiquement par erreur | Import supprimé |
| Imports inutilisés `lombok.AllArgsConstructor` et `jakarta.persistence.EntityNotFoundException` dans VehiculeServices.java | java:S1128 | Imports supprimés |
| `System.out` dans VehiculeRestController.java | java:S106 : un logger est configurable (niveau, format, destination) | Remplacé par `log.info(...)` avec `@Slf4j` ; classe inutile `MyClass` supprimée (code mort) |
| Faute de nom `IVheculeRepository` | Convention de nommage de l'atelier | Renommé en `IVehiculeRepository` avec Refactor > Rename |