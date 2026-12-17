package ma.ensmr.geststock.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Représentation JSON d'un produit renvoyée au client.
 */
public record ProduitResponse(
        Long id,
        String reference,
        String nom,
        String description,
        BigDecimal prix,
        Integer quantite,
        LocalDateTime dateCreation,
        CategorieResponse categorie) {
}
