package tn.esprit.autoloc.service.serviceImpl;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.service.IPaiementService;

@Service
@RequiredArgsConstructor
public class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository paiementRepository;
    private final IContratRepository contratRepository;

    @Override
    @Transactional
    public Paiement create(Long contratId, Paiement paiement) {
        if (paiement.getIdPaiement() != null) {
            throw new IllegalArgumentException("Un nouveau paiement ne doit pas avoir d'identifiant");
        }
        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", contratId));
        verifierMontant(contrat, paiement.getMontant(), -1L);
        paiement.setContrat(contrat);
        return paiementRepository.save(paiement);
    }

    @Override
    public Paiement findById(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
    }

    @Override
    public List<Paiement> findAll() {
        return paiementRepository.findAll();
    }

    @Override
    @Transactional
    public Paiement update(Long id, Paiement paiement) {
        Paiement existant = findById(id);
        verifierMontant(existant.getContrat(), paiement.getMontant(), id);
        existant.setMontant(paiement.getMontant());
        existant.setDatePaiement(paiement.getDatePaiement());
        existant.setModePaiement(paiement.getModePaiement());
        // le contrat ne change pas : la relation n'est jamais écrasée
        return paiementRepository.save(existant);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!paiementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Paiement", id);
        }
        paiementRepository.deleteById(id);
    }

    /** La somme des paiements ne doit pas dépasser le montant total du contrat. */
    private void verifierMontant(Contrat contrat, BigDecimal montant, Long excludeId) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant du paiement doit être supérieur à zéro.");
        }
        BigDecimal dejaPaye = paiementRepository.sommePaiementsContrat(contrat.getIdContrat(), excludeId);
        if (dejaPaye.add(montant).compareTo(contrat.getMontantTotal()) > 0) {
            throw new IllegalStateException(
                    "Le total des paiements (" + dejaPaye.add(montant)
                            + ") dépasse le montant du contrat (" + contrat.getMontantTotal() + ").");
        }
    }
}