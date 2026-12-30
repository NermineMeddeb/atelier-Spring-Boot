package tn.esprit.autoloc.service.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.IContratService;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;

    @Override
    @Transactional
    public Contrat create(Contrat contrat) {
        if (contrat.getIdContrat() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau contrat ne doit pas avoir d'identifiant");
        }
        valider(contrat);
        // correction : rattacher chaque paiement à son contrat
        if (contrat.getPaiements() != null) {
            contrat.getPaiements().forEach(p -> p.setContrat(contrat));
        }
        return contratRepository.save(contrat);
    }

    @Override
    public Contrat findById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    @Override
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    @Override
    @Transactional
    public Contrat update(Long id, Contrat contrat) {
        valider(contrat);
        Contrat existant = findById(id);
        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.getValide());
        existant.setReservation(contrat.getReservation());
        return contratRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null) {
            throw new IllegalArgumentException("La date de signature est obligatoire.");
        }
        List<Reservation> trouvees = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin);
        if (trouvees.isEmpty()) {
            throw new ResourceNotFoundException("Reservation");
        }
        if (trouvees.size() > 1) {
            throw new IllegalStateException("Plusieurs réservations correspondent à ces dates.");
        }
        Reservation reservation = trouvees.get(0);
        if (reservation.getContrat() != null) {
            throw new IllegalStateException("Cette réservation possède déjà un contrat.");
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(BigDecimal.ZERO);
        contrat.setValide(false);
        contrat.setReservation(reservation);
        reservation.setContrat(contrat);
        Contrat enregistre = contratRepository.save(contrat);

        return new ContratDTO(
                enregistre.getIdContrat(),
                enregistre.getDateSignature(),
                enregistre.getMontantTotal(),
                Boolean.TRUE.equals(enregistre.getValide()),
                reservation.getIdReservation(),
                List.of());
    }

    private void valider(Contrat contrat) {
        if (contrat.getMontantTotal() == null || contrat.getMontantTotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le montant total ne doit pas être négatif");
        }
    }
}