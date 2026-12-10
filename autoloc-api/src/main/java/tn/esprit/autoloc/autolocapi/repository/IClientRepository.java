package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import java.util.List;
import tn.esprit.autoloc.autolocapi.dto.ClientReservationsDTO;


import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Client;

import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {

    @Query("""
            select new tn.esprit.autoloc.autolocapi.dto.ClientReservationsDTO(c.id, c.nom, c.prenom, count(r))
            from Client c join c.reservations r
            group by c.id, c.nom, c.prenom order by count(r) desc, c.id asc
            """)
    List<ClientReservationsDTO> topClients(Pageable pageable);

    Optional<Client> findByNomAndPrenom(String nom, String prenom);
}
