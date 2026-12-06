package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class RoomServiceTest {

	@Test
	void returnsRoomsFromRepository() {
		RoomRepository repository = Mockito.mock(RoomRepository.class);
		List<Room> rooms = List.of(new Room("VR", "VR", 2, BigDecimal.valueOf(30000), true));
		when(repository.findAll()).thenReturn(rooms);

		List<Room> result = new RoomService(repository).findAll();

		assertEquals(rooms, result);
		verify(repository).findAll();
	}
}
