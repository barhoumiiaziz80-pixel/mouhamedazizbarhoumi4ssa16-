package tn.esprit.nomprenomclasse3.Domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long idVehicule;              // Long (majuscule) : corrige l'erreur 400

    String immatriculation;
    String marque;
    String modele;

    @Enumerated(value = EnumType.STRING)
    @Column(length = 30)
    CategorieVehicule categorie;

    BigDecimal tarifJournalier;

    @Enumerated(value = EnumType.STRING)
    StatutVehicule statut;

    @ManyToOne
    @JoinColumn(name = "id_agence")
    Agence agence;

    // Côté propriétaire du ManyToMany : c'est lui qui écrit dans vehicule_equipement
    @ManyToMany
    @JoinTable(
            name = "vehicule_equipement",
            joinColumns = @JoinColumn(name = "vehicule_id"),
            inverseJoinColumns = @JoinColumn(name = "equipement_id")
    )
    @ToString.Exclude
    @Builder.Default
    Set<Equipement> equipements = new HashSet<>();

    @OneToMany(mappedBy = "vehicule")
    @JsonIgnore                   // évite la boucle JSON infinie
    @ToString.Exclude             // évite la boucle infinie dans les logs
    Set<Maintenance> maintenances;

    @OneToMany(mappedBy = "vehicule")
    @JsonIgnore
    @ToString.Exclude
    Set<Reservation> reservations;

    /** Ajoute l'équipement des deux côtés de la relation */
    public void addEquipement(Equipement equipement) {
        equipements.add(equipement);
        equipement.getVehicules().add(this);
    }

    /** Retire l'équipement des deux côtés (l'équipement n'est pas supprimé) */
    public void removeEquipement(Equipement equipement) {
        equipements.remove(equipement);
        equipement.getVehicules().remove(this);
    }
}
