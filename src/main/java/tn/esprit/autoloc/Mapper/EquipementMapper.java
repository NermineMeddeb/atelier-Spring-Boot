package tn.esprit.autoloc.Mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.dto.EquipementDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EquipementMapper {
    EquipementDto toDto(Equipement equipement);

    @Mapping(target = "idEquipement", ignore = true)
    Equipement toEntity(EquipementDto dto);
}