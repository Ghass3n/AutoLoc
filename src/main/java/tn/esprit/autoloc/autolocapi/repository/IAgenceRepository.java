package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceRevenueDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

	@Query("""
			select distinct a
			from Agence a
			join a.vehicules v
			join v.reservations r
			join r.contrat c
			where c.montantTotal > :montant
			""")
	List<Agence> findAgencesByContratMontantTotalGreaterThan(@Param("montant") BigDecimal montant);

	@Query("""
			select new tn.esprit.autoloc.autolocapi.web.dto.AgenceRevenueDTO(
				a.idAgence,
				a.nom,
				coalesce(sum(c.montantTotal), 0)
			)
			from Agence a
			left join a.vehicules v
			left join v.reservations r
			left join r.contrat c
			group by a.idAgence, a.nom
			""")
	List<AgenceRevenueDTO> findChiffreAffairesParAgence();
}