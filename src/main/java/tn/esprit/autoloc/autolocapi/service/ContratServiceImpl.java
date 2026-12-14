package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.ContratMapper;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.web.dto.ContratDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ContratRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ContratResponse;
import tn.esprit.autoloc.autolocapi.web.dto.PaiementResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    @Transactional
    public ContratResponse create(ContratRequest request) {
        Contrat entite = contratMapper.toEntity(request, findReservation(request.reservationId()));
        return contratMapper.toResponse(contratRepository.saveAndFlush(entite));
    }

    @Override
    public ContratResponse findById(Long id) {
        return contratMapper.toResponse(getOrThrow(id));
    }

    @Override
    public List<ContratResponse> findAll() {
        return contratRepository.findAll().stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ContratResponse update(Long id, ContratRequest request) {
        Contrat existant = getOrThrow(id);
        contratMapper.updateEntity(request, existant, findReservation(request.reservationId()));
        return contratMapper.toResponse(contratRepository.saveAndFlush(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
        contratRepository.flush();
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("dateSignature, dateDebut et dateFin sont obligatoires");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit etre posterieure ou egale a la date de debut");
        }
        Reservation reservation = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", dateDebut + " - " + dateFin));

        Contrat contrat = reservation.getContrat();
        if (contrat == null) {
            contrat = new Contrat();
            contrat.setPaiements(new ArrayList<>());
        }
        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
        BigDecimal montant = reservation.getVehicule().getTarifJournalier()
                .multiply(BigDecimal.valueOf(jours));
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montant);
        contrat.setValide(true);
        contrat.setReservation(reservation);

        Contrat saved = contratRepository.saveAndFlush(contrat);
        List<PaiementResponse> paiements = saved.getPaiements().stream()
                .map(p -> new PaiementResponse(p.getIdPaiement(), p.getMontant(), p.getDatePaiement(),
                        p.getModePaiement(), p.getContrat().getIdContrat()))
                .toList();
        return new ContratDTO(saved.getIdContrat(), saved.getDateSignature(), saved.getMontantTotal(),
                saved.isValide(), reservation.getIdReservation(), paiements);
    }

    @Override
    public List<ContratResponse> findContratsByClient(String nom, String prenom) {
        return contratRepository.findContratsByClientNomAndPrenom(nom, prenom).stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    @Override
    public List<ContratResponse> findContratsEcheanceSousNHeures(int heures) {
        if (heures < 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit etre positif");
        }
        LocalDate dateDebut = LocalDate.now();
        long jours = (long) Math.ceil(heures / 24.0d);
        LocalDate dateFin = dateDebut.plusDays(jours);
        return contratRepository.findContratsByDateFinReservationBetween(dateDebut, dateFin).stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    private Contrat getOrThrow(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private Reservation findReservation(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
    }
}
