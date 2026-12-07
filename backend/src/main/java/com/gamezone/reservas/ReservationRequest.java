package com.gamezone.reservas;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationRequest(
		@JsonProperty("salaId") @NotNull(message = "salaId es obligatorio")
		@Positive(message = "salaId debe ser positivo") Long roomId,
		@JsonProperty("jugadorNombre") @NotBlank(message = "jugadorNombre es obligatorio") String playerName,
		@JsonProperty("jugadorEmail") @NotBlank(message = "jugadorEmail es obligatorio")
		@Email(message = "jugadorEmail debe tener formato válido") String playerEmail,
		@JsonProperty("fecha") @NotNull(message = "fecha es obligatoria")
		@FutureOrPresent(message = "fecha no puede estar en el pasado") LocalDate date,
		@JsonProperty("horaInicio") @NotNull(message = "horaInicio es obligatoria") LocalTime startTime,
		@JsonProperty("horaFin") @NotNull(message = "horaFin es obligatoria") LocalTime endTime) {

	@AssertTrue(message = "horaFin debe ser posterior a horaInicio")
	@JsonIgnore
	public boolean isTimeRangeValid() {
		return startTime == null || endTime == null || endTime.isAfter(startTime);
	}
}
