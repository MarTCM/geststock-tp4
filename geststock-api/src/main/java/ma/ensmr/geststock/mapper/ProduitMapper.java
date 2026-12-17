package ma.ensmr.geststock.mapper;

import ma.ensmr.geststock.dto.ProduitRequest;
import ma.ensmr.geststock.dto.ProduitResponse;
import ma.ensmr.geststock.entity.Categorie;
import ma.ensmr.geststock.entity.Produit;

/**
 * Conversion entre l'entité Produit et ses objets de transfert.
 */
public final class ProduitMapper {

    private ProduitMapper() {
    }

    public static ProduitResponse toResponse(Produit produit) {
        return new ProduitResponse(
                produit.getId(),
                produit.getReference(),
                produit.getNom(),
                produit.getDescription(),
                produit.getPrix(),
                produit.getQuantite(),
                produit.getDateCreation(),
                CategorieMapper.toResponse(produit.getCategorie()));
    }

    /**
     * Recopie les données de la requête dans l'entité (création ou modification).
     * La référence est fournie déjà normalisée par le service.
     */
    public static void copier(ProduitRequest requete, String reference,
                              Categorie categorie, Produit cible) {
        cible.setReference(reference);
        cible.setNom(requete.nom().trim());
        cible.setDescription(requete.description() == null || requete.description().isBlank()
                ? null : requete.description().trim());
        cible.setPrix(requete.prix());
        cible.setQuantite(requete.quantite());
        cible.setCategorie(categorie);
    }
}
