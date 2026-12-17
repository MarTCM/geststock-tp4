package ma.ensmr.geststock.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Format unique de toutes les réponses d'erreur de l'API.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldErrorDetail> details) {
}
