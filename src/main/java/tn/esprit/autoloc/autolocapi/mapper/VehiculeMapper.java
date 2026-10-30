package tn.esprit.autoloc.autolocapi.mapper;

import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementResponse;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeRequest;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehiculeMapper {

    private final EquipementMapper equipementMapper;

    public Vehicule toEntity(VehiculeRequest request, Agence agence, List<Equipement> equipements) {
        Vehicule vehicule = new Vehicule();
        updateEntity(request, vehicule, agence, equipements);
        return vehicule;
    }

    /** Si equipements vaut null, la liste d'equipements existante est conservee. */
    public void updateEntity(VehiculeRequest request, Vehicule vehicule, Agence agence,
                             List<Equipement> equipements) {
        vehicule.setImmatriculation(request.immatriculation());
        vehicule.setMarque(request.marque());
        vehicule.setModele(request.modele());
        vehicule.setCategorie(request.categorie());
        vehicule.setTarifJournalier(request.tarifJournalier());
        vehicule.setStatut(request.statut());
        vehicule.setAgence(agence);
        if (equipements != null) {
            vehicule.getEquipements().clear();
            vehicule.getEquipements().addAll(equipements);
        }
    }

    public VehiculeResponse toResponse(Vehicule vehicule) {
        Long agenceId = vehicule.getAgence() != null ? vehicule.getAgence().getIdAgence() : null;
        List<EquipementResponse> equipements = vehicule.getEquipements().stream()
                .map(equipementMapper::toResponse)
                .toList();
        return new VehiculeResponse(vehicule.getIdVehicule(), vehicule.getImmatriculation(),
                vehicule.getMarque(), vehicule.getModele(), vehicule.getCategorie(),
                vehicule.getTarifJournalier(), vehicule.getStatut(), agenceId, equipements);
    }
}
