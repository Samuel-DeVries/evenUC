package ca.collegeuniversel.evenuc.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "inscription", uniqueConstraints = @UniqueConstraint(columnNames = {"etudiant_id", "evenement_id"}))
public class Inscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Utilisateur etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evenement_id", nullable = false)
    private Evenement evenement;

    @Convert(converter = StatutInscriptionConverter.class)
    @Column(nullable = false, length = 15)
    private StatutInscription statut;

    @Column(nullable = false, name = "date_demande")
    private LocalDateTime dateDemande = LocalDateTime.now();

    public Inscription() {
    }

    public Inscription(Utilisateur etudiant, Evenement evenement, StatutInscription statut) {
        this.etudiant = etudiant;
        this.evenement = evenement;
        this.statut = statut;
    }

    public Integer getId() {
        return id;
    }

    public Utilisateur getEtudiant() {
        return etudiant;
    }

    public Evenement getEvenement() {
        return evenement;
    }

    public StatutInscription getStatut() {
        return statut;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public void setEtudiant(Utilisateur etudiant) {
        this.etudiant = etudiant;
    }

    public void setEvenement(Evenement evenement) {
        this.evenement = evenement;
    }

    public void setStatut(StatutInscription statut) {
        this.statut = statut;
    }
}
