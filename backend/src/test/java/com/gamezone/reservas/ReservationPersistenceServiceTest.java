package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ReservationPersistenceServiceTest {

	private final Room room = new Room("PS5", "PlayStation 5", 4, BigDecimal.valueOf(20000), true);
	private final RoomRepository roomRepository = Mockito.mock(RoomRepository.class);
	private final ReservationRepository reservationRepository = Mockito.mock(ReservationRepository.class);
	private final ReservationPersistenceService service = new ReservationPersistenceService(
			roomRepository, reservationRepository);

	static Stream<Arguments> overlappingIntervals() {
		return Stream.of(
				Arguments.of(LocalTime.of(16, 0), LocalTime.of(18, 0)),
				Arguments.of(LocalTime.of(17, 0), LocalTime.of(19, 0)),
				Arguments.of(LocalTime.of(15, 0), LocalTime.of(17, 0)));
	}

	@ParameterizedTest
	@MethodSource("overlappingIntervals")
	void rejectsExactAndPartialOverlaps(LocalTime start, LocalTime end) {
		ReservationRequest request = request(3L, LocalDate.now().plusDays(1), start, end);
		when(roomRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(room));
		when(reservationRepository
				.existsByRoom_IdAndDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
						3L, request.date(), ReservationStatus.CONFIRMED, end, start))
				.thenReturn(true);

		assertThrows(ReservationConflictException.class, () -> service.create(request));

		verify(reservationRepository, never()).saveAndFlush(Mockito.any());
	}

	@Test
	void acceptsAdjacentIntervalAndUsesRequestedRoomAndDate() {
		LocalDate date = LocalDate.now().plusDays(1);
		ReservationRequest request = request(8L, date, LocalTime.of(18, 0), LocalTime.of(19, 0));
		when(roomRepository.findByIdForUpdate(8L)).thenReturn(Optional.of(room));
		when(reservationRepository
				.existsByRoom_IdAndDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
						8L, date, ReservationStatus.CONFIRMED,
						LocalTime.of(19, 0), LocalTime.of(18, 0)))
				.thenReturn(false);
		when(reservationRepository.saveAndFlush(any(Reservation.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		service.create(request);

		verify(reservationRepository).existsByRoom_IdAndDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
				8L, date, ReservationStatus.CONFIRMED, LocalTime.of(19, 0), LocalTime.of(18, 0));
		verify(reservationRepository).saveAndFlush(Mockito.any(Reservation.class));
	}

	@Test
	void rejectsInactiveRoomBeforeCheckingOrSavingReservation() {
		Room inactiveRoom = new Room("PC Gamer", "PC", 1, BigDecimal.valueOf(15000), false);
		when(roomRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(inactiveRoom));
		ReservationRequest request = request(2L, LocalDate.now().plusDays(1),
				LocalTime.of(10, 0), LocalTime.of(11, 0));

		assertEquals("La sala indicada no está activa.",
				assertThrows(ReservationInputException.class, () -> service.create(request)).getMessage());

		verify(reservationRepository, never())
				.existsByRoom_IdAndDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
						Mockito.anyLong(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
		verify(reservationRepository, never()).saveAndFlush(Mockito.any());
	}

	private ReservationRequest request(Long roomId, LocalDate date, LocalTime start, LocalTime end) {
		return new ReservationRequest(roomId, "Juan", "juan@example.com", date, start, end);
	}
}
