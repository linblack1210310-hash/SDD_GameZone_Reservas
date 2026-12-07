package com.gamezone.reservas;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationDetails(
		Long id,
		Long roomId,
		String roomName,
		String playerName,
		String playerEmail,
		LocalDate date,
		LocalTime startTime,
		LocalTime endTime,
		ReservationStatus status) {

	public ReservationDetails(Long id, Long roomId, String roomName, String playerName,
			String playerEmail, LocalDate date, LocalTime startTime, LocalTime endTime) {
		this(id, roomId, roomName, playerName, playerEmail, date, startTime, endTime,
				ReservationStatus.CONFIRMED);
	}

	public ReservationResponse toResponse(boolean notificationSent, String message) {
		return new ReservationResponse(id, roomId, roomName, playerName, playerEmail,
				date, startTime, endTime,
				status == ReservationStatus.CONFIRMED ? "CONFIRMADA" : "CANCELADA",
				notificationSent, message);
	}
}
