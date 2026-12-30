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
import tn.esprit.autoloc.Mapper.VehiculeMapper;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.dto.VehiculeDTO;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Gestion du parc de véhicules")
public class VehiculeController {

        private final IVehiculeService vehiculeService;
        private final VehiculeMapper vehiculeMapper;

        @Operation(summary = "Créer un vehicule", description = "Crée un vehicule à partir du corps JSON fourni.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Vehicule créé"),
                        @ApiResponse(responseCode = "400", description = "Données invalides")
        })
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public VehiculeDTO create(@Valid @RequestBody VehiculeDTO dto) {
                return vehiculeMapper.toDto(
                                vehiculeService.create(vehiculeMapper.toEntity(dto)));
        }

        @Operation(summary = "Consulter un vehicule", description = "Retourne un vehicule par son identifiant.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Vehicule trouvé"),
                        @ApiResponse(responseCode = "404", description = "Vehicule introuvable")
        })
        @GetMapping("/{id}")
        public VehiculeDTO findById(@Parameter(description = "Identifiant du vehicule") @PathVariable Long id) {
                return vehiculeMapper.toDto(vehiculeService.findById(id));
        }

        @Operation(summary = "Lister les vehicules", description = "Retourne la liste de tous les vehicules.")
        @ApiResponse(responseCode = "200", description = "Liste retournée (éventuellement vide)")
        @GetMapping
        public List<VehiculeDTO> findAll() {
                return vehiculeService.findAll().stream()
                                .map(vehiculeMapper::toDto)
                                .toList();
        }

        @Operation(summary = "Modifier un vehicule", description = "Met à jour un vehicule existant.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Vehicule modifié"),
                        @ApiResponse(responseCode = "400", description = "Données invalides"),
                        @ApiResponse(responseCode = "404", description = "Vehicule introuvable")
        })
        @PutMapping("/{id}")
        public VehiculeDTO update(@Parameter(description = "Identifiant du vehicule") @PathVariable Long id,
                        @Valid @RequestBody VehiculeDTO dto) {
                return vehiculeMapper.toDto(
                                vehiculeService.update(id, vehiculeMapper.toEntity(dto)));
        }

        @Operation(summary = "Supprimer un vehicule", description = "Supprime un vehicule par son identifiant.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Vehicule supprimé"),
                        @ApiResponse(responseCode = "404", description = "Vehicule introuvable")
        })
        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void deleteById(@Parameter(description = "Identifiant du vehicule") @PathVariable Long id) {
                vehiculeService.deleteById(id);
        }

        @Operation(summary = "Affecter un équipement à un véhicule", description = "Ajoute l'équipement indiqué à la liste des équipements du véhicule.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Équipement affecté au véhicule"),
                        @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
        })
        @PutMapping("/{idVehicule}/equipements/{idEquipement}")
        public VehiculeDTO affecterEquipement(
                        @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
                        @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
                return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
        }

        @Operation(summary = "Affecter une maintenance à un véhicule (par immatriculation)", description = "Crée une maintenance avec la description fournie et la rattache au véhicule identifié par son immatriculation.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Maintenance affectée au véhicule"),
                        @ApiResponse(responseCode = "400", description = "Description manquante"),
                        @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
        })
        @PostMapping("/maintenance")
        public VehiculeDTO affecterMaintenance(
                        @Parameter(description = "Description de la maintenance") @RequestParam String description,
                        @Parameter(description = "Immatriculation du véhicule") @RequestParam String immatriculation) {
                return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
        }
}