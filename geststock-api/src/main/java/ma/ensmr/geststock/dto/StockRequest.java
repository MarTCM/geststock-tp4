package ma.ensmr.geststock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Corps JSON de l'ajustement du stock (PATCH).
 */
public record StockRequest(

        @NotNull(message = "La quantité est obligatoire")
        @Min(value = 0, message = "La quantité ne peut pas être négative")
        Integer quantite) {
}
