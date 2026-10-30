package tn.esprit.autoloc.autolocapi.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(int statut, String message, String horodatage, List<FieldViolation> erreurs) {

    public record FieldViolation(String champ, String message) {
    }
}