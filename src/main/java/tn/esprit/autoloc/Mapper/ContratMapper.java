package tn.esprit.autoloc.Mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ContratDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = PaiementMapper.class)
public interface ContratMapper {

    @Mapping(target = "reservationId", source = "reservation.idReservation")
    ContratDTO toDto(Contrat contrat);

    @Mapping(target = "idContrat", ignore = true)
    @Mapping(target = "reservation", source = "reservationId")
    Contrat toEntity(ContratDTO dto);

    default Reservation toReservation(Long id) {
        if (id == null)
            return null;
        Reservation reservation = new Reservation();
        reservation.setIdReservation(id);
        return reservation;
    }
}