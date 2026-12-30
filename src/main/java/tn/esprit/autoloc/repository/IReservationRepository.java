package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    // 2. Réservations d'un client pour un véhicule, dateFin entre deux dates, tri
    // décroissant
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin);

    @Query("""
            select count(r) > 0 from Reservation r
            where r.vehicule.idVehicule = :vehiculeId
              and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
              and r.idReservation <> :excludeId
              and r.dateDebut <= :fin and r.dateFin >= :debut
            """)
    boolean existsChevauchement(@Param("vehiculeId") Long vehiculeId,
            @Param("debut") LocalDate debut,
            @Param("fin") LocalDate fin,
            @Param("excludeId") Long excludeId);

    List<Reservation> findByStatutAndDateFinBefore(
            tn.esprit.autoloc.domain.StatutReservation statut, LocalDate date);

    boolean existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long idVehicule, tn.esprit.autoloc.domain.StatutReservation statut, LocalDate debut, LocalDate fin);

}
