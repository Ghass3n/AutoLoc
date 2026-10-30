package tn.esprit.autoloc.autolocapi.mapper;

import tn.esprit.autoloc.autolocapi.domain.Maintenance;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceResponse;
import org.springframework.stereotype.Component;

@Component
public class MaintenanceMapper {

    public Maintenance toEntity(MaintenanceRequest request, Vehicule vehicule) {
        Maintenance maintenance = new Maintenance();
        updateEntity(request, maintenance, vehicule);
        return maintenance;
    }

    public void updateEntity(MaintenanceRequest request, Maintenance maintenance, Vehicule vehicule) {
        maintenance.setDateDebut(request.dateDebut());
        maintenance.setDateFin(request.dateFin());
        maintenance.setDescription(request.description());
        maintenance.setVehicule(vehicule);
    }

    public MaintenanceResponse toResponse(Maintenance maintenance) {
        return new MaintenanceResponse(maintenance.getIdMaintenance(), maintenance.getDateDebut(),
                maintenance.getDateFin(), maintenance.getDescription(),
                maintenance.getVehicule().getIdVehicule());
    }
}
