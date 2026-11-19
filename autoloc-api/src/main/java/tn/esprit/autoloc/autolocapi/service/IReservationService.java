package tn.esprit.autoloc.autolocapi.service;

import java.util.List;

import tn.esprit.autoloc.autolocapi.dto.ReservationRequestDTO;
import tn.esprit.autoloc.autolocapi.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.dto.ReservationWithContratRequestDTO;

public interface IReservationService {

    // CRUD

    ReservationResponseDTO create(ReservationRequestDTO dto);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();

    ReservationResponseDTO update(
            Long id,
            ReservationRequestDTO dto
    );

    void deleteById(Long id);

    // Affectation 1 : Réservation à client

    ReservationResponseDTO affecterReservationAClient(
            Long idReservation,
            String nom,
            String prenom
    );

    // Affectation 5 : Créer réservation et contrat associé

    ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO
    );
}