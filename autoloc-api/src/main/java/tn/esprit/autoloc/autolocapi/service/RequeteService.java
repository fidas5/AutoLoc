package tn.esprit.autoloc.autolocapi.service;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.dto.*;
import tn.esprit.autoloc.autolocapi.mapper.*;
import tn.esprit.autoloc.autolocapi.repository.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RequeteService {
    private final IContratRepository contrats;
    private final IReservationRepository reservations;
    private final IAgenceRepository agences;
    private final IVehiculeRepository vehicules;
    private final IClientRepository clients;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    public List<ContratResponseDTO> contratsClient(String nom, String prenom) {
        verifierTexte(nom); verifierTexte(prenom);
        return contrats.findByReservation_Client_NomAndReservation_Client_Prenom(nom.trim(), prenom.trim())
                .stream().map(contratMapper::toResponseDTO).toList();
    }

    public List<ReservationResponseDTO> reservationsClient(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin) {
        verifierPeriode(debut, fin);
        if (clientId <= 0 || vehiculeId <= 0) throw new IllegalArgumentException("Les identifiants doivent être positifs");
        return reservations.findByClient_IdAndVehicule_IdAndDateFinBetweenOrderByDateFinDesc(clientId, vehiculeId, debut, fin)
                .stream().map(reservationMapper::toResponseDTO).toList();
    }

    public List<AgenceResponseDTO> agencesMontant(BigDecimal montant) {
        if (montant.signum() < 0) throw new IllegalArgumentException("Le montant doit être positif ou nul");
        return agences.findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toResponseDTO).toList();
    }

    public List<VehiculeResponseDTO> disponibles(String ville, CategorieVehicule categorie, LocalDate debut, LocalDate fin) {
        verifierTexte(ville); verifierPeriode(debut, fin);
        return vehicules.findDisponibles(ville.trim(), categorie, debut, fin)
                .stream().map(vehiculeMapper::toResponseDTO).toList();
    }

    public List<ChiffreAffairesDTO> chiffreAffaires() { return agences.chiffreAffairesParAgence(); }

    public List<ContratResponseDTO> echeances(int heures) {
        return echeances(heures, LocalDateTime.now(ZoneId.of("Africa/Tunis")));
    }

    // Les LocalDate du modèle représentent une échéance à 00:00, heure de Tunis.
    // Arrondir la borne basse vers le prochain minuit évite d'inclure une échéance passée.
    List<ContratResponseDTO> echeances(int heures, LocalDateTime maintenant) {
        if (heures <= 0 || heures > 8760) throw new IllegalArgumentException("heures doit être compris entre 1 et 8760");
        LocalDate debut = maintenant.toLocalTime().equals(LocalTime.MIDNIGHT)
                ? maintenant.toLocalDate() : maintenant.toLocalDate().plusDays(1);
        LocalDate fin = maintenant.plusHours(heures).toLocalDate();
        if (fin.isBefore(debut)) return List.of();
        return contrats.findEcheances(debut, fin).stream().map(contratMapper::toResponseDTO).toList();
    }

    public List<ClientReservationsDTO> topClients() { return clients.topClients(PageRequest.of(0, 5)); }

    private void verifierTexte(String texte) {
        if (texte == null || texte.isBlank()) throw new IllegalArgumentException("Le texte ne doit pas être vide");
    }

    private void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || fin.isBefore(debut))
            throw new IllegalArgumentException("La fin doit être supérieure ou égale au début");
    }
}
