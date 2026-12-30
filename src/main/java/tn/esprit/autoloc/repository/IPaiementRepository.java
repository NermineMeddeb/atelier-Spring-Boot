package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Paiement;

public interface IPaiementRepository extends JpaRepository<Paiement, Long> {

  @Query("""
      select coalesce(sum(p.montant), 0) from Paiement p
      where p.contrat.idContrat = :contratId
        and p.idPaiement <> :excludeId
      """)
  BigDecimal sommePaiementsContrat(@Param("contratId") Long contratId,
      @Param("excludeId") Long excludeId);
}