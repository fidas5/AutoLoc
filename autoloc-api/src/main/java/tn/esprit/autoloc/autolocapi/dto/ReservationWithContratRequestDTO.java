package tn.esprit.autoloc.autolocapi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {

    @Valid
    @NotNull(message = "La réservation est obligatoire")
    private ReservationRequestDTO reservation;

    @Valid
    @NotNull(message = "Le contrat est obligatoire")
    private ContratRequestDTO contrat;
}