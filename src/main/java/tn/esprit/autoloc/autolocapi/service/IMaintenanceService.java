package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceResponse;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;
import java.util.List;

public interface IMaintenanceService {
    MaintenanceResponse create(MaintenanceRequest request);

    MaintenanceResponse findById(Long id);

    List<MaintenanceResponse> findAll();

    MaintenanceResponse update(Long id, MaintenanceRequest request);

    void deleteById(Long id);

    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}