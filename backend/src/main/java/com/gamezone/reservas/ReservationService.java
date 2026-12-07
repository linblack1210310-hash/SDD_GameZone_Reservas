package com.gamezone.reservas;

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
}
