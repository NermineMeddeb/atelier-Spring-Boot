package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.*;

public interface IRequeteService {
    List<ContratDTO> findContratsClient(String nom, String prenom);

    List<ReservationDto> findReservations(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin);

    List<AgenceDto> findAgences(BigDecimal montant);

    List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie, LocalDate debut,
            LocalDate fin);

    List<CaAgenceDTO> findChiffreAffaires();

    List<ContratDTO> findContratsEcheance(long heures);

    List<ClientTopDTO> findTop5Clients();
}