package tn.esprit.nomprenomclasse3.Domain;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.util.Set;
import javax.annotation.processing.Generated;
import java.math.BigDecimal;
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
     long idVehicule;
     String immatriculation;
     String marque;
     String modele;

     @Enumerated(value = EnumType.STRING)
     CategorieVehicule categorie;

     BigDecimal tarifJournalier;

    @Enumerated(value = EnumType.STRING)
     StatutVehicule statut;
    @ManyToOne
    Agence agence;

    @ManyToMany
    @JoinTable(
        name = "vehicule_equipement",
        joinColumns = @JoinColumn(name = "vehicule_id"),
        inverseJoinColumns = @JoinColumn(name = "equipement_id")
    )
    Set<Equipement> equipements;

    @OneToMany(mappedBy = "vehicule")
    Set<Maintenance> maintenances;

    @OneToMany(mappedBy = "vehicule")
    Set<Reservation> reservations;
}
