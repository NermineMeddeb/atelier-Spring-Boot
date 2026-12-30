package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.CaAgenceDTO;
import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    @Query("""
            select new tn.esprit.autoloc.dto.CaAgenceDTO(a.idAgence, a.nom, sum(c.montantTotal))
            from Contrat c join c.reservation r join r.vehicule v join v.agence a
            group by a.idAgence, a.nom
            order by sum(c.montantTotal) desc
            """)
    List<CaAgenceDTO> chiffreAffairesParAgence();

    @Query("""
            select c from Contrat c
            where c.valide = true
              and c.reservation.dateFin between :debut and :limite
            """)
    List<Contrat> findEcheanceEntre(@Param("debut") LocalDate debut, @Param("limite") LocalDate limite);
}