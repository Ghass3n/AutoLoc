package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

	@Query("""
			select c
			from Contrat c
			join c.reservation r
			join r.client cl
			where cl.nom = :nom and cl.prenom = :prenom
			""")
	List<Contrat> findContratsByClientNomAndPrenom(@Param("nom") String nom, @Param("prenom") String prenom);

	@Query("""
			select c
			from Contrat c
			join c.reservation r
			where r.dateFin between :dateDebut and :dateFin
			""")
	List<Contrat> findContratsByDateFinReservationBetween(@Param("dateDebut") LocalDate dateDebut,
														  @Param("dateFin") LocalDate dateFin);
}