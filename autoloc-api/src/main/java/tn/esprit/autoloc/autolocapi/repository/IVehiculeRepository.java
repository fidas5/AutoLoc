package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.time.LocalDate;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;


import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    @Query("""
            select v from Vehicule v
            where lower(v.agence.ville) = lower(:ville) and v.categorie = :categorie
              and v.statut = tn.esprit.autoloc.autolocapi.domain.StatutVehicule.DISPONIBLE
              and not exists (select r.id from Reservation r where r.vehicule = v
                  and (r.statut is null or r.statut <> tn.esprit.autoloc.autolocapi.domain.StatutReservation.ANNULEE)
                  and r.dateDebut <= :fin and r.dateFin >= :debut)
            order by v.id
            """)
    List<Vehicule> findDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin);
}
