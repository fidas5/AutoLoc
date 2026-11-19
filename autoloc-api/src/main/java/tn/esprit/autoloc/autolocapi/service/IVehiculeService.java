package tn.esprit.autoloc.autolocapi.service;

import java.util.List;

import tn.esprit.autoloc.autolocapi.dto.VehiculeDTO;
import tn.esprit.autoloc.autolocapi.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.autolocapi.dto.VehiculeResponseDTO;

public interface IVehiculeService {

    // CRUD

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResponseDTO> findAll();

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    // Affectation 2 : Véhicule à équipement

    VehiculeDTO affecterVehiculeAEquipement(
            Long idVehicule,
            Long idEquipement
    );

    // Affectation 3 : Maintenance à véhicule

    VehiculeDTO affecterMaintenanceAvehicule(
            String description,
            String immatriculation
    );
}