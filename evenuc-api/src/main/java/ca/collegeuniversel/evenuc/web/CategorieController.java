package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.CategorieReponse;
import ca.collegeuniversel.evenuc.repository.CategorieRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {
    private final CategorieRepository categorie;

    public CategorieController(CategorieRepository categorie) {
        this.categorie = categorie;
    }

    @GetMapping
    public List<CategorieReponse> lister() {
        return categorie.findAll()
                .stream().map(CategorieReponse::depuis).toList();
    }
}
