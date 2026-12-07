package com.gamezone.reservas;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationPersistenceService {

	private final RoomRepository roomRepository;
	private final ReservationRepository reservationRepository;

	public ReservationPersistenceService(RoomRepository roomRepository,
			ReservationRepository reservationRepository) {
		this.roomRepository = roomRepository;
		this.reservationRepository = reservationRepository;
	}

	@Transactional
	public ReservationDetails create(ReservationRequest request) {
		Room room = roomRepository.findByIdForUpdate(request.roomId())
				.orElseThrow(() -> new ReservationInputException("La sala indicada no existe."));
		if (!room.isActive()) {
			throw new ReservationInputException("La sala indicada no está activa.");
		}

		boolean overlaps = reservationRepository
				.existsByRoom_IdAndDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
						request.roomId(),
						request.date(),
						ReservationStatus.CONFIRMED,
						request.endTime(),
						request.startTime());
		if (overlaps) {
			throw new ReservationConflictException(
					"El horario solicitado se cruza con una reserva confirmada.");
		}

		Reservation reservation = reservationRepository.saveAndFlush(new Reservation(
				room,
				request.playerName(),
				request.playerEmail(),
				request.date(),
				request.startTime(),
				request.endTime()));
		return new ReservationDetails(reservation.getId(), room.getId(), room.getName(),
				request.playerName(), request.playerEmail(), request.date(),
				request.startTime(), request.endTime(), reservation.getStatus());
	}

	@Transactional(readOnly = true)
	public List<ReservationView> findAll(LocalDate date) {
		List<Reservation> reservations = date == null
				? reservationRepository.findAllOrdered()
				: reservationRepository.findAllForDate(date);
		return reservations.stream().map(this::toView).toList();
	}

	@Transactional
	public CancellationDetails cancel(Long reservationId) {
		Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
				.orElseThrow(() -> new ReservationNotFoundException("No existe la reserva indicada."));
		boolean alreadyCancelled = reservation.getStatus() == ReservationStatus.CANCELLED;
		if (!alreadyCancelled) {
			reservation.cancel();
			reservationRepository.saveAndFlush(reservation);
		}
		return new CancellationDetails(toDetails(reservation), alreadyCancelled);
	}

	private ReservationView toView(Reservation reservation) {
		return new ReservationView(reservation.getId(), reservation.getRoomId(), reservation.getRoomName(),
				reservation.getPlayerName(), reservation.getPlayerEmail(), reservation.getDate(),
				reservation.getStartTime(), reservation.getEndTime(), reservation.getEstado());
	}

	private ReservationDetails toDetails(Reservation reservation) {
		return new ReservationDetails(reservation.getId(), reservation.getRoomId(), reservation.getRoomName(),
				reservation.getPlayerName(), reservation.getPlayerEmail(), reservation.getDate(),
				reservation.getStartTime(), reservation.getEndTime(), reservation.getStatus());
	}
}
