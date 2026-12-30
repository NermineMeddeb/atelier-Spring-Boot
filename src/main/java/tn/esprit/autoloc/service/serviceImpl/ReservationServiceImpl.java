package tn.esprit.autoloc.service.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ReservationDto;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IReservationService;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IContratRepository contratRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    @Transactional
    public Reservation create(Reservation reservation) {
        if (reservation.getIdReservation() != null) {
            throw new IllegalArgumentException("Une nouvelle réservation ne doit pas avoir d'identifiant");
        }
        validate(reservation, null);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    @Override
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Override
    @Transactional
    public Reservation update(Long id, Reservation reservation) {
        Reservation existing = findById(id);
        validate(reservation, id);
        existing.setDateDebut(reservation.getDateDebut());
        existing.setDateFin(reservation.getDateFin());
        existing.setStatut(reservation.getStatut());
        existing.setVehicule(reservation.getVehicule());
        existing.setClient(reservation.getClient());
        return reservationRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    // ---------- Affectations ----------

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = findById(idReservation);
        Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException("Client"));
        reservation.setClient(client);
        return toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        if (requestDTO == null)
            throw new IllegalArgumentException("La requête de réservation est obligatoire.");

        ReservationDto reservationDto = requestDTO.getReservation();
        ContratDTO contratDto = requestDTO.getContrat();

        Reservation reservation = new Reservation();
        reservation.setDateDebut(reservationDto != null ? reservationDto.dateDebut() : requestDTO.getDateDebut());
        reservation.setDateFin(reservationDto != null ? reservationDto.dateFin() : requestDTO.getDateFin());
        reservation.setStatut(reservationDto != null && reservationDto.statut() != null
                ? reservationDto.statut()
                : (requestDTO.getStatut() != null ? requestDTO.getStatut() : StatutReservation.EN_ATTENTE));

        Long vehiculeId = reservationDto != null ? reservationDto.vehiculeId() : requestDTO.getVehiculeId();
        Long clientId = reservationDto != null ? reservationDto.clientId() : requestDTO.getClientId();
        if (vehiculeId != null) {
            reservation.setVehicule(vehiculeRepository.findById(vehiculeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId)));
        }
        if (clientId != null) {
            reservation.setClient(clientRepository.findById(clientId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client", clientId)));
        }
        validate(reservation, null);
        LocalDate dateSignature = contratDto != null ? contratDto.dateSignature() : requestDTO.getDateSignature();
        if (dateSignature == null) {
            throw new IllegalArgumentException("La date de signature est obligatoire.");
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(contratDto != null && contratDto.montantTotal() != null
                ? contratDto.montantTotal()
                : (requestDTO.getMontantTotal() != null ? requestDTO.getMontantTotal() : BigDecimal.ZERO));
        contrat.setValide(contratDto != null ? contratDto.valide() : Boolean.TRUE.equals(requestDTO.getValide()));

        reservation = reservationRepository.save(reservation);
        contrat.setReservation(reservation);
        reservation.setContrat(contrat);
        contratRepository.save(contrat);
        return toResponse(reservation);
    }

    // ---------- Utilitaires ----------

    private ReservationResponseDTO toResponse(Reservation reservation) {
        return new ReservationResponseDTO(
                reservation.getIdReservation(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getStatut(),
                reservation.getVehicule() != null ? reservation.getVehicule().getIdVehicule() : null,
                reservation.getClient() != null ? reservation.getClient().getIdClient() : null);
    }

    private void validate(Reservation reservation, Long idExclu) {
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
        }
        if (reservation.getDateFin().isBefore(reservation.getDateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin de la réservation ne peut pas être antérieure à la date de début.");
        }
        if (reservation.getVehicule() != null
                && reservation.getStatut() != StatutReservation.ANNULEE
                && reservationRepository.existsChevauchement(
                        reservation.getVehicule().getIdVehicule(),
                        reservation.getDateDebut(),
                        reservation.getDateFin(),
                        idExclu == null ? -1L : idExclu)) {
            throw new IllegalStateException("Ce véhicule est déjà réservé sur cette période.");
        }
    }
}