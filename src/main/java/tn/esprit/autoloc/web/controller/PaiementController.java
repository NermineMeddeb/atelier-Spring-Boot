package tn.esprit.autoloc.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.Mapper.PaiementMapper;
import tn.esprit.autoloc.dto.PaiementDto;
import tn.esprit.autoloc.service.IPaiementService;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final IPaiementService paiementService;
    private final PaiementMapper paiementMapper;

    @GetMapping("/{id}")
    public PaiementDto findById(@PathVariable Long id) {
        return paiementMapper.toDto(paiementService.findById(id));
    }

    @GetMapping
    public List<PaiementDto> findAll() {
        return paiementService.findAll().stream()
                .map(paiementMapper::toDto)
                .toList();
    }
}