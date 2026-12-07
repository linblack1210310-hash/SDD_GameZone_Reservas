package com.gamezone.reservas;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ReservationResponse(
		@JsonProperty("id") Long id,
		@JsonProperty("salaId") Long roomId,
		@JsonProperty("salaNombre") String roomName,
		@JsonProperty("jugadorNombre") String playerName,
		@JsonProperty("jugadorEmail") String playerEmail,
		@JsonProperty("fecha") LocalDate date,
		@JsonProperty("horaInicio") @JsonFormat(pattern = "HH:mm") LocalTime startTime,
		@JsonProperty("horaFin") @JsonFormat(pattern = "HH:mm") LocalTime endTime,
		@JsonProperty("estado") String status,
		@JsonProperty("notificacionEnviada") boolean notificationSent,
		@JsonProperty("mensaje") String message) {
}
