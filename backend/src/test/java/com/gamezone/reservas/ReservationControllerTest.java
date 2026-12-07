package com.gamezone.reservas;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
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
