package com.gamezone.reservas;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class RoomDataInitializerTest {

	@Test
	void seedsFiveRoomsOnlyOnce() {
		RoomRepository roomRepository = Mockito.mock(RoomRepository.class);
		when(roomRepository.count()).thenReturn(0L, 5L);
		RoomDataInitializer initializer = new RoomDataInitializer(roomRepository);

		initializer.run();
		initializer.run();

		verify(roomRepository, times(1)).saveAll(argThat(rooms -> {
			List<String> names = StreamSupport.stream(rooms.spliterator(), false)
					.map(Room::getName)
					.toList();
			return names.equals(List.of("VR", "PC Gamer", "PS5", "Xbox Series X", "Switch 2"));
		}));
	}
}
