# Atelier 8 — Affectation, désaffectation et ajout en cascade

Projet : `autoloc-api` (AmeniLtaifi4SSA16) — Spring Boot / Spring Data JPA / Swagger UI
URL Swagger : http://localhost:8081/api/swagger-ui/index.html

## 1. Relations traitées

| Relation | Type | Côté propriétaire (FK) | `mappedBy` | Cascade | `orphanRemoval` | Chargement | Méthodes de synchronisation |
|---|---|---|---|---|---|---|---|
| Agence – Employe | OneToMany / ManyToOne | `Employe.agence` (colonne `agence_id_agence`) | `Agence.employes` (`mappedBy = "agence"`) | aucune | non | `employes` LAZY, `agence` EAGER | `Agence.addEmploye` / `Agence.removeEmploye` |
| Vehicule – Equipement | ManyToMany | `Vehicule.equipements` (table `vehicule_equipement`) | `Equipement.vehicules` (`mappedBy = "equipements"`) | aucune | non | LAZY des deux côtés | `Vehicule.addEquipement` / `Vehicule.removeEquipement` |
| Reservation – Contrat | OneToOne | `Contrat.reservation` (colonne `reservation_id_reservation`, `unique = true`) | `Reservation.contrat` (`mappedBy = "reservation"`) | aucune | non | EAGER | positionnement des deux côtés dans `ContratService.creerContrat` |
| Contrat – Paiement | OneToMany / ManyToOne (composition) | `Paiement.contrat` (colonne `contrat_id_contrat`) | `Contrat.paiements` (`mappedBy = "contrat"`) | `CascadeType.ALL` | **oui** | `paiements` LAZY | `Contrat.addPaiement` / `Contrat.removePaiement` |
| Agence – Vehicule (complémentaire) | ManyToOne unidirectionnel | `Vehicule.agence` (colonne `id_agence`) | — | aucune | non | EAGER | `VehiculeServices.assignToAgence` / `unassigneToAgence` |
| Client, Vehicule – Reservation (complémentaire) | ManyToOne | `Reservation.client`, `Reservation.vehicule` | `Client.reservations`, `Vehicule.reservations` | aucune | non | EAGER | `ReservationService.creerReservation` |

Boucles JSON évitées avec `@JsonManagedReference` / `@JsonBackReference` (Agence–Employe, Contrat–Paiement) et `@JsonIgnore` (côtés inverses `Equipement.vehicules`, `Reservation.contrat`, `Client.reservations`, `Client.contrats`).

## 2. Endpoints

Préfixe : `/api` (`server.servlet.context-path`).

| Méthode | URI | Effet |
|---|---|---|
| POST | `/api/agence/{agenceId}/employes/{employeId}` | Affecte un employé à une agence |
| DELETE | `/api/agence/{agenceId}/employes/{employeId}` | Désaffecte l'employé |
| POST | `/api/vehicule/{idVehicule}/equipements/{idEquipement}` | Affecte un équipement |
| DELETE | `/api/vehicule/{idVehicule}/equipements/{idEquipement}` | Retire l'équipement |
| POST | `/api/reservations/{reservationId}/contrat` | Crée le contrat (avec paiements) de la réservation |
| POST | `/api/contrats/{id}/paiements` | Ajoute un paiement au contrat |
| DELETE | `/api/contrats/{id}/paiements/{paiementId}` | Retire (supprime) le paiement |
| DELETE | `/api/contrats/{id}` | Supprime le contrat et ses paiements |

Données de test : `POST /api/employe/add`, `/api/equipement/add`, `/api/client/add`, `/api/agence/add`, `/api/vehicule/add`, `/api/reservations/client/{clientId}/vehicule/{vehiculeId}`.

Codes d'erreur (`GlobalExceptionHandler`) : `ResourceNotFoundException` → **404**, `BusinessRuleException` → **409**.

## 3. Résultats des dix scénarios (Swagger UI)

Captures dans `docs/swagger/` (nommées `scenario-01.png` … `scenario-10.png`).

| N° | Scénario | Requête | Code attendu | Code obtenu | Capture |
|---|---|---|---|---|---|
| 1 | Affecter un employé à une agence, puis lire l'agence | `POST /agence/1/employes/1` puis `GET /agence/get/1` | 200 / 200 (l'employé apparaît dans `employes`) | _à compléter_ | `scenario-01.png` |
| 2 | Affecter deux fois le même employé | `POST /agence/1/employes/1` (2e fois) | 409 | _à compléter_ | `scenario-02.png` |
| 3 | Désaffecter l'employé, puis le lire | `DELETE /agence/1/employes/1` puis `GET /employe/get/1` | 200 / 200 (employé toujours présent, sans agence) | _à compléter_ | `scenario-03.png` |
| 4 | Affecter puis retirer un équipement | `POST` puis `DELETE /vehicule/1/equipements/1` | 200 / 200 | _à compléter_ | `scenario-04.png` |
| 5 | Créer un contrat avec trois paiements | `POST /reservations/1/contrat` | 201 | _à compléter_ | `scenario-05.png` |
| 6 | Retirer un paiement du contrat | `DELETE /contrats/1/paiements/2` | 200 | _à compléter_ | `scenario-06.png` |
| 7 | Second contrat pour la même réservation | `POST /reservations/1/contrat` (2e fois) | 409 | _à compléter_ | `scenario-07.png` |
| 8 | Supprimer un contrat | `DELETE /contrats/1` | 204 | _à compléter_ | `scenario-08.png` |
| 9 | Erreur au milieu d'une opération (paiement invalide) | `POST /reservations/2/contrat` avec un paiement à `montant: -50` | 409 + rien en base | _à compléter_ | `scenario-09.png` |
| 10 | Identifiant inexistant | `POST /agence/999/employes/1` | 404 | _à compléter_ | `scenario-10.png` |

Corps JSON pour le scénario 5 :

```json
{
  "dateSignature": "2026-12-02",
  "montantTotal": 900,
  "valide": true,
  "paiements": [
    { "montant": 300, "datePaiement": "2026-12-02", "modePaiement": "CARTE" },
    { "montant": 300, "datePaiement": "2026-12-09", "modePaiement": "ESPECES" },
    { "montant": 300, "datePaiement": "2026-12-16", "modePaiement": "VIREMENT" }
  ]
}
```

Pour le scénario 9, même corps avec `"montant": -50` dans le 2e paiement.

## 4. Requêtes SQL observées (scénarios 4, 5, 6 et 9)

Requêtes attendues dans la console (`spring.jpa.show-sql=true`). Les vérifier et coller celles des logs.

- **Scénario 4** : affectation → `insert into vehicule_equipement (vehicule_id, equipement_id) values (?, ?)` ; retrait → `delete from vehicule_equipement where vehicule_id=? and equipement_id=?` (Hibernate peut aussi supprimer puis réinsérer les autres lignes de la collection). Aucun `delete from equipement` : l'équipement est conservé.
- **Scénario 5** : `insert into contrat (...)` une fois, puis `insert into paiement (...)` **trois fois**, et `contrat_id_contrat` pointe vers le contrat. Un seul appel REST, une seule transaction.
- **Scénario 6** : `delete from paiement where id_paiement=?`, déclenché par `orphanRemoval = true` alors que le service se contente de retirer le paiement de la collection.
- **Scénario 9** : `insert into contrat (...)` peut apparaître dans les logs, mais l'exception levée sur le paiement invalide annule la transaction (**rollback**). Après l'appel, `select * from contrat` ne contient pas de nouvelle ligne.

## 5. Réponses aux questions

1. **Pourquoi synchroniser les deux côtés d'une relation bidirectionnelle ?**
   Seul le côté propriétaire est écrit en base. Mais dans la même transaction, les deux objets Java restent en mémoire : si on ne met à jour qu'un seul côté, l'autre garde une vue fausse (par exemple, `agence.getEmployes()` ne contient pas encore le nouvel employé). Le JSON renvoyé, ou la suite du traitement, devient alors incohérent. Les méthodes `add…`/`remove…` gardent le modèle objet et la base d'accord.

2. **Quelle différence entre désaffecter et supprimer ?**
   Désaffecter casse seulement le lien : on met la clé étrangère à `NULL` ou on supprime la ligne de jointure, et l'entité continue d'exister (l'employé, l'équipement). Supprimer retire l'entité de la base. Dans une composition (Contrat–Paiement), retirer un paiement du contrat le supprime grâce à `orphanRemoval`, et supprimer le contrat supprime ses paiements grâce à la cascade.

3. **Que garantit `@Transactional` sur ces opérations ?**
   L'atomicité : toutes les lectures et écritures d'une opération forment une seule unité. Si une `RuntimeException` est levée en cours de route, tout est annulé (scénario 9). La transaction permet aussi le *dirty checking* (pas besoin d'appeler `save` pour enregistrer une modification) et le chargement des collections LAZY. `readOnly = true` sur les lectures indique qu'aucune écriture n'est attendue.

4. **Quel côté possède la relation ManyToMany et quelle table en résulte ?**
   `Vehicule` est le propriétaire : il porte `@JoinTable`, et `Equipement` a `mappedBy = "equipements"`. La table de jointure produite est `vehicule_equipement (vehicule_id, equipement_id)`. Seules les modifications de `vehicule.equipements` sont écrites dans cette table.

## 6. Anomalies SonarQube for IDE

| Fichier | Anomalie relevée | Correction |
|---|---|---|
| `Vehicule.java` | Caractères parasites `87m*)` ligne 60 (erreur de compilation) | Supprimés |
| `VehiculeServices.java` | `save()` inutile après modification d'une entité gérée | Retiré (dirty checking dans la transaction) |
| `VehiculeServices.java` | Test `if (equipements == null)` redondant | Collection initialisée avec `@Builder.Default` |
| _à compléter_ | _relancer l'analyse SonarQube for IDE sur le code ajouté_ | |
