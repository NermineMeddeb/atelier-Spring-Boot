package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.Mapper.ReservationMapper;
import tn.esprit.autoloc.dto.ReservationDto;
import tn.esprit.autoloc.service.IReservationService;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;
    private final ReservationMapper reservationMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto create(@Valid @RequestBody ReservationDto dto) {
        return reservationMapper.toDto(
                reservationService.create(reservationMapper.toEntity(dto)));
    }

    @GetMapping("/{id}")
    public ReservationDto findById(@PathVariable Long id) {
        return reservationMapper.toDto(reservationService.findById(id));
    }

    @GetMapping
    public List<ReservationDto> findAll() {
        return reservationService.findAll().stream()
                .map(reservationMapper::toDto)
                .toList();
    }

    @PutMapping("/{id}")
    public ReservationDto update(@PathVariable Long id,
                                 @Valid @RequestBody ReservationDto dto) {
        return reservationMapper.toDto(
                reservationService.update(id, reservationMapper.toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
    }
}