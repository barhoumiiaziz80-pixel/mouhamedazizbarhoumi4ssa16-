package tn.esprit.nomprenomclasse3.Domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public class Contrat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long idContrat;

    LocalDate dateSignature;
    BigDecimal montantTotal;
    boolean valide;

    @ManyToOne
    @ToString.Exclude
    Client client;

    // Un seul contrat par réservation : OneToOne avec contrainte d'unicité
    @OneToOne
    @JoinColumn(unique = true)
    @ToString.Exclude
    Reservation reservation;

    // Composition : les paiements naissent et meurent avec le contrat
    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @ToString.Exclude
    @Builder.Default
    Set<Paiement> paiements = new HashSet<>();

    /** Ajoute un paiement et positionne paiement.contrat */
    public void addPaiement(Paiement paiement) {
        paiements.add(paiement);
        paiement.setContrat(this);
    }

    /** Retire un paiement : orphanRemoval le supprime en base au commit */
    public void removePaiement(Paiement paiement) {
        paiements.remove(paiement);
        paiement.setContrat(null);
    }
}
