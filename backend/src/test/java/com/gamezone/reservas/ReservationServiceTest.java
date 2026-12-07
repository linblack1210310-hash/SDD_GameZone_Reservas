package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class ReservationServiceTest {

	private final ReservationPersistenceService persistenceService = mock(ReservationPersistenceService.class);
	private final NotificationClient notificationClient = mock(NotificationClient.class);
	private final ReservationService service = new ReservationService(persistenceService, notificationClient);

	@Test
	void returnsCreatedReservationWhenConfirmationEmailIsSent() {
		ReservationRequest request = request();
		ReservationDetails details = details();
		when(persistenceService.create(request)).thenReturn(details);

		ReservationResponse response = service.create(request);

		assertEquals(details.id(), response.id());
		assertEquals("CONFIRMADA", response.status());
		assertEquals(true, response.notificationSent());
		assertEquals("Reserva confirmada y correo enviado.", response.message());
		InOrder order = inOrder(persistenceService, notificationClient);
		order.verify(persistenceService).create(request);
		order.verify(notificationClient).sendConfirmation(details);
	}

	@Test
	void keepsCreatedReservationAndReturns201BodyWhenNotificationFails() {
		ReservationRequest request = request();
		ReservationDetails details = details();
		when(persistenceService.create(request)).thenReturn(details);
		org.mockito.Mockito.doThrow(new NotificationException("Worker unavailable", new RuntimeException()))
				.when(notificationClient).sendConfirmation(details);

		ReservationResponse response = service.create(request);

		assertEquals(details.id(), response.id());
		assertEquals("CONFIRMADA", response.status());
		assertEquals(false, response.notificationSent());
		assertEquals("Reserva confirmada, pero no se pudo enviar el correo.", response.message());
		InOrder order = inOrder(persistenceService, notificationClient);
		order.verify(persistenceService).create(request);
		order.verify(notificationClient).sendConfirmation(details);
		verifyNoMoreInteractions(persistenceService, notificationClient);
	}

	private ReservationRequest request() {
		return new ReservationRequest(2L, "Juan", "juan@example.com",
				LocalDate.now().plusDays(1), LocalTime.of(16, 0), LocalTime.of(18, 0));
	}

	private ReservationDetails details() {
		return new ReservationDetails(10L, 2L, "PS5", "Juan", "juan@example.com",
				LocalDate.now().plusDays(1), LocalTime.of(16, 0), LocalTime.of(18, 0));
	}
}
