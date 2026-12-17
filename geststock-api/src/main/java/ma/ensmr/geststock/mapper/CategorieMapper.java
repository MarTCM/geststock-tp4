package ma.ensmr.geststock.mapper;

import ma.ensmr.geststock.dto.CategorieResponse;
import ma.ensmr.geststock.entity.Categorie;

/**
 * Conversion entre l'entité Categorie et ses objets de transfert.
 */
public final class CategorieMapper {

    private CategorieMapper() {
    }

    public static CategorieResponse toResponse(Categorie categorie) {
        return new CategorieResponse(categorie.getId(), categorie.getNom(), categorie.getDescription());
    }
}
