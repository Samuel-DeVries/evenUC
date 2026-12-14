package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.CategorieReponse;
import ca.collegeuniversel.evenuc.dto.EvenementReponse;
import ca.collegeuniversel.evenuc.model.Categorie;
import ca.collegeuniversel.evenuc.model.StatutEvenement;
import ca.collegeuniversel.evenuc.repository.CategorieRepository;
import ca.collegeuniversel.evenuc.repository.EvenementRepository;
import ca.collegeuniversel.evenuc.service.EvenementService;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/evenements")
public class EvenementController {
    private final EvenementService evenementService;

    public EvenementController(EvenementService evenementService) {
        this.evenementService = evenementService;
    }
    @GetMapping
    public List<EvenementReponse> lister(@RequestParam(required = false) Integer categorie, @RequestParam(required = false) String recherche) {
        return evenementService.lister(categorie, recherche);
    }

    @GetMapping("/{id}")
    public EvenementReponse details(@PathVariable Integer id) {
        return evenementService.details(id);
    }

    /*@PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvenementReponse creer(@Valid @RequestBody)*/
}
