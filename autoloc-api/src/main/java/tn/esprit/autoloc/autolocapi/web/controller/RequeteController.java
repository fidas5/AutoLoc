package tn.esprit.autoloc.autolocapi.web.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.dto.*;
import tn.esprit.autoloc.autolocapi.service.RequeteService;

@RestController
@RequestMapping("/requetes")
@RequiredArgsConstructor
@Tag(name = "Requêtes métier", description = "Trois requêtes keyword et quatre requêtes JPQL")
public class RequeteController {
    private final RequeteService service;

    @GetMapping("/keyword/contrats-client")
    @Operation(summary = "K1 - Contrats par nom et prénom du client")
    public List<ContratResponseDTO> contratsClient(@RequestParam String nom, @RequestParam String prenom) {
        return service.contratsClient(nom, prenom);
    }

    @GetMapping("/keyword/reservations-client-vehicule")
    @Operation(summary = "K2 - Réservations par client, véhicule et fin entre deux dates", description = "Bornes inclusives, tri par date de fin décroissante.")
    public List<ReservationResponseDTO> reservations(@RequestParam Long clientId, @RequestParam Long vehiculeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.reservationsClient(clientId, vehiculeId, debut, fin);
    }

    @GetMapping("/keyword/agences-montant")
    @Operation(summary = "K3 - Agences ayant un contrat de montant strictement supérieur au seuil")
    public List<AgenceResponseDTO> agences(@RequestParam BigDecimal montant) { return service.agencesMontant(montant); }

    @GetMapping("/jpql/vehicules-disponibles")
    @Operation(summary = "J1 - Véhicules disponibles par ville, catégorie et période", description = "Dates inclusives. Les réservations annulées sont ignorées.")
    public List<VehiculeResponseDTO> disponibles(@RequestParam String ville, @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.disponibles(ville, categorie, debut, fin);
    }

    @GetMapping("/jpql/chiffre-affaires")
    @Operation(summary = "J2 - Somme des montants des contrats par agence", description = "Inclut les agences sans contrat avec un total de zéro.")
    public List<ChiffreAffairesDTO> chiffreAffaires() { return service.chiffreAffaires(); }

    @GetMapping("/jpql/contrats-echeance")
    @Operation(summary = "J3 - Contrats arrivant à échéance sous N heures", description = "Contrats valides, réservations confirmées. Échéance à minuit de dateFin (Africa/Tunis), modèle LocalDate. N entre 1 et 8760.")
    public List<ContratResponseDTO> echeances(@RequestParam int heures) { return service.echeances(heures); }

    @GetMapping("/jpql/top-clients")
    @Operation(summary = "J4 - Top 5 clients par nombre de réservations", description = "Tous statuts. Égalités départagées par identifiant croissant. Clients sans réservation exclus.")
    public List<ClientReservationsDTO> topClients() { return service.topClients(); }
}
