package tn.esprit.autoloc.Mapper;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VehiculeMapper {

    @Mapping(target = "agenceId", source = "agence.idAgence")
    @Mapping(target = "equipementIds", source = "equipements")
    VehiculeDTO toDto(Vehicule vehicule);

    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "agence", source = "agenceId")
    @Mapping(target = "equipements", source = "equipementIds")
    Vehicule toEntity(VehiculeDTO dto);

    // Set<Equipement> -> List<Long>
    default List<Long> equipementsToIds(Set<Equipement> equipements) {
        if (equipements == null) return Collections.emptyList();
        return equipements.stream().map(Equipement::getIdEquipement).toList();
    }

    // List<Long> -> Set<Equipement>
    default Set<Equipement> idsToEquipements(List<Long> ids) {
        if (ids == null) return Collections.emptySet();
        return ids.stream().map(id -> {
            Equipement e = new Equipement();
            e.setIdEquipement(id);
            return e;
        }).collect(Collectors.toSet());
    }

    default Agence idToAgence(Long id) {
        if (id == null) return null;
        Agence agence = new Agence();
        agence.setIdAgence(id);
        return agence;
    }
}