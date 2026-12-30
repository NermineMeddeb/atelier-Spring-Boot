package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.service.IRequeteService;

@RestController
@RequestMapping("/api/requetes")
@RequiredArgsConstructor
@Tag(name = "Requêtes métier")
public class RequeteController {

    private final IRequeteService service;

    @Operation(summary = "Contrats d'un client")
    @GetMapping("/contrats-client")
    public List<ContratDTO> contratsClient(@RequestParam String nom, @RequestParam String prenom) {
        return service.findContratsClient(nom, prenom);
    }

    @Operation(summary = "Réservations par client, véhicule et date de fin")
    @GetMapping("/reservations")
    public List<ReservationDto> reservations(@RequestParam Long clientId, @RequestParam Long vehiculeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.findReservations(clientId, vehiculeId, debut, fin);
    }

    @Operation(summary = "Agences ayant un contrat supérieur à un montant")
    @GetMapping("/agences")
    public List<AgenceDto> agences(@RequestParam BigDecimal montant) {
        return service.findAgences(montant);
    }

    @Operation(summary = "Véhicules disponibles")
    @GetMapping("/vehicules-disponibles")
    public List<VehiculeDTO> disponibles(@RequestParam String ville, @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.findVehiculesDisponibles(ville, categorie, debut, fin);
    }

    @Operation(summary = "Chiffre d'affaires par agence")
    @GetMapping("/chiffre-affaires")
    public List<CaAgenceDTO> chiffreAffaires() {
        return service.findChiffreAffaires();
    }

    @Operation(summary = "Contrats arrivant à échéance sous N heures")
    @GetMapping("/echeances")
    public List<ContratDTO> echeances(@RequestParam(defaultValue = "48") long heures) {
        return service.findContratsEcheance(heures);
    }

    @Operation(summary = "Top 5 des clients")
    @GetMapping("/top-clients")
    public List<ClientTopDTO> topClients() {
        return service.findTop5Clients();
    }
}