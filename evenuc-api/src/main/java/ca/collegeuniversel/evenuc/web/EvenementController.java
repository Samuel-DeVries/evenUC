package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.CategorieReponse;
import ca.collegeuniversel.evenuc.dto.EvenementReponse;
import ca.collegeuniversel.evenuc.model.Categorie;
import ca.collegeuniversel.evenuc.model.StatutEvenement;
import ca.collegeuniversel.evenuc.repository.CategorieRepository;
import ca.collegeuniversel.evenuc.repository.EvenementRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evenements")
public class EvenementController {
    private final EvenementRepository evenementRepository;
    private final CategorieRepository categorieRepository;

    public EvenementController(EvenementRepository evenementRepository, CategorieRepository categorieRepository) {
        this.evenementRepository = evenementRepository;
        this.categorieRepository = categorieRepository;
    }

    @GetMapping
    public List<EvenementReponse> lister(@RequestParam(required = false, name = "categorie") Integer categorieId, @RequestParam(required = false) String recherche) {
        if (categorieId == null && recherche == null) {
            return evenementRepository.findByStatut(StatutEvenement.PUBLIE).stream().map(EvenementReponse::depuis).toList();
        } else if (categorieId != null) {
            Categorie categorie = categorieRepository.findById(categorieId).orElseThrow();
            if (recherche == null) {
                return evenementRepository.findByCategorieAndStatut(categorie, StatutEvenement.PUBLIE).stream().map(EvenementReponse::depuis).toList();
            }else {
                return evenementRepository.findByCategorieAndTitreContainingIgnoreCaseAndStatut(categorie, recherche.trim(), StatutEvenement.PUBLIE).stream().map(EvenementReponse::depuis).toList();
            }
        } else {
            return evenementRepository.findByTitreContainingIgnoreCaseAndStatut(recherche.trim(), StatutEvenement.PUBLIE).stream().map(EvenementReponse::depuis).toList();
        }
    }

    @GetMapping("/{id}")
    public EvenementReponse details(@PathVariable Integer id) {
        return  evenementRepository.findById(id)
                .map(EvenementReponse::depuis)
                .orElseThrow();
    }

    /*@PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvenementReponse creer(@Valid @RequestBody)*/
}
