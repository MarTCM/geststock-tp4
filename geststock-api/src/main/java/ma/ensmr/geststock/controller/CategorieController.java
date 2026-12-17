package ma.ensmr.geststock.controller;

import jakarta.validation.Valid;
import ma.ensmr.geststock.dto.CategorieRequest;
import ma.ensmr.geststock.dto.CategorieResponse;
import ma.ensmr.geststock.service.CategorieService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * API REST des catégories : /api/categories
 */
@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @GetMapping
    public List<CategorieResponse> lister() {
        return categorieService.lister();
    }

    @GetMapping("/{id}")
    public CategorieResponse trouver(@PathVariable("id") Long id) {
        return categorieService.trouver(id);
    }

    @PostMapping
    public ResponseEntity<CategorieResponse> creer(@Valid @RequestBody CategorieRequest requete) {
        CategorieResponse creee = categorieService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creee.id()).toUri();
        return ResponseEntity.created(emplacement).body(creee);
    }

    @PutMapping("/{id}")
    public CategorieResponse modifier(@PathVariable("id") Long id,
                                      @Valid @RequestBody CategorieRequest requete) {
        return categorieService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        categorieService.supprimer(id);
    }
}
