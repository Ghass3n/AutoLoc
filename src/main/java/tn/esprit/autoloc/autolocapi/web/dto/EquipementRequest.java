package tn.esprit.autoloc.autolocapi.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipementRequest(
        @NotBlank(message = "Le libelle est obligatoire")
        @Size(max = 100, message = "Le libelle ne doit pas depasser 100 caracteres")
        String libelle) {
}