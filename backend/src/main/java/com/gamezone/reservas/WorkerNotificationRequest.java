package com.gamezone.reservas;

import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WorkerNotificationRequest(
		@JsonProperty("tipo") String type,
		@JsonProperty("to") String recipient,
		@JsonProperty("jugadorNombre") String playerName,
		@JsonProperty("salaNombre") String roomName,
		@JsonProperty("fecha") String date,
		@JsonProperty("horaInicio") String startTime,
		@JsonProperty("horaFin") String endTime) {

	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

	static WorkerNotificationRequest confirmation(ReservationDetails reservation) {
		return notification("CONFIRMACION", reservation);
	}

	static WorkerNotificationRequest cancellation(ReservationDetails reservation) {
		return notification("CANCELACION", reservation);
	}

	private static WorkerNotificationRequest notification(String type, ReservationDetails reservation) {
		return new WorkerNotificationRequest(type, reservation.playerEmail(),
				reservation.playerName(), reservation.roomName(), reservation.date().toString(),
				reservation.startTime().format(TIME_FORMAT), reservation.endTime().format(TIME_FORMAT));
	}
}
