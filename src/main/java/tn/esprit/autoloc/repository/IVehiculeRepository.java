package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    Optional<Vehicule> findByImmatriculation(String immatriculation);

    @org.springframework.data.jpa.repository.Query("""
            select v from Vehicule v
            where v.agence.ville = :ville and v.categorie = :categorie
              and v.statut <> tn.esprit.autoloc.domain.StatutVehicule.MAINTENANCE
              and not exists (select r.idReservation from Reservation r
                  where r.vehicule = v
                    and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
                    and r.dateDebut <= :fin and r.dateFin >= :debut)
            """)
    java.util.List<Vehicule> findDisponibles(
            @org.springframework.data.repository.query.Param("ville") String ville,
            @org.springframework.data.repository.query.Param("categorie") tn.esprit.autoloc.domain.CategorieVehicule categorie,
            @org.springframework.data.repository.query.Param("debut") java.time.LocalDate debut,
            @org.springframework.data.repository.query.Param("fin") java.time.LocalDate fin);

}