package tn.esprit.nomprenomclasse3.Domain;
import java.util.Set;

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
import java.util.List;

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

    @OneToOne (mappedBy =  "Contrat")
    @ToString.Exclude
    Reservation reservation;

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL)
    Set<Paiement> paiements;
}
