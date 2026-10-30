package tn.esprit.autoloc.autolocapi.web.dto;

import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ReservationRequest(
        @NotNull(message = "La date de debut est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        @NotNull(message = "Le statut est obligatoire")
        StatutReservation statut,

        @NotNull(message = "Le client est obligatoire")
        Long clientId,

        @NotNull(message = "Le vehicule est obligatoire")
        Long vehiculeId) {

    @JsonIgnore
    @AssertTrue(message = "La date de fin doit etre posterieure ou egale a la date de debut")
    public boolean isDateFinValide() {
        return dateDebut == null || dateFin == null || !dateFin.isBefore(dateDebut);
    }
}