package com.gamezone.reservas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PostgresDatabaseUrlTest {

	@Test
	void convertsNeonUriAndDecodesCredentials() {
		PostgresDatabaseUrl connection = PostgresDatabaseUrl.parse(
				"postgresql://test%2Buser:p%40ss%3Aword@db.example:5432/gamezone?sslmode=require");

		assertEquals("jdbc:postgresql://db.example:5432/gamezone?sslmode=require", connection.jdbcUrl());
		assertEquals("test+user", connection.username());
		assertEquals("p@ss:word", connection.password());
	}

	@Test
	void acceptsJdbcPrefixedPostgresUri() {
		PostgresDatabaseUrl connection = PostgresDatabaseUrl.parse(
				"jdbc:postgresql://test:secret@db.example/gamezone?sslmode=require");

		assertEquals("jdbc:postgresql://db.example/gamezone?sslmode=require", connection.jdbcUrl());
	}

	@Test
	void rejectsMalformedUrlWithoutEchoingCredentials() {
		String suppliedUrl = "postgresql://private-user:private-password@/database";

		IllegalArgumentException exception = assertThrows(
				IllegalArgumentException.class,
				() -> PostgresDatabaseUrl.parse(suppliedUrl));

		assertFalse(exception.getMessage().contains("private-user"));
		assertFalse(exception.getMessage().contains("private-password"));
	}
}
