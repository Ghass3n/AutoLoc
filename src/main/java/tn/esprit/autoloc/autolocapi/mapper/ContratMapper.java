package tn.esprit.autoloc.autolocapi.mapper;

import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.web.dto.ContratRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ContratResponse;
import tn.esprit.autoloc.autolocapi.web.dto.PaiementRequest;
import tn.esprit.autoloc.autolocapi.web.dto.PaiementResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public Contrat toEntity(ContratRequest request, Reservation reservation) {
        Contrat contrat = new Contrat();
        updateEntity(request, contrat, reservation);
        return contrat;
    }

    /**
     * Si request.paiements() vaut null, les paiements existants sont conserves.
     * Sinon la liste est remplacee (orphanRemoval supprime les anciens).
     */
    public void updateEntity(ContratRequest request, Contrat contrat, Reservation reservation) {
        contrat.setDateSignature(request.dateSignature());
        contrat.setMontantTotal(request.montantTotal());
        contrat.setValide(request.valide());
        contrat.setReservation(reservation);
        if (request.paiements() != null) {
            contrat.getPaiements().clear();
            for (PaiementRequest paiement : request.paiements()) {
                contrat.getPaiements().add(paiementMapper.toEntity(paiement, contrat));
            }
        }
    }

    public ContratResponse toResponse(Contrat contrat) {
        List<PaiementResponse> paiements = contrat.getPaiements().stream()
                .map(paiementMapper::toResponse)
                .toList();
        return new ContratResponse(contrat.getIdContrat(), contrat.getDateSignature(),
                contrat.getMontantTotal(), contrat.isValide(),
                contrat.getReservation().getIdReservation(), paiements);
    }
}
