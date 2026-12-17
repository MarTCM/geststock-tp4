package ma.ensmr.geststock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corps JSON reçu pour créer ou modifier une catégorie.
 */
public record CategorieRequest(

        @NotBlank(message = "Le nom de la catégorie est obligatoire")
        @Size(min = 2, max = 60, message = "Le nom doit contenir entre 2 et 60 caractères")
        String nom,

        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
        String description) {
}
