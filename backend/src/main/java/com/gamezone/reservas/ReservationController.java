package com.gamezone.reservas;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReservationController {

	private final ReservationService reservationService;

	public ReservationController(ReservationService reservationService) {
		this.reservationService = reservationService;
	}

	@PostMapping("/api/reservas")
	public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.create(request));
	}

	@GetMapping("/api/reservas")
	public List<ReservationView> findAll(@RequestParam(name = "fecha", required = false) LocalDate date) {
		return reservationService.findAll(date);
	}

	@PatchMapping("/api/reservas/{id}/cancelar")
	public ReservationResponse cancel(@PathVariable Long id) {
		return reservationService.cancel(id);
	}
}
