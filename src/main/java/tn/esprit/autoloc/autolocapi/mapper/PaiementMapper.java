package tn.esprit.autoloc.autolocapi.mapper;

import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Paiement;
import tn.esprit.autoloc.autolocapi.web.dto.PaiementRequest;
import tn.esprit.autoloc.autolocapi.web.dto.PaiementResponse;
import org.springframework.stereotype.Component;

@Component
public class PaiementMapper {

    public Paiement toEntity(PaiementRequest request, Contrat contrat) {
        Paiement paiement = new Paiement();
        paiement.setMontant(request.montant());
        paiement.setDatePaiement(request.datePaiement());
        paiement.setModePaiement(request.modePaiement());
        paiement.setContrat(contrat);
        return paiement;
    }

    public PaiementResponse toResponse(Paiement paiement) {
        return new PaiementResponse(paiement.getIdPaiement(), paiement.getMontant(),
                paiement.getDatePaiement(), paiement.getModePaiement(),
                paiement.getContrat().getIdContrat());
    }
}
