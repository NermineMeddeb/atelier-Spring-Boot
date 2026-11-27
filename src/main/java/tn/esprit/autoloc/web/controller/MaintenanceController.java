package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.Mapper.MaintenanceMapper;
import tn.esprit.autoloc.dto.MaintenanceDto;
import tn.esprit.autoloc.service.IMaintenanceService;

@RestController
@RequestMapping("/api/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;
    private final MaintenanceMapper maintenanceMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceDto create(@Valid @RequestBody MaintenanceDto dto) {
        return maintenanceMapper.toDto(
                maintenanceService.create(maintenanceMapper.toEntity(dto)));
    }

    @GetMapping("/{id}")
    public MaintenanceDto findById(@PathVariable Long id) {
        return maintenanceMapper.toDto(maintenanceService.findById(id));
    }

    @GetMapping
    public List<MaintenanceDto> findAll() {
        return maintenanceService.findAll().stream()
                .map(maintenanceMapper::toDto)
                .toList();
    }

    @PutMapping("/{id}")
    public MaintenanceDto update(@PathVariable Long id,
                                 @Valid @RequestBody MaintenanceDto dto) {
        return maintenanceMapper.toDto(
                maintenanceService.update(id, maintenanceMapper.toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        maintenanceService.deleteById(id);
    }
}