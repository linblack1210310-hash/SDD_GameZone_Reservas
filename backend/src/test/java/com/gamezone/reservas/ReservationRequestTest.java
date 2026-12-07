package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ReservationRequestTest {

	private static Validator validator;
	private static AutoCloseable validatorFactory;

	@BeforeAll
	static void setUpValidator() {
		var factory = Validation.buildDefaultValidatorFactory();
		validatorFactory = factory::close;
		validator = factory.getValidator();
	}

	@AfterAll
	static void closeValidator() throws Exception {
		validatorFactory.close();
	}

	@Test
	void acceptsValidReservation() {
		ReservationRequest request = new ReservationRequest(1L, "Juan", "juan@example.com",
				LocalDate.now().plusDays(1), LocalTime.of(16, 0), LocalTime.of(18, 0));

		assertTrue(validator.validate(request).isEmpty());
	}

	@Test
	void rejectsInvalidEmailPastDateAndNonPositiveDuration() {
		ReservationRequest request = new ReservationRequest(0L, " ", "invalid-email",
				LocalDate.now().minusDays(1), LocalTime.of(18, 0), LocalTime.of(18, 0));
		Set<String> violations = validator.validate(request).stream()
				.map(violation -> violation.getPropertyPath().toString())
				.collect(java.util.stream.Collectors.toSet());

		assertTrue(violations.contains("roomId"));
		assertTrue(violations.contains("playerName"));
		assertTrue(violations.contains("playerEmail"));
		assertTrue(violations.contains("date"));
		assertTrue(violations.contains("timeRangeValid"));
	}

	@Test
	void rejectsMissingRequiredFields() {
		ReservationRequest request = new ReservationRequest(null, null, null, null, null, null);

		assertTrue(validator.validate(request).size() >= 6);
	}
}
