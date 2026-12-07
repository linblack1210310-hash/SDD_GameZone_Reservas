package com.gamezone.reservas;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

	boolean existsByRoom_IdAndDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
			Long roomId,
			LocalDate date,
			ReservationStatus status,
			LocalTime newEndTime,
			LocalTime newStartTime);
}
