package tn.esprit.autoloc.autolocapi.web.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.autolocapi.dto.ReservationRequestDTO;
import tn.esprit.autoloc.autolocapi.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.dto.ReservationWithContratRequestDTO;

import tn.esprit.autoloc.autolocapi.service.IReservationService;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final IReservationService reservationService;

    public ReservationController(
            @Qualifier("reservationServiceCore")
            IReservationService reservationService) {

        this.reservationService = reservationService;
    }

    // =========================
    // CREATE
    // =========================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(
            @Valid @RequestBody ReservationRequestDTO dto) {

        return reservationService.create(dto);
    }

    // =========================
    // GET BY ID
    // =========================

    @GetMapping("/{id}")
    public ReservationResponseDTO findById(
            @PathVariable Long id) {

        return reservationService.findById(id);
    }

    // =========================
    // GET ALL
    // =========================

    @GetMapping
    public List<ReservationResponseDTO> findAll() {

        return reservationService.findAll();
    }

    // =========================
    // UPDATE
    // =========================

    @PutMapping("/{id}")
    public ReservationResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequestDTO dto) {

        return reservationService.update(id, dto);
    }

    // =========================
    // DELETE
    // =========================

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {

        reservationService.deleteById(id);
    }

    // ==========================================
    // AFFECTATION 1 : RESERVATION A CLIENT
    // ==========================================

    @PutMapping("/{idReservation}/affecter-client")
    public ReservationResponseDTO affecterReservationAClient(
            @PathVariable Long idReservation,
            @RequestParam String nom,
            @RequestParam String prenom) {

        return reservationService.affecterReservationAClient(
                idReservation,
                nom,
                prenom
        );
    }

    // ==========================================
    // AFFECTATION 5 : CREER RESERVATION ET CONTRAT
    // ==========================================

    @PostMapping("/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody
            ReservationWithContratRequestDTO requestDTO) {

        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }
}