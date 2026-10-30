package tn.esprit.autoloc.autolocapi.web.dto;

import tn.esprit.autoloc.autolocapi.domain.RoleEmploye;

public record EmployeResponse(Long idEmploye, String nom, String prenom, RoleEmploye role, Long agenceId) {
}