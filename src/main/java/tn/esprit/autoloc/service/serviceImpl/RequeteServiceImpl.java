package tn.esprit.autoloc.service.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Mapper.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.service.IRequeteService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RequeteServiceImpl implements IRequeteService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public List<ContratDTO> findContratsClient(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom)
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<ReservationDto> findReservations(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin) {
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(clientId, vehiculeId, debut, fin)
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<AgenceDto> findAgences(BigDecimal montant) {
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toDto).toList();
    }

    @Override
    public List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie, LocalDate debut, LocalDate fin) {
        return vehiculeRepository.findDisponibles(ville, categorie, debut, fin)
                .stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    public List<CaAgenceDTO> findChiffreAffaires() {
        return contratRepository.chiffreAffairesParAgence();
    }

    @Override
    public List<ContratDTO> findContratsEcheance(long heures) {
        return contratRepository
                .findEcheanceEntre(LocalDate.now(), LocalDateTime.now().plusHours(heures).toLocalDate())
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<ClientTopDTO> findTop5Clients() {
        return clientRepository.topClients(PageRequest.of(0, 5));
    }
}