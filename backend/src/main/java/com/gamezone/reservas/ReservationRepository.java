package com.gamezone.reservas;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

	boolean existsByRoom_IdAndDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
			Long roomId,
			LocalDate date,
			ReservationStatus status,
			LocalTime newEndTime,
			LocalTime newStartTime);

	@Query("select reservation from Reservation reservation "
			+ "order by reservation.date asc, reservation.startTime asc, reservation.id asc")
	List<Reservation> findAllOrdered();

	@Query("select reservation from Reservation reservation "
			+ "where reservation.date = :date "
			+ "order by reservation.date asc, reservation.startTime asc, reservation.id asc")
	List<Reservation> findAllForDate(@Param("date") LocalDate date);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select reservation from Reservation reservation where reservation.id = :reservationId")
	Optional<Reservation> findByIdForUpdate(@Param("reservationId") Long reservationId);
}
