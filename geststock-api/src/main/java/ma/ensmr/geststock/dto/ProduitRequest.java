package ma.ensmr.geststock.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Corps JSON reçu pour créer ou modifier un produit.
 */
public record ProduitRequest(

        @NotBlank(message = "La référence est obligatoire")
        @Size(min = 3, max = 30, message = "La référence doit contenir entre 3 et 30 caractères")
        String reference,

        @NotBlank(message = "Le nom du produit est obligatoire")
        @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
        String nom,

        @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
        String description,

        @NotNull(message = "Le prix est obligatoire")
        @DecimalMin(value = "0.01", message = "Le prix doit être supérieur à 0")
        @Digits(integer = 8, fraction = 2, message = "Le prix accepte au maximum 2 décimales")
        BigDecimal prix,

        @NotNull(message = "La quantité est obligatoire")
        @Min(value = 0, message = "La quantité ne peut pas être négative")
        Integer quantite,

        @NotNull(message = "La catégorie est obligatoire")
        Long categorieId) {
}
