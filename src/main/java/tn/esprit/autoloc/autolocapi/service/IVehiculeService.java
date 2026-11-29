package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.VehiculeRequest;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeResponse;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;
import java.util.List;

public interface IVehiculeService {
    VehiculeResponse create(VehiculeRequest request);

    VehiculeResponse findById(Long id);

    List<VehiculeResponse> findAll();

    VehiculeResponse update(Long id, VehiculeRequest request);

    void deleteById(Long id);

    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
}