package tn.esprit.autoloc.autolocapi.web.controller;

import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.web.dto.ApiError;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Gestion centralisee des erreurs pour l'ensemble des controleurs. */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 404 : ressource ou element lie introuvable. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ResourceNotFoundException e) {
        return build(HttpStatus.NOT_FOUND.value(), e.getMessage(), null);
    }

    /** 400 : regle metier violee. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> badRequest(IllegalArgumentException e) {
        return build(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null);
    }

    /** 400 : echec de @Valid sur un corps de requete. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        List<ApiError.FieldViolation> erreurs = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiError.FieldViolation(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return build(HttpStatus.BAD_REQUEST.value(), "Donnees invalides", erreurs);
    }

    /** 400 : contraintes violees hors corps de requete. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> constraintViolation(ConstraintViolationException e) {
        List<ApiError.FieldViolation> erreurs = e.getConstraintViolations().stream()
                .map(v -> new ApiError.FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return build(HttpStatus.BAD_REQUEST.value(), "Donnees invalides", erreurs);
    }

    /** 400 : JSON mal forme, date illisible ou valeur d'enumeration inconnue. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException e) {
        return build(HttpStatus.BAD_REQUEST.value(),
                "Corps de requete illisible : JSON mal forme, date invalide (format AAAA-MM-JJ) "
                        + "ou valeur d'enumeration inconnue", null);
    }

    /** 400 : identifiant de chemin du mauvais type (ex. /agences/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> typeMismatch(MethodArgumentTypeMismatchException e) {
        return build(HttpStatus.BAD_REQUEST.value(),
                "Parametre '" + e.getName() + "' invalide : valeur '" + e.getValue() + "'", null);
    }

    /** 409 : doublon (unique) ou suppression d'un element encore reference. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> conflict(DataIntegrityViolationException e) {
        log.warn("Violation d'integrite : {}", e.getMostSpecificCause().getMessage());
        return build(HttpStatus.CONFLICT.value(),
                "Operation impossible : valeur deja existante ou element encore reference", null);
    }

    /**
     * Filet de securite : les erreurs MVC standard (405, 415...) gardent leur statut,
     * tout le reste devient une erreur 500 sans fuite de details internes.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception e) {
        if (e instanceof ErrorResponse er) {
            String detail = er.getBody().getDetail();
            return build(er.getStatusCode().value(), detail != null ? detail : "Requete invalide", null);
        }
        log.error("Erreur inattendue", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erreur interne du serveur", null);
    }

    private ResponseEntity<ApiError> build(int status, String message, List<ApiError.FieldViolation> erreurs) {
        ApiError body = new ApiError(status, message, LocalDateTime.now().toString(), erreurs);
        return ResponseEntity.status(status).body(body);
    }
}
