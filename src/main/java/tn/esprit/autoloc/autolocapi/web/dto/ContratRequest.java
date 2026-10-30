package tn.esprit.autoloc.autolocapi.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContratRequest(
        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire")
        @PositiveOrZero(message = "Le montant total ne peut pas etre negatif")
        @Digits(integer = 8, fraction = 2, message = "Le montant total accepte 8 chiffres et 2 decimales au maximum")
        BigDecimal montantTotal,

        @NotNull(message = "Le champ valide est obligatoire")
        Boolean valide,

        @NotNull(message = "La reservation est obligatoire")
        Long reservationId,

        List<@Valid @NotNull(message = "Un paiement ne peut pas etre null") PaiementRequest> paiements) {
}