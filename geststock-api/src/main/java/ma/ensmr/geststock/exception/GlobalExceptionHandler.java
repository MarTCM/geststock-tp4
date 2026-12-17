package ma.ensmr.geststock.exception;

import jakarta.servlet.http.HttpServletRequest;
import ma.ensmr.geststock.dto.ErrorResponse;
import ma.ensmr.geststock.dto.FieldErrorDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Traduit toutes les exceptions en réponses JSON structurées.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> ressourceIntrouvable(ResourceNotFoundException ex,
                                                              HttpServletRequest request) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> conflit(ConflictException ex, HttpServletRequest request) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validationEchouee(MethodArgumentNotValidException ex,
                                                           HttpServletRequest request) {
        List<FieldErrorDetail> details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new FieldErrorDetail(e.getField(), e.getDefaultMessage()))
                .toList();
        return construire(HttpStatus.BAD_REQUEST,
                "Les données envoyées sont invalides", request, details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonIllisible(HttpMessageNotReadableException ex,
                                                       HttpServletRequest request) {
        return construire(HttpStatus.BAD_REQUEST,
                "Le corps de la requête est absent ou n'est pas un JSON valide", request, List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> parametreInvalide(MethodArgumentTypeMismatchException ex,
                                                           HttpServletRequest request) {
        String message = "Le paramètre « " + ex.getName()
                + " » a une valeur invalide : « " + ex.getValue() + " »";
        return construire(HttpStatus.BAD_REQUEST, message, request, List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integriteViolee(DataIntegrityViolationException ex,
                                                         HttpServletRequest request) {
        log.warn("Violation d'intégrité : {}", ex.getMostSpecificCause().getMessage());
        return construire(HttpStatus.CONFLICT,
                "L'opération viole une contrainte d'intégrité de la base de données",
                request, List.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> routeInconnue(NoResourceFoundException ex,
                                                       HttpServletRequest request) {
        return construire(HttpStatus.NOT_FOUND,
                "Aucune ressource ne correspond à cette adresse", request, List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> methodeNonSupportee(HttpRequestMethodNotSupportedException ex,
                                                             HttpServletRequest request) {
        return construire(HttpStatus.METHOD_NOT_ALLOWED,
                "La méthode HTTP " + ex.getMethod() + " n'est pas autorisée sur cette adresse",
                request, List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> typeNonSupporte(HttpMediaTypeNotSupportedException ex,
                                                         HttpServletRequest request) {
        return construire(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Le type de contenu doit être application/json", request, List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> erreurInattendue(Exception ex, HttpServletRequest request) {
        log.error("Erreur inattendue sur {}", request.getRequestURI(), ex);
        return construire(HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue. Veuillez réessayer plus tard.", request, List.of());
    }

    private ResponseEntity<ErrorResponse> construire(HttpStatus statut, String message,
                                                     HttpServletRequest request,
                                                     List<FieldErrorDetail> details) {
        ErrorResponse corps = new ErrorResponse(
                LocalDateTime.now(),
                statut.value(),
                statut.getReasonPhrase(),
                message,
                request.getRequestURI(),
                details);
        return ResponseEntity.status(statut).body(corps);
    }
}
