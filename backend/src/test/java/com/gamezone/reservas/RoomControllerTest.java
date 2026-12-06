package com.gamezone.reservas;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RoomController.class)
class RoomControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RoomService roomService;

	@Test
	void returnsFiveRoomsWithContractFields() throws Exception {
		when(roomService.findAll()).thenReturn(List.of(
				new Room("VR", "VR", 2, BigDecimal.valueOf(30000), true),
				new Room("PC Gamer", "PC", 1, BigDecimal.valueOf(15000), true),
				new Room("PS5", "PlayStation 5", 4, BigDecimal.valueOf(20000), true),
				new Room("Xbox Series X", "Xbox Series X", 4, BigDecimal.valueOf(20000), true),
				new Room("Switch 2", "Nintendo Switch 2", 4, BigDecimal.valueOf(18000), true)));

		mockMvc.perform(get("/api/salas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(5)))
				.andExpect(jsonPath("$[0].nombre").value("VR"))
				.andExpect(jsonPath("$[0].capacidad").value(2))
				.andExpect(jsonPath("$[0].tarifaHora").value(30000))
				.andExpect(jsonPath("$[0].activa").value(true))
				.andExpect(jsonPath("$[0].name").doesNotExist());
	}
}
