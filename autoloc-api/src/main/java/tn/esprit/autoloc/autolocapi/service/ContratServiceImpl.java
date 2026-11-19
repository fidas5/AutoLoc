package tn.esprit.autoloc.autolocapi.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Reservation;

import tn.esprit.autoloc.autolocapi.dto.ContratDTO;
import tn.esprit.autoloc.autolocapi.dto.ContratRequestDTO;
import tn.esprit.autoloc.autolocapi.dto.ContratResponseDTO;

import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.ContratMapper;

import tn.esprit.autoloc.autolocapi.repository.IContratRepository;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;

// Decorator Pattern
import tn.esprit.autoloc.autolocapi.service.decorator.Location;
import tn.esprit.autoloc.autolocapi.service.decorator.LocationSimple;
import tn.esprit.autoloc.autolocapi.service.decorator.GPSDecorator;
import tn.esprit.autoloc.autolocapi.service.decorator.AssuranceDecorator;
import tn.esprit.autoloc.autolocapi.service.decorator.AssistanceDecorator;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    // ==============================
    // CREATE
    // ==============================

    @Override
    @Transactional
    public ContratResponseDTO create(ContratRequestDTO dto) {

        BigDecimal montantFinal = calculerMontantAvecOptions(dto);

        Contrat contrat = contratMapper.toEntity(dto);

        contrat.setMontantTotal(montantFinal);

        Contrat saved = contratRepository.save(contrat);

        return contratMapper.toResponseDTO(saved);
    }

    // ==============================
    // READ BY ID
    // ==============================

    @Override
    @Transactional(readOnly = true)
    public ContratResponseDTO findById(Long id) {

        Contrat contrat = rechercherContrat(id);

        return contratMapper.toResponseDTO(contrat);
    }

    // ==============================
    // READ ALL
    // ==============================

    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> findAll() {

        return contratRepository.findAll()
                .stream()
                .map(contratMapper::toResponseDTO)
                .toList();
    }

    // ==============================
    // UPDATE
    // ==============================

    @Override
    @Transactional
    public ContratResponseDTO update(
            Long id,
            ContratRequestDTO dto) {

        Contrat existant = rechercherContrat(id);

        BigDecimal montantFinal = calculerMontantAvecOptions(dto);

        existant.setDateSignature(dto.getDateSignature());
        existant.setMontantTotal(montantFinal);
        existant.setValide(dto.isValide());

        Contrat updated = contratRepository.save(existant);

        return contratMapper.toResponseDTO(updated);
    }

    // ==============================
    // DELETE
    // ==============================

    @Override
    @Transactional
    public void deleteById(Long id) {

        Contrat existant = rechercherContrat(id);

        contratRepository.delete(existant);
    }

    // =====================================
    // AFFECTATION 4 : CONTRAT A RESERVATION
    // =====================================

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(
            LocalDate dateSignature,
            LocalDate dateDebut,
            LocalDate dateFin) {

        // 1. Vérifier les paramètres
        if (dateSignature == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException(
                    "Toutes les dates sont obligatoires"
            );
        }

        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être antérieure à la date de début"
            );
        }

        // 2. Rechercher le contrat par date de signature
        List<Contrat> contrats =
                contratRepository.findAllByDateSignature(dateSignature);

        if (contrats.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucun contrat trouvé pour la date : " + dateSignature
            );
        }

        if (contrats.size() > 1) {
            throw new IllegalArgumentException(
                    "Plusieurs contrats possèdent la date : " + dateSignature
            );
        }

        Contrat contrat = contrats.get(0);

        // 3. Rechercher la réservation par ses dates
        List<Reservation> reservations =
                reservationRepository.findAllByDateDebutAndDateFin(
                        dateDebut,
                        dateFin
                );

        if (reservations.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucune réservation trouvée pour ces dates"
            );
        }

        if (reservations.size() > 1) {
            throw new IllegalArgumentException(
                    "Plusieurs réservations possèdent ces dates"
            );
        }

        Reservation reservation = reservations.get(0);

        // 4. Vérifier si le contrat appartient déjà
        // à une autre réservation
        if (contrat.getReservation() != null
                && !contrat.getReservation().getId()
                .equals(reservation.getId())) {

            throw new IllegalArgumentException(
                    "Ce contrat est déjà affecté à une autre réservation"
            );
        }

        // 5. Vérifier si la réservation possède
        // déjà un autre contrat
        if (reservation.getContrat() != null
                && !reservation.getContrat().getId()
                .equals(contrat.getId())) {

            throw new IllegalArgumentException(
                    "Cette réservation possède déjà un autre contrat"
            );
        }

        // 6. Affecter le contrat à la réservation
        reservation.setContrat(contrat);

        // 7. Synchroniser la relation bidirectionnelle
        contrat.setReservation(reservation);

        // 8. Enregistrer le côté propriétaire
        reservationRepository.save(reservation);

        // 9. Retourner le DTO demandé
        return contratMapper.toContratDTO(contrat);
    }

    // ==============================
    // RECHERCHER CONTRAT
    // ==============================

    private Contrat rechercherContrat(Long id) {

        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contrat", id));
    }

    // ==============================
    // VALIDATION DU MONTANT
    // ==============================

    private void verifierMontant(BigDecimal montant) {

        if (montant != null
                && montant.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Le montant du contrat ne peut pas être négatif"
            );
        }
    }

    // ==============================
    // DECORATOR PATTERN
    // ==============================

    private BigDecimal calculerMontantAvecOptions(
            ContratRequestDTO dto) {

        if (dto.getMontantTotal() == null) {
            throw new IllegalArgumentException(
                    "Le montant de base est obligatoire"
            );
        }

        verifierMontant(dto.getMontantTotal());

        Location location =
                new LocationSimple(dto.getMontantTotal());

        if (dto.isGps()) {
            location = new GPSDecorator(location);
        }

        if (dto.isAssurance()) {
            location = new AssuranceDecorator(location);
        }

        if (dto.isAssistance()) {
            location = new AssistanceDecorator(location);
        }

        return location.calculerPrix();
    }
}