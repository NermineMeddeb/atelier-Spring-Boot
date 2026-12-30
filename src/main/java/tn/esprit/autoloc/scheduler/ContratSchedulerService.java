package tn.esprit.autoloc.scheduler;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.repository.IContratRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "0 0 7 * * *")
    @Transactional(readOnly = true)
    public void signalerEcheances() {
        contratRepository.findEcheanceEntre(LocalDate.now(), LocalDate.now().plusDays(2))
                .forEach(c -> log.info("Contrat {} expire le {}",
                        c.getIdContrat(), c.getReservation().getDateFin()));
    }
}