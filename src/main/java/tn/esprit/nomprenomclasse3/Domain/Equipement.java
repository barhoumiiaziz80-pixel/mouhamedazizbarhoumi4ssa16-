package tn.esprit.nomprenomclasse3.Domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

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
public class Equipement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idEquipement;

    String libelle;

    // Côté inverse : la table de jointure vehicule_equipement est gérée par Vehicule
    @ManyToMany(mappedBy = "equipements")
    @JsonIgnore
    @ToString.Exclude
    @Builder.Default
    Set<Vehicule> vehicules = new HashSet<>();
}
