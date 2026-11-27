package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MaintenanceDto(
        Long idMaintenance,
        @NotNull(message = "La date de début de maintenance est obligatoire.") LocalDate dateDebut,
        LocalDate dateFin,
        @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères.") String description,
        @NotNull(message = "Le véhicule est obligatoire.") @Positive(message = "L'identifiant du véhicule doit être positif.") Long vehiculeId
) {
    @AssertTrue(message = "La date de fin doit être postérieure ou égale à la date de début.")
    public boolean isDatesValides() {
        return dateFin == null || dateDebut == null || !dateFin.isBefore(dateDebut);
    }
}