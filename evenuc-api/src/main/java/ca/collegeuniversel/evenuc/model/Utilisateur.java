package ca.collegeuniversel.evenuc.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

@Column(nullable = false, length = 80)
    private String nom;

@Column(nullable = false, length = 120, unique = true)
private String courriel;

    @Column(name = "mot_de_passe", nullable = false, length = 60)
    private String motDePasse;

    @Convert(converter = RoleConverter.class)
    @Column(nullable = false, length = 15)
    private Role role;

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation = LocalDate.now();

    public Utilisateur() {
    }

    public Utilisateur(String nom, String courriel, String motDePasse, Role role) {
        this.nom = nom;
        this.courriel = courriel;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public Integer getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getCourriel() {
        return courriel;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public Role getRole() {
        return role;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setCourriel(String courriel) {
        this.courriel = courriel;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
