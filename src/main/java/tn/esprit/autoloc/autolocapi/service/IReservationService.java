package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.ReservationRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponse;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    ReservationResponse create(ReservationRequest request);

    ReservationResponse findById(Long id);

    List<ReservationResponse> findAll();

    ReservationResponse update(Long id, ReservationRequest request);

    void deleteById(Long id);

    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);

    List<ReservationResponse> findReservationsClientVehiculeByDateFin(String nom, String prenom,
                                                                      String immatriculation,
                                                                      LocalDate dateDebut,
                                                                      LocalDate dateFin);
}