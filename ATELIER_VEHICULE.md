# Atelier — Vehicule : DTO, MapStruct, Keywords, jointures et validation

Projet : **AutoLoc** (`autoloc-api`, module Maven `NomPrenomClasse3`)
Stack : Java 17, Spring Boot, Spring Data JPA, MapStruct 1.6.3, Bean Validation, springdoc/Swagger UI, MySQL (`4ssa16`).

## 1. Objectif de l'atelier

- Remplacer l'exposition directe des entités `Vehicule` par des **DTO records** (`VehiculeResponseDTO`, `VehiculeRequestDTO`, `VehiculeResumeDTO`, `NbVehiculesAgenceDTO`).
- Générer les conversions avec **MapStruct** (`VehiculeMapper` + `VehiculeMapperImpl` généré).
- Mettre en place la **validation Bean Validation** (`@NotBlank`, `@Pattern`, `@Size`, `@NotNull`, `@Positive`) et un `GlobalExceptionHandler` renvoyant des erreurs structurées (400 / 404 / 409).
- Implémenter les **10 méthodes Keywords** (K1–K10) en méthodes dérivées Spring Data JPA.
- Implémenter les **8 jointures JPQL** (J1–J8) avec `@Query`, `DISTINCT`, `JOIN`, `LEFT JOIN`, `GROUP BY`, `HAVING`, `JOIN FETCH` et projection.
- Préserver tous les endpoints des ateliers précédents (`/api/vehicule/**`, agences, réservations, maintenances, etc.).

## 2. Fichiers créés

| Fichier | Rôle |
|---|---|
| `src/main/java/tn/esprit/nomprenomclasse3/web/dto/VehiculeResponseDTO.java` | DTO détaillé (id, immatriculation, marque, modèle, catégorie, tarif, statut, `nomAgence`, `libellesEquipements`) |
| `src/main/java/tn/esprit/nomprenomclasse3/web/dto/VehiculeRequestDTO.java` | DTO d'entrée avec contraintes de validation (pas d'id, pas de statut) |
| `src/main/java/tn/esprit/nomprenomclasse3/web/dto/VehiculeResumeDTO.java` | DTO résumé (id, immatriculation, marque, modèle) |
| `src/main/java/tn/esprit/nomprenomclasse3/web/dto/NbVehiculesAgenceDTO.java` | Projection J8 (`agenceNom`, `nbVehicules`) |
| `captures/**` | 41 captures (Swagger, compilation, logs SQL, Git) |
| `ATELIER_VEHICULE.md` | Ce document |

## 3. Fichiers modifiés

| Fichier | Modification |
|---|---|
| `pom.xml` | MapStruct 1.6.3, `spring-boot-starter-validation` ; annotation processors dans l'ordre Lombok → Lombok-MapStruct-Binding 0.2.0 → MapStruct Processor |
| `src/main/resources/application.properties` | `spring.jpa.show-sql=true` et `spring.jpa.properties.hibernate.format_sql=true` ajoutés |
| `web/mapper/VehiculeMapper.java` | `toDto`, `toResumeDto`, `toResumeDtoList`, `toEntity(VehiculeRequestDTO)`, `toLibelle` + mappings historiques renommés `toLegacyDto` / `toLegacyDtoList` / `toLegacyEntity` |
| `Repository/IVehiculeRepository.java` | K1–K10 (méthodes dérivées) et J1–J8 (`@Query` JPQL) |
| `Services/IVehiculeServices.java` | Nouvelles signatures DTO, K1–K10, J1–J8 |
| `Services/Implimentations/VehiculeServices.java` | Création avec contrôle K6 + agence 404, conversions dans la transaction, `@Transactional` / `readOnly = true`, `findById` remplacé par `findByIdAvecEquipements` |
| `web/controller/VehiculeRestController.java` | Endpoints `/api/vehicules/**` (DTO) + conservation des routes historiques `/api/vehicule/**` |
| `src/test/java/.../VehiculeServicesTest.java` | Appels renommés vers les méthodes de mapping historiques |
| `src/test/java/.../Services/Implimentations/VehiculeMapperImpl.java` | Ancien bouchon dupliqué supprimé (le vrai `VehiculeMapperImpl` est généré par MapStruct) |

## 4. MapStruct

`VehiculeMapper` est une interface annotée `@Mapper(componentModel = "spring")`. MapStruct génère au build `target/generated-sources/annotations/.../VehiculeMapperImpl.java`, injecté par constructeur dans le service.

Mappings principaux :

```java
@Mapping(target = "id", source = "idVehicule")
@Mapping(target = "nomAgence", source = "agence.nom")
@Mapping(target = "libellesEquipements", source = "equipements")   // via toLibelle(Equipement)
VehiculeResponseDTO toDto(Vehicule vehicule);

@Mapping(target = "idVehicule", ignore = true)
@Mapping(target = "statut", constant = "DISPONIBLE")
@Mapping(target = "agence", ignore = true)
@Mapping(target = "equipements", ignore = true)
@Mapping(target = "maintenances", ignore = true)
@Mapping(target = "reservations", ignore = true)
Vehicule toEntity(VehiculeRequestDTO dto);
```

- `toDto` aplatit l'agence (`agence.nom`) et transforme `Set<Equipement>` en `List<String>` grâce à `toLibelle`.
- `toEntity` ignore les relations et initialise le statut à `DISPONIBLE` (aucun statut dans le DTO de requête).
- Les conversions sont réalisées **dans le service**, à l'intérieur des transactions (agence et équipements déjà chargés).

## 5. Bean Validation

Contraintes posées sur `VehiculeRequestDTO` :

| Champ | Contraintes |
|---|---|
| immatriculation | `@NotBlank`, `@Pattern(^\d{3}[A-Z]{2}\d{4}$)` (ex. 120TU1001) |
| marque | `@NotBlank`, `@Size(max = 30)` |
| modele | `@NotBlank`, `@Size(max = 30)` |
| categorie | `@NotNull` |
| tarifJournalier | `@NotNull`, `@Positive` |
| agenceId | `@NotNull` |

Le contrôleur utilise `@Valid`. `GlobalExceptionHandler` (`@RestControllerAdvice`) traduit :

- `MethodArgumentNotValidException` → **400** avec une map `erreurs: { champ: message }` ;
- `ResourceNotFoundException` / `EntityNotFoundException` → **404** ;
- `BusinessRuleException` (immatriculation déjà existante) → **409**.

## 6. Endpoints Keywords K1 – K10

Toutes les recherches renvoient des `VehiculeResumeDTO`, sauf K6 (`boolean`) et K7 (`long`).

| # | Méthode dérivée | Endpoint | Exemple testé | Résultat réel |
|---|---|---|---|---|
| K1 | `findByMarque` | `GET /api/vehicules/marque/{marque}` | `Toyota` | 1 véhicule : 120TU1001 |
| K2 | `findByCategorieAndStatut` | `GET /api/vehicules/categorie/{categorie}/statut/{statut}` | `SUV` + `DISPONIBLE` | 121TU1002, 124TU1005 |
| K3 | `findByTarifJournalierBetweenOrderByTarifJournalierAsc` | `GET /api/vehicules/tarif-between/{min}/{max}` | `80` → `200` | 3 véhicules triés 95,50 / 140 / 180 |
| K4 | `findByModeleContainingIgnoreCase` | `GET /api/vehicules/modele/{modele}` | `yar` | 120TU1001 (Yaris) |
| K5 | `findByCategorieIn` | `GET /api/vehicules/categories/{categories}` | `ECONOMIQUE,LUXE` | 120TU1001, 122TU1003, 123TU1004 |
| K6 | `existsByImmatriculation` | `GET /api/vehicules/exists/{immatriculation}` | `120TU1001` | `true` |
| K7 | `countByStatut` | `GET /api/vehicules/count/{statut}` | `DISPONIBLE` | `6` |
| K8 | `findTop3ByOrderByTarifJournalierAsc` | `GET /api/vehicules/top3` | — | 3 véhicules les moins chers (null, 75, 95,50) |
| K9 | `findByAgence_IdAgence` | `GET /api/vehicules/agence/{agenceId}` | agence 2 | 3 véhicules |
| K10 | `findByAgenceIsNull` | `GET /api/vehicules/sans-agence` | — | 1234567 (véhicule historique sans agence) |

> Adaptation : l'identifiant de `Agence` s'appelle `idAgence`, donc K9 est `findByAgence_IdAgence` (équivalent de `findByAgence_Id` du TP).

## 7. Endpoints JPQL J1 – J8

| # | Requête | Endpoint | Exemple testé | Résultat réel |
|---|---|---|---|---|
| J1 | `JOIN v.agence a WHERE a.ville = :ville` | `GET /api/vehicules/jpql/ville/{ville}` | `Tunis` | 120TU1001, 121TU1002, 124TU1005 |
| J2 | `JOIN v.equipements e WHERE e.libelle = :libelle` (+ DISTINCT) | `GET /api/vehicules/jpql/equipement/{libelle}` | `GPS` | 120TU1001, 121TU1002, 122TU1003 |
| J3 | `JOIN … GROUP BY … HAVING COUNT(e) >= :n` | `GET /api/vehicules/jpql/min-equipements/{n}` | `2` | 120TU1001, 121TU1002 |
| J4 | `JOIN v.reservations r JOIN r.client c` | `GET /api/vehicules/jpql/client/{clientId}` | client 1 | 121TU1002 |
| J5 | `LEFT JOIN v.reservations r WHERE r IS NULL` | `GET /api/vehicules/jpql/jamais-reserves` | — | 5 véhicules non réservés |
| J6 | `JOIN v.maintenances m WHERE :date BETWEEN m.dateDebut AND m.dateFin` | `GET /api/vehicules/jpql/maintenance/{date}` | `2026-12-10` | 123TU1004 |
| J7 | `LEFT JOIN FETCH v.agence LEFT JOIN FETCH v.equipements` | `GET /api/vehicules/jpql/join-fetch/{id}` | `3` | Détail complet avec agence + GPS/Bluetooth |
| J8 | Projection `new NbVehiculesAgenceDTO(a.nom, COUNT(v))` + `LEFT JOIN` | `GET /api/vehicules/jpql/par-agence` | — | Tunis 3, Sfax 2, Sousse 0 |

L'appel `findById` du service a été remplacé par `findByIdAvecEquipements` (J7), y compris pour la lecture unitaire.

## 8. Résultats réels des tests Swagger UI

Swagger : `http://localhost:8081/api/swagger-ui/index.html` — **33 scénarios exécutés réellement**, tous avec le code attendu.

### DTO / MapStruct (5/5)

| Scénario | Code obtenu | Capture |
|---|---|---|
| GET liste | 200 | `02-DTO-MapStruct/GET_Vehicule_Liste_200.png` |
| GET détail (agence + équipements) | 200 | `02-DTO-MapStruct/GET_Vehicule_Detail_200.png` |
| GET inexistant (id 9999) | 404 | `02-DTO-MapStruct/GET_Vehicule_Inexistant_404.png` |
| POST valide | 201 | `02-DTO-MapStruct/POST_Vehicule_201.png` |
| POST agence inexistante | 404 | `02-DTO-MapStruct/POST_Agence_Inexistante_404.png` |

### Bean Validation (10/10)

| Scénario | Code obtenu | Capture |
|---|---|---|
| Immatriculation vide | 400 | `03-Validation/Validation_Immatriculation_Vide_400.png` |
| Immatriculation mauvais format (`ABC123`) | 400 | `03-Validation/Validation_Immatriculation_Format_400.png` |
| Tarif négatif | 400 | `03-Validation/Validation_Tarif_Negatif_400.png` |
| Tarif négatif + catégorie absente | 400 (2 erreurs) | `03-Validation/Validation_Tarif_Negatif_Categorie_Absente_400.png` |
| Tarif égal à zéro | 400 | `03-Validation/Validation_Tarif_Zero_400.png` |
| Marque vide | 400 | `03-Validation/Validation_Marque_Vide_400.png` |
| Modèle de 31 caractères | 400 | `03-Validation/Validation_Modele_31_Caracteres_400.png` |
| `agenceId` absent | 400 | `03-Validation/Validation_AgenceId_Absent_400.png` |
| Immatriculation déjà utilisée | 409 | `03-Validation/Validation_Immatriculation_Existante_409.png` |
| Création valide | 201 | `03-Validation/POST_Vehicule_Valide_201.png` |

### Keywords K1–K10 (10/10) et JPQL J1–J8 (8/8)

Toutes les captures sont dans `captures/04-Keywords/` et `captures/05-JPQL/` (codes HTTP 200, résultats détaillés aux tableaux §6 et §7).

### Jeu de données utilisé (créé via l'API, sans écraser les données existantes)

| Agence | Ville | Véhicules |
|---|---|---|
| Agence Tunis Centre (id 2) | Tunis | 120TU1001 (Toyota Yaris, 95,50), 121TU1002 (Kia Sportage, 180), 124TU1005 (Renault Captur, 140) |
| Agence Sfax (id 3) | Sfax | 122TU1003 (Mercedes Classe C, 320), 123TU1004 (Dacia Logan, 75) |
| Agence Sousse (id 4) | Sousse | aucun (contrôle J8) |

Équipements : GPS, Bluetooth, Siège enfant. Client 1 (Ameni Ltaifi) réserve 121TU1002. Maintenance de 123TU1004 du 01/12/2026 au 15/12/2026. Le véhicule historique `1234567` (sans agence, tarif null) est conservé.

## 9. Comparaison SQL avec et sans JOIN FETCH

Les deux captures sont dans `captures/06-SQL-Logs/`.

**Sans JOIN FETCH** (`GET /api/vehicule`, mapping historique : accès paresseux aux équipements et à l'agence pour chaque véhicule) : 1 SELECT sur `vehicule`, puis 1 SELECT `agence` et 1 SELECT `vehicule_equipement JOIN equipement` **par véhicule** → 9 requêtes pour 5 véhicules.

**Avec JOIN FETCH** (`GET /api/vehicules/jpql/join-fetch/3`) : une seule requête

```sql
select distinct v1_0.id_vehicule, a1_0.id_agence, ..., e1_1.id_equipement, e1_1.libelle, ...
from vehicule v1_0
left join agence a1_0 on a1_0.id_agence = v1_0.id_agence
left join vehicule_equipement e1_0 on v1_0.id_vehicule = e1_0.vehicule_id
left join equipement e1_1 on e1_1.id_equipement = e1_0.equipement_id
where v1_0.id_vehicule = ?
```

Le JOIN FETCH supprime le problème N+1 : les collections sont initialisées en une passe, la conversion MapStruct se fait ensuite sans requête supplémentaire.

## 10. Réponses aux trois questions théoriques

**1. Pourquoi exposer des DTO plutôt que les entités JPA ?**
L'entité est un objet de persistance : elle porte des relations bidiirectionnelles (boucles JSON), des chargements paresseux qui provoquent des `LazyInitializationException` hors transaction, et un schéma qui ne doit pas dicter l'API publique. Le DTO stabilise le contrat (ici `nomAgence` à plat, `libellesEquipements` en liste), empêche les fuites de données et la modification accidentelle d'attributs sensibles (`statut`, `id`). MapStruct garantit que cette transformation reste générée, typée et vérifiée à la compilation.

**2. Méthodes Keywords (dérivées) ou `@Query` JPQL ?**
Une méthode dérivée (`findByCategorieAndStatut`, `existsByImmatriculation`, `countByStatut`…) est déclarative, courte et vérifiée au démarrage pour les cas simples (égalité, `Between`, `In`, `Containing`, tri, `TopN`, `IsNull`). Dès qu'il faut des jointures non triviales, un `LEFT JOIN … WHERE IS NULL`, un `GROUP BY/HAVING`, une projection ou un fetch, le nom de méthode devient illisible : `@Query` JPQL exprime alors l'intention clairement, reste portable et permet `JOIN FETCH`. Ici K1–K10 utilisent uniquement les Keywords, J1–J8 utilisent JPQL.

**3. À quoi sert JOIN FETCH et comment élimine-t-il le N+1 ?**
Sans fetch, Hibernate charge l'entité racine puis exécute une requête par association non initialisée lors de l'accès (comportement LAZY, ou EAGER non joint). Avec `JOIN FETCH`, l'association est jointe dans la requête initiale et hydratée directement : une requête au lieu de 1 + N. `DISTINCT` évite les doublons de lignes racine dus à la jointure de collection. Le chargement doit rester dans la transaction (`@Transactional(readOnly = true)`) et être réservé aux cas où la collection est réellement utilisée, sinon on multiplie les lignes rapatriées.

## 11. Instructions de démarrage

Prérequis : JDK 17+, Maven ou wrapper fourni, MySQL accessible sur `localhost:3306` avec la base `4ssa16` (utilisateur `root`, mot de passe vide dans `application.properties`).

```bash
./mvnw clean compile
./mvnw clean test
./mvnw clean package
./mvnw spring-boot:run
```

- Contexte : `/api` (port `8081`).
- Swagger UI : http://localhost:8081/api/swagger-ui/index.html
- OpenAPI JSON : http://localhost:8081/api/v3/api-docs

Alignements de base appliqués au schéma existant (données conservées, tables vides à l'exception d'un véhicule) : colonne `vehicule.categorie` passée en `VARCHAR(30)` (l'ancien ENUM ne contenait pas `ECONOMIQUE`/`LUXE`), colonne `employe.id_employee` renommée `id_employe` pour correspondre à l'entité, index unique erroné sur `paiement.contrat_id_contrat` remplacé par un index simple (relation OneToMany).

## 12. Emplacement des captures

```text
captures/
├── 01-Compilation/        (mvn clean compile / test / package — sorties réelles)
├── 02-DTO-MapStruct/      (5 captures Swagger)
├── 03-Validation/         (10 captures Swagger)
├── 04-Keywords/           (K01 → K10)
├── 05-JPQL/               (J01 → J08)
├── 06-SQL-Logs/           (SQL sans / avec JOIN FETCH)
└── 07-Git/                (git status avant commit, preuve du commit local, sortie réelle du push réussi)
```

Chaque capture Swagger montre l'endpoint, les paramètres ou le Request Body, le code HTTP et le Response Body produits par l'application réelle.

Le rapport PDF de rendu, regroupant les 33 captures Swagger avec leurs titres et codes HTTP, est fourni à la racine du dépôt : `Rapport_Atelier_Vehicule_Swagger.pdf`.

### Statut Git réel

- Dépôt : `https://github.com/barhoumiiaziz80-pixel/mouhamedazizbarhoumi4ssa16-.git` (remote `origin`), ancien remote conservé sous `original-ameni`.
- Branche cible : `atelier-9`. Branche de sauvegarde locale : `backup-atelier-vehicule-20261210`.
- Historique distant (`atelier 2`, commits `ae34fec`/`3fbe012`) intégré par un commit de fusion `e2e466e` (stratégie `ours`, arbre final = livrable de l'atelier, aucun commit écrasé).
- Commit de l'atelier : `68d423c` et `1959fec`, message exact `Atelier Vehicule_DTO_Validator_Keywords`.
- Push : **réussi** — `3fbe012..e2e466e atelier-9 -> atelier-9`, sans aucune option force (fichier `captures/07-Git/03_git_push.png`).
- Le commit final et l'arborescence (dont `ATELIER_VEHICULE.md` et les 41 captures) sont visibles sur https://github.com/barhoumiiaziz80-pixel/mouhamedazizbarhoumi4ssa16-/tree/atelier-9.
