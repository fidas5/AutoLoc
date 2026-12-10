package tn.esprit.autoloc.autolocapi.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;

public interface IReservationRepository
        extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClient_IdAndVehicule_IdAndDateFinBetweenOrderByDateFinDesc(
            Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin);

    List<Reservation> findAllByDateDebutAndDateFin(
            LocalDate dateDebut,
            LocalDate dateFin
    );

    List<Reservation> findByDateFinBeforeAndStatut(
            LocalDate dateFin,
            StatutReservation statut
    );
}
