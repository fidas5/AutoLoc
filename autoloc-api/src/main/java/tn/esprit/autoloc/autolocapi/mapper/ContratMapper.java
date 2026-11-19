package tn.esprit.autoloc.autolocapi.mapper;

import org.springframework.stereotype.Component;

import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.dto.ContratDTO;
import tn.esprit.autoloc.autolocapi.dto.ContratRequestDTO;
import tn.esprit.autoloc.autolocapi.dto.ContratResponseDTO;

@Component
public class ContratMapper {

    // RequestDTO vers Entity

    public Contrat toEntity(ContratRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        Contrat contrat = new Contrat();

        contrat.setDateSignature(dto.getDateSignature());
        contrat.setMontantTotal(dto.getMontantTotal());
        contrat.setValide(dto.isValide());

        return contrat;
    }

    // Entity vers ResponseDTO

    public ContratResponseDTO toResponseDTO(Contrat contrat) {

        return toContratDTO(contrat);
    }

    // Entity vers ContratDTO

    public ContratDTO toContratDTO(Contrat contrat) {

        if (contrat == null) {
            return null;
        }

        ContratDTO dto = new ContratDTO();

        dto.setId(contrat.getId());
        dto.setDateSignature(contrat.getDateSignature());
        dto.setMontantTotal(contrat.getMontantTotal());
        dto.setValide(contrat.isValide());

        return dto;
    }
}