package ma.ensmr.geststock.service;

import ma.ensmr.geststock.dto.CategorieRequest;
import ma.ensmr.geststock.dto.CategorieResponse;
import ma.ensmr.geststock.entity.Categorie;
import ma.ensmr.geststock.exception.ConflictException;
import ma.ensmr.geststock.exception.ResourceNotFoundException;
import ma.ensmr.geststock.mapper.CategorieMapper;
import ma.ensmr.geststock.repository.CategorieRepository;
import ma.ensmr.geststock.repository.ProduitRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logique métier de gestion des catégories.
 */
@Service
@Transactional(readOnly = true)
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    public CategorieService(CategorieRepository categorieRepository, ProduitRepository produitRepository) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
    }

    public List<CategorieResponse> lister() {
        return categorieRepository.findAll(Sort.by("nom")).stream()
                .map(CategorieMapper::toResponse)
                .toList();
    }

    public CategorieResponse trouver(Long id) {
        return CategorieMapper.toResponse(chercher(id));
    }

    @Transactional
    public CategorieResponse creer(CategorieRequest requete) {
        String nom = requete.nom().trim();
        if (categorieRepository.existsByNomIgnoreCase(nom)) {
            throw new ConflictException("Une catégorie nommée « " + nom + " » existe déjà");
        }
        Categorie categorie = new Categorie(nom, nettoyer(requete.description()));
        return CategorieMapper.toResponse(categorieRepository.save(categorie));
    }

    @Transactional
    public CategorieResponse modifier(Long id, CategorieRequest requete) {
        Categorie categorie = chercher(id);
        String nom = requete.nom().trim();
        if (categorieRepository.existsByNomIgnoreCaseAndIdNot(nom, id)) {
            throw new ConflictException("Une catégorie nommée « " + nom + " » existe déjà");
        }
        categorie.setNom(nom);
        categorie.setDescription(nettoyer(requete.description()));
        return CategorieMapper.toResponse(categorie);
    }

    @Transactional
    public void supprimer(Long id) {
        Categorie categorie = chercher(id);
        if (produitRepository.existsByCategorieId(id)) {
            throw new ConflictException("Impossible de supprimer la catégorie « " + categorie.getNom()
                    + " » : des produits y sont rattachés");
        }
        categorieRepository.delete(categorie);
    }

    private Categorie chercher(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable (id=" + id + ")"));
    }

    private String nettoyer(String texte) {
        return (texte == null || texte.isBlank()) ? null : texte.trim();
    }
}
