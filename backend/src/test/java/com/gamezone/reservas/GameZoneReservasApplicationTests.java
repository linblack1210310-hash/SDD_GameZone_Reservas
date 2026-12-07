package com.gamezone.reservas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
		"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
				+ "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
				+ "org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration",
		"DATABASE_URL=postgresql://test:test@localhost/test?sslmode=require"
})
class GameZoneReservasApplicationTests {

	@MockitoBean
	private RoomRepository roomRepository;

	@MockitoBean
	private ReservationRepository reservationRepository;

	@Test
	void contextLoads() {
	}

}
