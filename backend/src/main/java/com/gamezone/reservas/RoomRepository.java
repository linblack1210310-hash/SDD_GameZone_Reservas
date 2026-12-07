package com.gamezone.reservas;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select room from Room room where room.id = :roomId")
	Optional<Room> findByIdForUpdate(@Param("roomId") @NonNull Long roomId);
}
