package tn.esprit.autoloc.autolocapi.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.domain.Maintenance;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;

import tn.esprit.autoloc.autolocapi.dto.VehiculeDTO;
import tn.esprit.autoloc.autolocapi.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.autolocapi.dto.VehiculeResponseDTO;

import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.VehiculeMapper;

import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;
import tn.esprit.autoloc.autolocapi.repository.IEquipementRepository;
import tn.esprit.autoloc.autolocapi.repository.IMaintenanceRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final VehiculeMapper vehiculeMapper;

    // =========================
    // CRUD
    // =========================

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {

        Vehicule vehicule = vehiculeMapper.toEntity(dto);

        vehicule.setAgence(rechercherAgence(dto.getAgenceId()));

        Vehicule saved = vehiculeRepository.save(vehicule);

        return vehiculeMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {

        Vehicule vehicule = rechercherVehicule(id);

        return vehiculeMapper.toResponseDTO(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> findAll() {

        return vehiculeRepository.findAll()
                .stream()
                .map(vehiculeMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public VehiculeResponseDTO update(
            Long id,
            VehiculeRequestDTO dto) {

        Vehicule existant = rechercherVehicule(id);

        existant.setImmatriculation(dto.getImmatriculation());
        existant.setMarque(dto.getMarque());
        existant.setModele(dto.getModele());
        existant.setTarifJournalier(dto.getTarifJournalier());
        existant.setCategorie(dto.getCategorie());
        existant.setStatut(dto.getStatut());
        existant.setAgence(rechercherAgence(dto.getAgenceId()));

        Vehicule updated = vehiculeRepository.save(existant);

        return vehiculeMapper.toResponseDTO(updated);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {

        Vehicule existant = rechercherVehicule(id);

        vehiculeRepository.delete(existant);
    }

    // =====================================
    // AFFECTATION 2 : VEHICULE A EQUIPEMENT
    // =====================================

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(
            Long idVehicule,
            Long idEquipement) {

        Vehicule vehicule = rechercherVehicule(idVehicule);

        Equipement equipement = equipementRepository
                .findById(idEquipement)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement", idEquipement
                        ));

        equipement.getVehicules().add(vehicule);

        vehicule.getEquipements().add(equipement);

        equipementRepository.save(equipement);

        return vehiculeMapper.toVehiculeDTO(vehicule);
    }

    // =====================================
    // AFFECTATION 3 : MAINTENANCE A VEHICULE
    // =====================================

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(
            String description,
            String immatriculation) {

        // 1. Vérifier les paramètres
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La description est obligatoire"
            );
        }

        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException(
                    "L'immatriculation est obligatoire"
            );
        }

        // 2. Rechercher la maintenance
        List<Maintenance> maintenances =
                maintenanceRepository.findAllByDescription(description);

        if (maintenances.isEmpty()) {
            throw new IllegalArgumentException(
                    "Maintenance introuvable : " + description
            );
        }

        if (maintenances.size() > 1) {
            throw new IllegalArgumentException(
                    "Plusieurs maintenances ont cette description : "
                            + description
            );
        }

        Maintenance maintenance = maintenances.get(0);

        // 3. Rechercher le véhicule par immatriculation
        Vehicule vehicule = vehiculeRepository.findAll()
                .stream()
                .filter(v -> immatriculation.equals(v.getImmatriculation()))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Véhicule introuvable : " + immatriculation
                        ));

        // 4. Affecter la maintenance au véhicule
        maintenance.setVehicule(vehicule);

        // 5. Enregistrer l'affectation
        maintenanceRepository.save(maintenance);

        // 6. Retourner le DTO demandé
        return vehiculeMapper.toVehiculeDTO(vehicule);
    }

    // =========================
    // METHODES PRIVEES
    // =========================

    private Vehicule rechercherVehicule(Long id) {

        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vehicule", id));
    }

    private Agence rechercherAgence(Long agenceId) {

        if (agenceId == null) {
            return null;
        }

        return agenceRepository.findById(agenceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Agence", agenceId));
    }
}