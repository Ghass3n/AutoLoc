package tn.esprit.autoloc.autolocapi.mapper;

import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponse;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public Reservation toEntity(ReservationRequest request, Client client, Vehicule vehicule) {
        Reservation reservation = new Reservation();
        updateEntity(request, reservation, client, vehicule);
        return reservation;
    }

    public void updateEntity(ReservationRequest request, Reservation reservation,
                             Client client, Vehicule vehicule) {
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setStatut(request.statut());
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
    }

    public ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(reservation.getIdReservation(), reservation.getDateDebut(),
                reservation.getDateFin(), reservation.getStatut(),
                reservation.getClient().getIdClient(), reservation.getVehicule().getIdVehicule());
    }
}
