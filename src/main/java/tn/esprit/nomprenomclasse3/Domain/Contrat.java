package tn.esprit.nomprenomclasse3.Domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

    @ManyToOne
    @ToString.Exclude
    Reservation reservation;

    @OneToMany(mappedBy = "contrat")
    @ToString.Exclude
    List<Paiement> paiements;
}
