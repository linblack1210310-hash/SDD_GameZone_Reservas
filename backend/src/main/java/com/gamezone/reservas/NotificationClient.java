package com.gamezone.reservas;

public interface NotificationClient {

	void sendConfirmation(ReservationDetails reservation);

	void sendCancellation(ReservationDetails reservation);
}
