package tn.esprit.autoloc.autolocapi.web.dto;

import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import java.time.LocalDate;

public record ReservationResponse(Long idReservation, LocalDate dateDebut, LocalDate dateFin,
                                  StatutReservation statut, Long clientId, Long vehiculeId) {
}