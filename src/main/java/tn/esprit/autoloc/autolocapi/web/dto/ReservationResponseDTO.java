package tn.esprit.autoloc.autolocapi.web.dto;

import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import java.time.LocalDate;

public record ReservationResponseDTO(Long idReservation, LocalDate dateDebut, LocalDate dateFin,
                                     StatutReservation statut, Long clientId, Long vehiculeId) {
}

