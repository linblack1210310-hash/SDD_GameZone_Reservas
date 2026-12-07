package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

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

	@Test
	void sendsCancellationAfterPersistenceAndReturnsSuccessfulResponse() {
		ReservationDetails cancelled = cancelledDetails();
		when(persistenceService.cancel(10L)).thenReturn(new CancellationDetails(cancelled, false));

		ReservationResponse response = service.cancel(10L);

		assertEquals("CANCELADA", response.status());
		assertEquals(true, response.notificationSent());
		assertEquals("Reserva cancelada y correo de cancelación enviado.", response.message());
		InOrder order = inOrder(persistenceService, notificationClient);
		order.verify(persistenceService).cancel(10L);
		order.verify(notificationClient).sendCancellation(cancelled);
	}

	@Test
	void doesNotResendNotificationForRepeatedCancellation() {
		when(persistenceService.cancel(10L))
				.thenReturn(new CancellationDetails(cancelledDetails(), true));

		ReservationResponse response = service.cancel(10L);

		assertEquals("CANCELADA", response.status());
		assertEquals(false, response.notificationSent());
		assertEquals("La reserva ya estaba cancelada; no se envió un nuevo correo.", response.message());
		org.mockito.Mockito.verify(persistenceService).cancel(10L);
		verifyNoMoreInteractions(persistenceService, notificationClient);
	}

	@Test
	void keepsCancellationWhenNotificationFails() {
		ReservationDetails cancelled = cancelledDetails();
		when(persistenceService.cancel(10L)).thenReturn(new CancellationDetails(cancelled, false));
		org.mockito.Mockito.doThrow(new NotificationException("Worker unavailable", new RuntimeException()))
				.when(notificationClient).sendCancellation(cancelled);

		ReservationResponse response = service.cancel(10L);

		assertEquals("CANCELADA", response.status());
		assertEquals(false, response.notificationSent());
		assertEquals("Reserva cancelada, pero no se pudo enviar el correo de cancelación.", response.message());
		InOrder order = inOrder(persistenceService, notificationClient);
		order.verify(persistenceService).cancel(10L);
		order.verify(notificationClient).sendCancellation(cancelled);
		verifyNoMoreInteractions(persistenceService, notificationClient);
	}

	@Test
	void delegatesReservationListingWithOptionalDate() {
		LocalDate date = LocalDate.now().plusDays(1);
		List<ReservationView> reservations = List.of();
		when(persistenceService.findAll(date)).thenReturn(reservations);

		assertEquals(reservations, service.findAll(date));

		org.mockito.Mockito.verify(persistenceService).findAll(date);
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

	private ReservationDetails cancelledDetails() {
		return new ReservationDetails(10L, 2L, "PS5", "Juan", "juan@example.com",
				LocalDate.now().plusDays(1), LocalTime.of(16, 0), LocalTime.of(18, 0),
				ReservationStatus.CANCELLED);
	}
}
