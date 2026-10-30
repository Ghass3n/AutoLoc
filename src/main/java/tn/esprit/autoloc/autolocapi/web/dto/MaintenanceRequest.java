package tn.esprit.autoloc.autolocapi.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record MaintenanceRequest(
        @NotNull(message = "La date de debut est obligatoire")
        LocalDate dateDebut,

        LocalDate dateFin,

        @Size(max = 500, message = "La description ne doit pas depasser 500 caracteres")
        String description,

        @NotNull(message = "Le vehicule est obligatoire")
        Long vehiculeId) {

    @JsonIgnore
    @AssertTrue(message = "La date de fin doit etre posterieure ou egale a la date de debut")
    public boolean isDateFinValide() {
        return dateDebut == null || dateFin == null || !dateFin.isBefore(dateDebut);
    }
}