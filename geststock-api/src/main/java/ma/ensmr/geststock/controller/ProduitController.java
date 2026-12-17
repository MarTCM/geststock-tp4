package ma.ensmr.geststock.controller;

import jakarta.validation.Valid;
import ma.ensmr.geststock.dto.ProduitRequest;
import ma.ensmr.geststock.dto.ProduitResponse;
import ma.ensmr.geststock.dto.StockRequest;
import ma.ensmr.geststock.service.ProduitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * API REST des produits : /api/produits
 */
@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    /** GET /api/produits?nom=cla&categorieId=1 (les deux filtres sont facultatifs). */
    @GetMapping
    public List<ProduitResponse> lister(
            @RequestParam(name = "nom", required = false) String nom,
            @RequestParam(name = "categorieId", required = false) Long categorieId) {
        return produitService.lister(nom, categorieId);
    }

    /** GET /api/produits/stock-faible?seuil=5 */
    @GetMapping("/stock-faible")
    public List<ProduitResponse> stockFaible(
            @RequestParam(name = "seuil", defaultValue = "5") int seuil) {
        return produitService.stockFaible(seuil);
    }

    /** GET /api/produits/3 */
    @GetMapping("/{id}")
    public ProduitResponse trouver(@PathVariable("id") Long id) {
        return produitService.trouver(id);
    }

    /** POST /api/produits : renvoie 201 Created et l'en-tête Location. */
    @PostMapping
    public ResponseEntity<ProduitResponse> creer(@Valid @RequestBody ProduitRequest requete) {
        ProduitResponse cree = produitService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(cree.id()).toUri();
        return ResponseEntity.created(emplacement).body(cree);
    }

    /** PUT /api/produits/3 : remplace toutes les données modifiables du produit. */
    @PutMapping("/{id}")
    public ProduitResponse modifier(@PathVariable("id") Long id,
                                    @Valid @RequestBody ProduitRequest requete) {
        return produitService.modifier(id, requete);
    }

    /** PATCH /api/produits/3/stock : modifie uniquement la quantité en stock. */
    @PatchMapping("/{id}/stock")
    public ProduitResponse ajusterStock(@PathVariable("id") Long id,
                                        @Valid @RequestBody StockRequest requete) {
        return produitService.ajusterStock(id, requete.quantite());
    }

    /** DELETE /api/produits/3 : renvoie 204 No Content. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        produitService.supprimer(id);
    }
}
