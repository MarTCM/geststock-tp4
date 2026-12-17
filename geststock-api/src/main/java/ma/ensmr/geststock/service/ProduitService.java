package ma.ensmr.geststock.service;

import ma.ensmr.geststock.dto.ProduitRequest;
import ma.ensmr.geststock.dto.ProduitResponse;
import ma.ensmr.geststock.entity.Categorie;
import ma.ensmr.geststock.entity.Produit;
import ma.ensmr.geststock.exception.ConflictException;
import ma.ensmr.geststock.exception.ResourceNotFoundException;
import ma.ensmr.geststock.mapper.ProduitMapper;
import ma.ensmr.geststock.repository.CategorieRepository;
import ma.ensmr.geststock.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logique métier de gestion des produits.
 * Toutes les méthodes sont en lecture seule, sauf celles annotées @Transactional.
 */
@Service
@Transactional(readOnly = true)
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;

    public ProduitService(ProduitRepository produitRepository, CategorieRepository categorieRepository) {
        this.produitRepository = produitRepository;
        this.categorieRepository = categorieRepository;
    }

    public List<ProduitResponse> lister(String nom, Long categorieId) {
        String filtre = (nom == null) ? "" : nom.trim();
        List<Produit> produits = (categorieId == null)
                ? produitRepository.findByNomContainingIgnoreCaseOrderByNomAsc(filtre)
                : produitRepository.findByNomContainingIgnoreCaseAndCategorieIdOrderByNomAsc(
                filtre, categorieId);
        return produits.stream().map(ProduitMapper::toResponse).toList();
    }

    public List<ProduitResponse> stockFaible(int seuil) {
        return produitRepository.findStockFaible(seuil).stream()
                .map(ProduitMapper::toResponse)
                .toList();
    }

    public ProduitResponse trouver(Long id) {
        return ProduitMapper.toResponse(chercher(id));
    }

    @Transactional
    public ProduitResponse creer(ProduitRequest requete) {
        String reference = normaliser(requete.reference());
        if (produitRepository.existsByReferenceIgnoreCase(reference)) {
            throw new ConflictException(
                    "Un produit avec la référence « " + reference + " » existe déjà");
        }
        Categorie categorie = chercherCategorie(requete.categorieId());

        Produit produit = new Produit();
        ProduitMapper.copier(requete, reference, categorie, produit);
        return ProduitMapper.toResponse(produitRepository.save(produit));
    }

    @Transactional
    public ProduitResponse modifier(Long id, ProduitRequest requete) {
        Produit produit = chercher(id);
        String reference = normaliser(requete.reference());
        if (produitRepository.existsByReferenceIgnoreCaseAndIdNot(reference, id)) {
            throw new ConflictException(
                    "Un autre produit utilise déjà la référence « " + reference + " »");
        }
        Categorie categorie = chercherCategorie(requete.categorieId());

        // L'entité est « gérée » : Hibernate enregistre les changements à la fin de la transaction
        ProduitMapper.copier(requete, reference, categorie, produit);
        return ProduitMapper.toResponse(produit);
    }

    @Transactional
    public ProduitResponse ajusterStock(Long id, int quantite) {
        Produit produit = chercher(id);
        produit.setQuantite(quantite);
        return ProduitMapper.toResponse(produit);
    }

    @Transactional
    public void supprimer(Long id) {
        if (!produitRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produit introuvable (id=" + id + ")");
        }
        produitRepository.deleteById(id);
    }

    private Produit chercher(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable (id=" + id + ")"));
    }

    private Categorie chercherCategorie(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable (id=" + id + ")"));
    }

    private String normaliser(String reference) {
        return reference.trim().toUpperCase();
    }
}
