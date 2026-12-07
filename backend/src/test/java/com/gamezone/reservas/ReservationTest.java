package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class ReservationTest {

	@Test
	void newReservationStartsConfirmedAndExposesContractFields() {
		Room room = new Room("PS5", "PlayStation 5", 4, BigDecimal.valueOf(20000), true);
		Reservation reservation = new Reservation(room, "Juan", "juan@example.com",
				LocalDate.of(2026, 12, 7), LocalTime.of(16, 0), LocalTime.of(18, 0));

		assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
		assertEquals("CONFIRMADA", reservation.getEstado());
		assertEquals("PS5", reservation.getRoomName());
		assertEquals("Juan", reservation.getPlayerName());
		assertEquals("juan@example.com", reservation.getPlayerEmail());
		assertEquals(LocalDate.of(2026, 12, 7), reservation.getDate());
		assertEquals(LocalTime.of(16, 0), reservation.getStartTime());
		assertEquals(LocalTime.of(18, 0), reservation.getEndTime());
	}
}
