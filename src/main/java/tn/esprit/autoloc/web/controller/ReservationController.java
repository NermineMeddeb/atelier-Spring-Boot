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
import tn.esprit.autoloc.Mapper.ReservationMapper;
import tn.esprit.autoloc.dto.ReservationDto;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.service.IReservationService;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Réservations", description = "Gestion des réservations de véhicules")
public class ReservationController {

        private final IReservationService reservationService;
        private final ReservationMapper reservationMapper;

        @Operation(summary = "Créer une réservation", description = "Crée une réservation. Le véhicule ne doit pas être déjà réservé sur la période.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Réservation créée"),
                        @ApiResponse(responseCode = "400", description = "Données invalides"),
                        @ApiResponse(responseCode = "409", description = "Véhicule déjà réservé sur cette période")
        })
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public ReservationDto create(@Valid @RequestBody ReservationDto dto) {
                return reservationMapper.toDto(
                                reservationService.create(reservationMapper.toEntity(dto)));
        }

        @Operation(summary = "Consulter une réservation")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
                        @ApiResponse(responseCode = "404", description = "Réservation introuvable")
        })
        @GetMapping("/{id}")
        public ReservationDto findById(
                        @Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
                return reservationMapper.toDto(reservationService.findById(id));
        }

        @Operation(summary = "Lister les réservations")
        @ApiResponse(responseCode = "200", description = "Liste retournée (éventuellement vide)")
        @GetMapping
        public List<ReservationDto> findAll() {
                return reservationService.findAll().stream()
                                .map(reservationMapper::toDto)
                                .toList();
        }

        @Operation(summary = "Modifier une réservation")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Réservation modifiée"),
                        @ApiResponse(responseCode = "400", description = "Données invalides"),
                        @ApiResponse(responseCode = "404", description = "Réservation introuvable"),
                        @ApiResponse(responseCode = "409", description = "Véhicule déjà réservé sur cette période")
        })
        @PutMapping("/{id}")
        public ReservationDto update(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
                        @Valid @RequestBody ReservationDto dto) {
                return reservationMapper.toDto(
                                reservationService.update(id, reservationMapper.toEntity(dto)));
        }

        @Operation(summary = "Supprimer une réservation")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Réservation supprimée"),
                        @ApiResponse(responseCode = "404", description = "Réservation introuvable")
        })
        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void deleteById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
                reservationService.deleteById(id);
        }

        @Operation(summary = "Affecter un client à une réservation", description = "Retrouve le client par son nom et son prénom, puis l'affecte à la réservation.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Client affecté à la réservation"),
                        @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable")
        })
        @PutMapping("/{id}/client")
        public ReservationResponseDTO affecterClient(
                        @Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
                        @Parameter(description = "Nom du client") @RequestParam String nom,
                        @Parameter(description = "Prénom du client") @RequestParam String prenom) {
                return reservationService.affecterReservationAClient(id, nom, prenom);
        }

        @Operation(summary = "Créer une réservation avec son contrat", description = "Crée en une seule opération une réservation et le contrat associé.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Réservation et contrat créés"),
                        @ApiResponse(responseCode = "400", description = "Données invalides (dates ou date de signature manquantes)"),
                        @ApiResponse(responseCode = "404", description = "Véhicule ou client introuvable"),
                        @ApiResponse(responseCode = "409", description = "Véhicule déjà réservé sur cette période")
        })
        @PostMapping("/avec-contrat")
        @ResponseStatus(HttpStatus.CREATED)
        public ReservationResponseDTO creerAvecContrat(@RequestBody ReservationWithContratRequestDTO dto) {
                return reservationService.creerReservationEtContratAssocie(dto);
        }
}