package com.gamezone.reservas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
				+ "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration",
		"DATABASE_URL=postgresql://test:test@localhost/test"
})
class GameZoneReservasApplicationTests {

	@Test
	void contextLoads() {
	}

}
