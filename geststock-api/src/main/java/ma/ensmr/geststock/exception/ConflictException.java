package ma.ensmr.geststock.exception;

/**
 * Levée lorsqu'une opération viole une règle métier d'unicité ou d'intégrité (HTTP 409).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
