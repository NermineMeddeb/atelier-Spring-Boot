package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Maintenances", description = "Gestion des maintenances des véhicules")
public class MaintenanceController {

        private final IMaintenanceService maintenanceService;
        private final MaintenanceMapper maintenanceMapper;

        @Operation(summary = "Créer une maintenance", description = "Crée une maintenance à partir du corps JSON fourni.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Maintenance créée"),
                        @ApiResponse(responseCode = "400", description = "Données invalides")
        })
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public MaintenanceDto create(@Valid @RequestBody MaintenanceDto dto) {
                return maintenanceMapper.toDto(
                                maintenanceService.create(maintenanceMapper.toEntity(dto)));
        }

        @Operation(summary = "Consulter une maintenance", description = "Retourne une maintenance par son identifiant.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Maintenance trouvée"),
                        @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
        })
        @GetMapping("/{id}")
        public MaintenanceDto findById(
                        @Parameter(description = "Identifiant de la maintenance") @PathVariable Long id) {
                return maintenanceMapper.toDto(maintenanceService.findById(id));
        }

        @Operation(summary = "Lister les maintenances", description = "Retourne la liste de toutes les maintenances.")
        @ApiResponse(responseCode = "200", description = "Liste retournée (éventuellement vide)")
        @GetMapping
        public List<MaintenanceDto> findAll() {
                return maintenanceService.findAll().stream()
                                .map(maintenanceMapper::toDto)
                                .toList();
        }

        @Operation(summary = "Modifier une maintenance", description = "Met à jour une maintenance existante.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Maintenance modifiée"),
                        @ApiResponse(responseCode = "400", description = "Données invalides"),
                        @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
        })
        @PutMapping("/{id}")
        public MaintenanceDto update(
                        @Parameter(description = "Identifiant de la maintenance") @PathVariable Long id,
                        @Valid @RequestBody MaintenanceDto dto) {
                return maintenanceMapper.toDto(
                                maintenanceService.update(id, maintenanceMapper.toEntity(dto)));
        }

        @Operation(summary = "Supprimer une maintenance", description = "Supprime une maintenance par son identifiant.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Maintenance supprimée"),
                        @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
        })
        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void deleteById(
                        @Parameter(description = "Identifiant de la maintenance") @PathVariable Long id) {
                maintenanceService.deleteById(id);
        }
}