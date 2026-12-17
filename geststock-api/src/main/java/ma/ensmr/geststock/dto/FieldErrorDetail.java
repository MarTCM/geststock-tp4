package ma.ensmr.geststock.dto;

/**
 * Détail d'une erreur de validation portant sur un champ.
 */
public record FieldErrorDetail(String field, String message) {
}
