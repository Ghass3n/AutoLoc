package tn.esprit.autoloc.autolocapi.mapper;

import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.domain.Employe;
import tn.esprit.autoloc.autolocapi.web.dto.EmployeRequest;
import tn.esprit.autoloc.autolocapi.web.dto.EmployeResponse;
import org.springframework.stereotype.Component;

@Component
public class EmployeMapper {

    public Employe toEntity(EmployeRequest request, Agence agence) {
        Employe employe = new Employe();
        updateEntity(request, employe, agence);
        return employe;
    }

    public void updateEntity(EmployeRequest request, Employe employe, Agence agence) {
        employe.setNom(request.nom());
        employe.setPrenom(request.prenom());
        employe.setRole(request.role());
        employe.setAgence(agence);
    }

    public EmployeResponse toResponse(Employe employe) {
        Long agenceId = employe.getAgence() != null ? employe.getAgence().getIdAgence() : null;
        return new EmployeResponse(employe.getIdEmploye(), employe.getNom(), employe.getPrenom(),
                employe.getRole(), agenceId);
    }
}
