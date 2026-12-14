package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.ContratRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ContratResponse;
import tn.esprit.autoloc.autolocapi.web.dto.ContratDTO;
import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    ContratResponse create(ContratRequest request);

    ContratResponse findById(Long id);

    List<ContratResponse> findAll();

    ContratResponse update(Long id, ContratRequest request);

    void deleteById(Long id);

    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    List<ContratResponse> findContratsByClient(String nom, String prenom);

    List<ContratResponse> findContratsEcheanceSousNHeures(int heures);
}