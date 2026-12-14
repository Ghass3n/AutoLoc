package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    @Query("""
            select r
            from Reservation r
            where r.client.nom = :nom
              and r.client.prenom = :prenom
              and r.vehicule.immatriculation = :immatriculation
              and r.dateFin between :dateDebut and :dateFin
            order by r.dateFin desc
            """)
    List<Reservation> findReservationsByClientVehiculeAndDateFinBetween(@Param("nom") String nom,
                                                                         @Param("prenom") String prenom,
                                                                         @Param("immatriculation") String immatriculation,
                                                                         @Param("dateDebut") LocalDate dateDebut,
                                                                         @Param("dateFin") LocalDate dateFin);
}