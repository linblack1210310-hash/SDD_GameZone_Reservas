package com.gamezone.reservas;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ReservationService reservationService;

	@Test
	void returnsCreatedReservationWhenEmailWasSent() throws Exception {
		when(reservationService.create(any())).thenReturn(response(true, "Reserva confirmada y correo enviado."));

		mockMvc.perform(post("/api/reservas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(validRequest()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(7))
				.andExpect(jsonPath("$.salaId").value(2))
				.andExpect(jsonPath("$.salaNombre").value("PS5"))
				.andExpect(jsonPath("$.jugadorNombre").value("Juan"))
				.andExpect(jsonPath("$.jugadorEmail").value("juan@example.com"))
				.andExpect(jsonPath("$.horaInicio").value("16:00"))
				.andExpect(jsonPath("$.horaFin").value("18:00"))
				.andExpect(jsonPath("$.estado").value("CONFIRMADA"))
				.andExpect(jsonPath("$.notificacionEnviada").value(true))
				.andExpect(jsonPath("$.mensaje").value("Reserva confirmada y correo enviado."))
				.andExpect(jsonPath("$.playerName").doesNotExist());
	}

	@Test
	void returnsCreatedReservationWhenEmailWasNotSent() throws Exception {
		String message = "Reserva confirmada, pero no se pudo enviar el correo.";
		when(reservationService.create(any())).thenReturn(response(false, message));

		mockMvc.perform(post("/api/reservas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(validRequest()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.notificacionEnviada").value(false))
				.andExpect(jsonPath("$.mensaje").value(message));
	}

	@Test
	void rejectsInvalidEmailWithoutCallingService() throws Exception {
		mockMvc.perform(post("/api/reservas")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"salaId":2,"jugadorNombre":"Juan","jugadorEmail":"invalid",
						 "fecha":"%s","horaInicio":"16:00","horaFin":"18:00"}
						""".formatted(LocalDate.now().plusDays(1))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value("jugadorEmail debe tener formato válido"));

		verify(reservationService, never()).create(any());
	}

	@Test
	void returnsConflictWithClearMessage() throws Exception {
		when(reservationService.create(any()))
				.thenThrow(new ReservationConflictException("El horario solicitado se cruza con una reserva confirmada."));

		mockMvc.perform(post("/api/reservas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(validRequest()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value("El horario solicitado se cruza con una reserva confirmada."));
	}

	@Test
	void rejectsPastDateAndInvalidTimeRange() throws Exception {
		mockMvc.perform(post("/api/reservas")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"salaId":2,"jugadorNombre":"Juan","jugadorEmail":"juan@example.com",
						 "fecha":"%s","horaInicio":"18:00","horaFin":"16:00"}
						""".formatted(LocalDate.now().minusDays(1))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").exists());
	}

	@Test
	void listsReservationsWithoutDateFilter() throws Exception {
		when(reservationService.findAll(null)).thenReturn(java.util.List.of(
				new ReservationView(7L, 2L, "PS5", "Juan", "juan@example.com",
						LocalDate.now().plusDays(1), LocalTime.of(16, 0), LocalTime.of(18, 0), "CONFIRMADA")));

		mockMvc.perform(get("/api/reservas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].jugadorNombre").value("Juan"))
				.andExpect(jsonPath("$[0].estado").value("CONFIRMADA"))
				.andExpect(jsonPath("$[0].notificacionEnviada").doesNotExist());

		verify(reservationService).findAll(null);
	}

	@Test
	void filtersReservationsByDate() throws Exception {
		LocalDate date = LocalDate.now().plusDays(2);
		when(reservationService.findAll(date)).thenReturn(java.util.List.of());

		mockMvc.perform(get("/api/reservas").param("fecha", date.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());

		verify(reservationService).findAll(date);
	}

	@Test
	void rejectsInvalidDateFilter() throws Exception {
		mockMvc.perform(get("/api/reservas").param("fecha", "not-a-date"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value("fecha debe tener formato YYYY-MM-DD"));
	}

	@Test
	void cancelsReservationAndReturnsNotificationResult() throws Exception {
		when(reservationService.cancel(7L)).thenReturn(new ReservationResponse(
				7L, 2L, "PS5", "Juan", "juan@example.com",
				LocalDate.now().plusDays(1), LocalTime.of(16, 0), LocalTime.of(18, 0),
				"CANCELADA", false, "Reserva cancelada, pero no se pudo enviar el correo de cancelación."));

		mockMvc.perform(patch("/api/reservas/7/cancelar"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("CANCELADA"))
				.andExpect(jsonPath("$.notificacionEnviada").value(false))
				.andExpect(jsonPath("$.mensaje").value(
						"Reserva cancelada, pero no se pudo enviar el correo de cancelación."));

		verify(reservationService).cancel(7L);
	}

	@Test
	void returnsNotFoundWhenReservationDoesNotExist() throws Exception {
		when(reservationService.cancel(404L))
				.thenThrow(new ReservationNotFoundException("No existe la reserva indicada."));

		mockMvc.perform(patch("/api/reservas/404/cancelar"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value("No existe la reserva indicada."));
	}

	private String validRequest() {
		return """
				{"salaId":2,"jugadorNombre":"Juan","jugadorEmail":"juan@example.com",
				 "fecha":"%s","horaInicio":"16:00","horaFin":"18:00"}
				""".formatted(LocalDate.now().plusDays(1));
	}

	private ReservationResponse response(boolean notificationSent, String message) {
		return new ReservationResponse(7L, 2L, "PS5", "Juan", "juan@example.com",
				LocalDate.now().plusDays(1), LocalTime.of(16, 0), LocalTime.of(18, 0),
				"CONFIRMADA", notificationSent, message);
	}
}
