package tn.esprit.autoloc.autolocapi.mapper;

import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementRequest;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementResponse;
import org.springframework.stereotype.Component;

@Component
public class EquipementMapper {

    public Equipement toEntity(EquipementRequest request) {
        Equipement equipement = new Equipement();
        updateEntity(request, equipement);
        return equipement;
    }

    public void updateEntity(EquipementRequest request, Equipement equipement) {
        equipement.setLibelle(request.libelle());
    }

    public EquipementResponse toResponse(Equipement equipement) {
        return new EquipementResponse(equipement.getIdEquipement(), equipement.getLibelle());
    }
}
