package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Client;

public interface IClientRepository extends JpaRepository<Client, Long> {
    java.util.Optional<Client> findByNomAndPrenom(String nom, String prenom);

    @org.springframework.data.jpa.repository.Query("""
            select new tn.esprit.autoloc.dto.ClientTopDTO(c.idClient, c.nom, c.prenom, count(r))
            from Client c join c.reservations r
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc
            """)
    java.util.List<tn.esprit.autoloc.dto.ClientTopDTO> topClients(org.springframework.data.domain.Pageable pageable);

}