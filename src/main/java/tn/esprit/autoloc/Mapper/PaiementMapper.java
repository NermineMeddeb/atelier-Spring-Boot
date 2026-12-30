package tn.esprit.autoloc.Mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.PaiementDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PaiementMapper {
    PaiementDto toDto(Paiement paiement);

    @Mapping(target = "idPaiement", ignore = true)
    Paiement toEntity(PaiementDto dto);
}