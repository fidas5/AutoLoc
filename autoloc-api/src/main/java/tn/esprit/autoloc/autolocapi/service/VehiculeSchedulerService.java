package tn.esprit.autoloc.autolocapi.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    @Transactional
    @Scheduled(cron = "*/10 * * * * *")
    public void libererVehicules() {

        LocalDate aujourdHui =
                LocalDate.now(ZoneId.of("Africa/Tunis"));

        List<Reservation> reservations =
                reservationRepository.findByDateFinBeforeAndStatut(
                        aujourdHui,
                        StatutReservation.CONFIRMEE
                );

        for (Reservation reservation : reservations) {

            Vehicule vehicule = reservation.getVehicule();

            reservation.setStatut(StatutReservation.TERMINEE);

            if (vehicule != null) {

                vehicule.setStatut(StatutVehicule.DISPONIBLE);

                log.info("Véhicule {} disponible",
                        vehicule.getId());
            }

            log.info("Réservation {} terminée",
                    reservation.getId());
        }

        log.info("Nombre de locations terminées : {}",
                reservations.size());
    }
}