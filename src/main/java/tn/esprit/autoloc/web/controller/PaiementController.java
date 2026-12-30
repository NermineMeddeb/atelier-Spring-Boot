package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.Mapper.PaiementMapper;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.PaiementDto;
import tn.esprit.autoloc.service.IPaiementService;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements", description = "Gestion des paiements des contrats")
public class PaiementController {

    private final IPaiementService paiementService;
    private final PaiementMapper paiementMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enregistrer un paiement pour un contrat")
    public PaiementDto create(@RequestParam Long contratId, @Valid @RequestBody PaiementDto dto) {
        return paiementMapper.toDto(paiementService.create(contratId, toEntity(dto)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un paiement")
    public PaiementDto findById(@PathVariable Long id) {
        return paiementMapper.toDto(paiementService.findById(id));
    }

    @GetMapping
    @Operation(summary = "Lister les paiements")
    public List<PaiementDto> findAll() {
        return paiementService.findAll().stream().map(paiementMapper::toDto).toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un paiement")
    public PaiementDto update(@PathVariable Long id, @Valid @RequestBody PaiementDto dto) {
        return paiementMapper.toDto(paiementService.update(id, toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un paiement")
    public void deleteById(@PathVariable Long id) {
        paiementService.deleteById(id);
    }

    private Paiement toEntity(PaiementDto dto) {
        Paiement p = new Paiement();
        p.setMontant(dto.montant());
        p.setDatePaiement(dto.datePaiement());
        p.setModePaiement(dto.modePaiement());
        return p;
    }
}