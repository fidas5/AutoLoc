package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.autolocapi.domain.Contrat;

public interface IContratRepository
        extends JpaRepository<Contrat, Long> {

    List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(String nom, String prenom);

    @Query("""
            select c from Contrat c join c.reservation r
            where c.valide = true and r.statut = tn.esprit.autoloc.autolocapi.domain.StatutReservation.CONFIRMEE
              and r.dateFin between :debut and :fin
            order by r.dateFin, c.id
            """)
    List<Contrat> findEcheances(@Param("debut") LocalDate debut,
                              @Param("fin") LocalDate fin);

    List<Contrat> findAllByDateSignature(
            LocalDate dateSignature
    );

    List<Contrat> findByValideTrueAndReservation_DateFinBetween(
            LocalDate dateDebut,
            LocalDate dateFin
    );
}
