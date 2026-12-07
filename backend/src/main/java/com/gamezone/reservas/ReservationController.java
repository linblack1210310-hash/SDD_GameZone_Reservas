package com.gamezone.reservas;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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
}
