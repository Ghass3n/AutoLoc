package tn.esprit.autoloc.autolocapi.web.dto;

import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import java.time.LocalDate;

public class ReservationWithContratRequestDTO {
    private ReservationRequest reservation;
    private ContratRequest contrat;
    private ReservationRequest reservationRequest;
    private ContratRequest contratRequest;

    public ReservationWithContratRequestDTO() {}

    public ReservationWithContratRequestDTO(ReservationRequest reservation, ContratRequest contrat) {
        this.reservation = reservation;
        this.contrat = contrat;
    }

    public ReservationRequest getReservation() {
        return reservation != null ? reservation : reservationRequest;
    }
    public void setReservation(ReservationRequest reservation) { this.reservation = reservation; }
    public ContratRequest getContrat() {
        return contrat != null ? contrat : contratRequest;
    }
    public void setContrat(ContratRequest contrat) { this.contrat = contrat; }
    public ReservationRequest getReservationRequest() { return reservationRequest != null ? reservationRequest : reservation; }
    public void setReservationRequest(ReservationRequest reservationRequest) { this.reservationRequest = reservationRequest; }
    public ContratRequest getContratRequest() { return contratRequest != null ? contratRequest : contrat; }
    public void setContratRequest(ContratRequest contratRequest) { this.contratRequest = contratRequest; }

    // Also accept a flattened JSON representation.
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;
    private Long clientId;
    private Long vehiculeId;
    private LocalDate dateSignature;
    private java.math.BigDecimal montantTotal;
    private Boolean valide;

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public Long getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Long vehiculeId) { this.vehiculeId = vehiculeId; }
    public LocalDate getDateSignature() { return dateSignature; }
    public void setDateSignature(LocalDate dateSignature) { this.dateSignature = dateSignature; }
    public java.math.BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(java.math.BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public Boolean getValide() { return valide; }
    public void setValide(Boolean valide) { this.valide = valide; }
}

