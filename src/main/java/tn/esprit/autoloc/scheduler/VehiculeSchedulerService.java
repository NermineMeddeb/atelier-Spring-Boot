package tn.esprit.autoloc.scheduler;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.IReservationRepository;

@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void cloturerLocations() {
        LocalDate today = LocalDate.now();
        reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, today)
                .forEach(r -> {
                    r.setStatut(StatutReservation.TERMINEE);
                    Vehicule v = r.getVehicule();
                    boolean encoreLoue = reservationRepository
                            .existsByVehiculeIdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                                    v.getIdVehicule(), StatutReservation.CONFIRMEE, today, today);
                    if (v.getStatut() == StatutVehicule.LOUE && !encoreLoue) {
                        v.setStatut(StatutVehicule.DISPONIBLE);
                    }
                });
    }
}