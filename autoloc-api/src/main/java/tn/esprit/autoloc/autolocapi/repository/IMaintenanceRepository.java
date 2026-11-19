package tn.esprit.autoloc.autolocapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.autolocapi.domain.Maintenance;

public interface IMaintenanceRepository
        extends JpaRepository<Maintenance, Long> {

    List<Maintenance> findAllByDescription(String description);
}