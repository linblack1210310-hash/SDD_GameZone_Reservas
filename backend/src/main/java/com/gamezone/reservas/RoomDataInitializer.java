package com.gamezone.reservas;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RoomDataInitializer implements CommandLineRunner {

	private final RoomRepository roomRepository;

	public RoomDataInitializer(RoomRepository roomRepository) {
		this.roomRepository = roomRepository;
	}

	@Override
	public void run(String... args) {
		if (roomRepository.count() == 0) {
			roomRepository.saveAll(List.of(
					new Room("VR", "VR", 2, BigDecimal.valueOf(30000), true),
					new Room("PC Gamer", "PC", 1, BigDecimal.valueOf(15000), true),
					new Room("PS5", "PlayStation 5", 4, BigDecimal.valueOf(20000), true),
					new Room("Xbox Series X", "Xbox Series X", 4, BigDecimal.valueOf(20000), true),
					new Room("Switch 2", "Nintendo Switch 2", 4, BigDecimal.valueOf(18000), true)));
		}
	}
}
