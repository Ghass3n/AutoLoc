package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    Optional<Vehicule> findByImmatriculation(String immatriculation);

    @Query("""
            select v
            from Vehicule v
            where v.agence.ville = :ville
              and v.categorie = :categorie
              and v.statut = tn.esprit.autoloc.autolocapi.domain.StatutVehicule.DISPONIBLE
              and not exists (
                select r.idReservation
                from Reservation r
                where r.vehicule = v
                  and r.dateDebut <= :dateFin
                  and r.dateFin >= :dateDebut
              )
            """)
    List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville,
                                            @Param("categorie") CategorieVehicule categorie,
                                            @Param("dateDebut") LocalDate dateDebut,
                                            @Param("dateFin") LocalDate dateFin);
}