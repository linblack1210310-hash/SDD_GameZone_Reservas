package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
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

	@Test
	void listsAllReservationsUsingOrderedRepositoryQuery() {
		LocalDate date = LocalDate.now().plusDays(1);
		List<Reservation> ordered = List.of(
				reservation("Early", date, LocalTime.of(10, 0), LocalTime.of(11, 0)),
				reservation("Late", date, LocalTime.of(12, 0), LocalTime.of(13, 0)));
		when(reservationRepository.findAllOrdered()).thenReturn(ordered);

		List<ReservationView> result = service.findAll(null);

		assertEquals(List.of("Early", "Late"), result.stream().map(ReservationView::playerName).toList());
		verify(reservationRepository).findAllOrdered();
		verify(reservationRepository, never()).findAllForDate(Mockito.any());
	}

	@Test
	void filtersReservationsByDate() {
		LocalDate date = LocalDate.now().plusDays(2);
		when(reservationRepository.findAllForDate(date))
				.thenReturn(List.of(reservation("Juan", date, LocalTime.of(16, 0), LocalTime.of(18, 0))));

		List<ReservationView> result = service.findAll(date);

		assertEquals(1, result.size());
		assertEquals(date, result.get(0).date());
		verify(reservationRepository).findAllForDate(date);
		verify(reservationRepository, never()).findAllOrdered();
	}

	@Test
	void cancelsConfirmedReservationAndMarksItsSlotAsReleased() {
		Reservation reservation = reservation("Juan", LocalDate.now().plusDays(1),
				LocalTime.of(16, 0), LocalTime.of(18, 0));
		when(reservationRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(reservation));
		when(reservationRepository.saveAndFlush(any(Reservation.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		CancellationDetails result = service.cancel(4L);

		assertFalse(result.alreadyCancelled());
		assertEquals("CANCELADA", result.reservation().toResponse(false, "").status());
		assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
		verify(reservationRepository).findByIdForUpdate(4L);
		verify(reservationRepository).saveAndFlush(reservation);
	}

	@Test
	void repeatedCancellationDoesNotPersistASecondTransition() {
		Reservation reservation = reservation("Juan", LocalDate.now().plusDays(1),
				LocalTime.of(16, 0), LocalTime.of(18, 0));
		reservation.cancel();
		when(reservationRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(reservation));

		CancellationDetails result = service.cancel(4L);

		assertTrue(result.alreadyCancelled());
		assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
		verify(reservationRepository).findByIdForUpdate(4L);
		verify(reservationRepository, never()).saveAndFlush(Mockito.any());
	}

	@Test
	void reportsMissingReservation() {
		when(reservationRepository.findByIdForUpdate(404L)).thenReturn(Optional.empty());

		assertThrows(ReservationNotFoundException.class, () -> service.cancel(404L));
		verify(reservationRepository).findByIdForUpdate(404L);
		verify(reservationRepository, never()).saveAndFlush(Mockito.any());
	}

	private Reservation reservation(String playerName, LocalDate date, LocalTime start, LocalTime end) {
		return new Reservation(room, playerName, "juan@example.com", date, start, end);
	}

	private ReservationRequest request(Long roomId, LocalDate date, LocalTime start, LocalTime end) {
		return new ReservationRequest(roomId, "Juan", "juan@example.com", date, start, end);
	}
}
