package com.gamezone.reservas;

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
				request.startTime(), request.endTime());
	}
}
