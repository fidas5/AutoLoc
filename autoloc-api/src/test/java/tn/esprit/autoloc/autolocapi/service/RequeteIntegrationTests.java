package tn.esprit.autoloc.autolocapi.service;

import static org.assertj.core.api.Assertions.*;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.dto.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class RequeteIntegrationTests {
    @Autowired RequeteService service;
    @LocalServerPort int port;

    @Test void contratsParNomEtPrenom() {
        assertThat(service.contratsClient("Ben Ali", "Amine")).extracting(ContratResponseDTO::getId)
                .containsExactlyInAnyOrder(1L, 2L, 4L);
        assertThat(service.contratsClient("Ben Ali", "Autre")).isEmpty();
    }

    @Test void reservationsFiltreesTrieesEtBornesIncluses() {
        assertThat(service.reservationsClient(1L, 1L, LocalDate.of(2030, 1, 15), LocalDate.of(2030, 1, 25)))
                .extracting(ReservationResponseDTO::getId).containsExactly(2L, 1L);
        assertThat(service.reservationsClient(2L, 1L, LocalDate.of(2030, 1, 1), LocalDate.of(2030, 1, 31))).isEmpty();
    }

    @Test void agencesDistinctesEtSeuilStrict() {
        assertThat(service.agencesMontant(new BigDecimal("500"))).extracting(AgenceResponseDTO::getId).containsExactly(1L);
        assertThat(service.agencesMontant(new BigDecimal("1200"))).isEmpty();
    }

    @Test void disponibiliteChevauchementsAnnulationsVilleCategorieEtStatut() {
        for (LocalDate[] periode : new LocalDate[][] {
                {LocalDate.of(2030, 1, 12), LocalDate.of(2030, 1, 13)},
                {LocalDate.of(2030, 1, 10), LocalDate.of(2030, 1, 15)},
                {LocalDate.of(2030, 1, 9), LocalDate.of(2030, 1, 16)},
                {LocalDate.of(2030, 1, 15), LocalDate.of(2030, 1, 16)}}) {
            assertThat(service.disponibles("Tunis", CategorieVehicule.CITADINE, periode[0], periode[1]))
                    .extracting(VehiculeResponseDTO::getId).contains(2L).doesNotContain(1L, 3L, 4L, 5L);
        }
        assertThat(service.disponibles("tunis", CategorieVehicule.CITADINE, LocalDate.of(2030, 1, 16), LocalDate.of(2030, 1, 19)))
                .extracting(VehiculeResponseDTO::getId).containsExactly(1L, 2L, 6L);
    }

    @Test void chiffreAffairesInclutZeroSansMultiplierLesContrats() {
        var result = service.chiffreAffaires();
        assertThat(result).extracting(ChiffreAffairesDTO::agenceId).containsExactly(1L, 2L, 3L);
        assertThat(result.get(0).chiffreAffaires()).isEqualByComparingTo("2300");
        assertThat(result.get(1).chiffreAffaires()).isEqualByComparingTo("500");
        assertThat(result.get(2).chiffreAffaires()).isEqualByComparingTo("0");
    }

    @Test void echeancesRespectentLesHeuresEtLaValidite() {
        LocalDate today = LocalDate.now();
        LocalDateTime now = today.atTime(23, 0);
        assertThat(service.echeances(1, now)).extracting(ContratResponseDTO::getId).containsExactly(4L);
        assertThat(service.echeances(1, today.atTime(22, 0))).isEmpty();
        assertThat(service.echeances(24, today.plusDays(1).atTime(0, 1))).isEmpty();
        assertThatThrownBy(() -> service.echeances(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void topCinqAvecDepartageStableEtTousStatuts() {
        assertThat(service.topClients()).extracting(ClientReservationsDTO::clientId).containsExactly(1L, 2L, 3L, 4L, 5L);
        assertThat(service.topClients()).extracting(ClientReservationsDTO::nombreReservations).containsExactly(3L, 3L, 1L, 1L, 1L);
    }

    @Test void septEndpointsHttpEtValidation() throws Exception {
        for (String path : new String[] {
                "keyword/contrats-client?nom=Ben%20Ali&prenom=Amine",
                "keyword/reservations-client-vehicule?clientId=1&vehiculeId=1&debut=2030-01-15&fin=2030-01-25",
                "keyword/agences-montant?montant=500",
                "jpql/vehicules-disponibles?ville=Tunis&categorie=CITADINE&debut=2030-01-12&fin=2030-01-13",
                "jpql/chiffre-affaires", "jpql/contrats-echeance?heures=24", "jpql/top-clients"}) {
            var response = get(path);
            assertThat(response.statusCode()).as(path).isEqualTo(200);
            assertThat(response.body()).as(path).startsWith("[").isNotEqualTo("[]");
        }
        assertThat(get("jpql/contrats-echeance?heures=0").statusCode()).isEqualTo(400);
        assertThat(get("jpql/contrats-echeance?heures=abc").statusCode()).isEqualTo(400);
        assertThat(get("keyword/contrats-client?nom=&prenom=Amine").statusCode()).isEqualTo(400);
        assertThat(get("jpql/vehicules-disponibles?ville=Tunis&categorie=CITADINE&debut=2030-02-01&fin=2030-01-01").statusCode()).isEqualTo(400);
    }

    private HttpResponse<String> get(String path) throws Exception {
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/requetes/" + path)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }
}
