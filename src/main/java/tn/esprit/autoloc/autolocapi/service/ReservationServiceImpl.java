package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.ReservationMapper;
import tn.esprit.autoloc.autolocapi.repository.IClientRepository;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;
import tn.esprit.autoloc.autolocapi.web.dto.ContratRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponse;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;

    @Override
    @Transactional
    public ReservationResponse create(ReservationRequest request) {
        Reservation entite = reservationMapper.toEntity(
                request, findClient(request.clientId()), findVehicule(request.vehiculeId()));
        return reservationMapper.toResponse(reservationRepository.saveAndFlush(entite));
    }

    @Override
    public ReservationResponse findById(Long id) {
        return reservationMapper.toResponse(getOrThrow(id));
    }

    @Override
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation existant = getOrThrow(id);
        reservationMapper.updateEntity(
                request, existant, findClient(request.clientId()), findVehicule(request.vehiculeId()));
        return reservationMapper.toResponse(reservationRepository.saveAndFlush(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
        reservationRepository.flush();
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = getOrThrow(idReservation);
        Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException("Client", nom + " " + prenom));
        reservation.setClient(client);
        Reservation saved = reservationRepository.saveAndFlush(reservation);
        return toReservationDTO(saved);
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        ReservationRequest reservationRequest = requestDTO.getReservation();
        if (reservationRequest == null) {
            reservationRequest = new ReservationRequest(requestDTO.getDateDebut(), requestDTO.getDateFin(),
                    requestDTO.getStatut(), requestDTO.getClientId(), requestDTO.getVehiculeId());
        }

        Reservation reservation = reservationMapper.toEntity(reservationRequest,
                findClient(reservationRequest.clientId()), findVehicule(reservationRequest.vehiculeId()));
        reservation = reservationRepository.saveAndFlush(reservation);

        ContratRequest contratRequest = requestDTO.getContrat();
        if (contratRequest == null) {
            contratRequest = new ContratRequest(requestDTO.getDateSignature(),
                    requestDTO.getMontantTotal(), requestDTO.getValide(), reservation.getIdReservation(), null);
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(contratRequest.dateSignature());
        contrat.setMontantTotal(contratRequest.montantTotal());
        contrat.setValide(contratRequest.valide());
        contrat.setReservation(reservation);
        contrat.setPaiements(new ArrayList<>());
        contratRepository.saveAndFlush(contrat);

        return toReservationDTO(reservation);
    }

    @Override
    public List<ReservationResponse> findReservationsClientVehiculeByDateFin(String nom, String prenom,
                                                                              String immatriculation,
                                                                              LocalDate dateDebut,
                                                                              LocalDate dateFin) {
        return reservationRepository.findReservationsByClientVehiculeAndDateFinBetween(
                        nom, prenom, immatriculation, dateDebut, dateFin)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    private ReservationResponseDTO toReservationDTO(Reservation reservation) {
        return new ReservationResponseDTO(reservation.getIdReservation(), reservation.getDateDebut(),
                reservation.getDateFin(), reservation.getStatut(), reservation.getClient().getIdClient(),
                reservation.getVehicule().getIdVehicule());
    }

    private Reservation getOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Client findClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
    }
    private Vehicule findVehicule(Long vehiculeId) {
        return vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));
    }
}
