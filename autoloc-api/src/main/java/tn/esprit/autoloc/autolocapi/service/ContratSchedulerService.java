package tn.esprit.autoloc.autolocapi.service;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * *", zone = "Africa/Tunis")
    public void verifierContratsEcheance() {

        LocalDate aujourdHui = LocalDate.now();
        LocalDate dateLimite = aujourdHui.plusDays(2);

        List<Contrat> contrats =
                contratRepository
                        .findByValideTrueAndReservation_DateFinBetween(
                                aujourdHui, dateLimite
                        );

        log.info("Nombre de contrats arrivant à échéance : {}",
                contrats.size());

        for (Contrat contrat : contrats) {
            log.info("Contrat {} arrive bientôt à échéance",
                    contrat.getId());
        }
    }
}