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
}
