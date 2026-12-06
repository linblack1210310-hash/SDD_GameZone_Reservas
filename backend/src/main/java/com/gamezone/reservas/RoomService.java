package com.gamezone.reservas;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class RoomService {

	private final RoomRepository roomRepository;

	public RoomService(RoomRepository roomRepository) {
		this.roomRepository = roomRepository;
	}

	public List<Room> findAll() {
		return roomRepository.findAll();
	}
}
