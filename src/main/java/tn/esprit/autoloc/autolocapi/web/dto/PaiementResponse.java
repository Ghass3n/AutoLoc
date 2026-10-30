package tn.esprit.autoloc.autolocapi.web.dto;

import tn.esprit.autoloc.autolocapi.domain.ModePaiement;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaiementResponse(Long idPaiement, BigDecimal montant, LocalDate datePaiement,
                               ModePaiement modePaiement, Long contratId) {
}