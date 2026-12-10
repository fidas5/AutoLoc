package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.math.BigDecimal;
import tn.esprit.autoloc.autolocapi.dto.ChiffreAffairesDTO;


import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Agence;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);

    @Query("""
            select new tn.esprit.autoloc.autolocapi.dto.ChiffreAffairesDTO(a.id, a.nom, coalesce(sum(c.montantTotal), 0))
            from Agence a left join a.vehicules v left join v.reservations r left join r.contrat c
            group by a.id, a.nom order by a.id
            """)
    List<ChiffreAffairesDTO> chiffreAffairesParAgence();
}
