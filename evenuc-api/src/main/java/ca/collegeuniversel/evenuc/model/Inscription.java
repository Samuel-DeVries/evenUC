package ca.collegeuniversel.evenuc.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "inscription")
public class Inscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Integer etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evenement_id", nullable = false)
    private Integer evenement;

    @Convert(converter = StatutInscriptionConverter.class)
    @Column(nullable = false, length = 15)
    private StatutInscription statut;

    @Column(nullable = false, name = "date_demande")
    private LocalDateTime dateDemande;
}
