package com.gamezone.reservas;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ReservationService.class);

	private final ReservationPersistenceService persistenceService;
	private final NotificationClient notificationClient;

	public ReservationService(ReservationPersistenceService persistenceService,
			NotificationClient notificationClient) {
		this.persistenceService = persistenceService;
		this.notificationClient = notificationClient;
	}

	public ReservationResponse create(ReservationRequest request) {
		ReservationDetails reservation = persistenceService.create(request);
		try {
			notificationClient.sendConfirmation(reservation);
			return reservation.toResponse(true, "Reserva confirmada y correo enviado.");
		} catch (NotificationException exception) {
			LOGGER.warn("Confirmation email failed for reservation {}", reservation.id());
			return reservation.toResponse(false,
					"Reserva confirmada, pero no se pudo enviar el correo.");
		}
	}

	public List<ReservationView> findAll(LocalDate date) {
		return persistenceService.findAll(date);
	}

	public ReservationResponse cancel(Long reservationId) {
		CancellationDetails cancellation = persistenceService.cancel(reservationId);
		if (cancellation.alreadyCancelled()) {
			return cancellation.reservation().toResponse(false,
					"La reserva ya estaba cancelada; no se envió un nuevo correo.");
		}

		try {
			notificationClient.sendCancellation(cancellation.reservation());
			return cancellation.reservation().toResponse(true,
					"Reserva cancelada y correo de cancelación enviado.");
		} catch (NotificationException exception) {
			LOGGER.warn("Cancellation email failed for reservation {}", reservationId);
			return cancellation.reservation().toResponse(false,
					"Reserva cancelada, pero no se pudo enviar el correo de cancelación.");
		}
	}
}
