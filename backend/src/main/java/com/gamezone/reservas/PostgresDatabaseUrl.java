package com.gamezone.reservas;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public final class PostgresDatabaseUrl {

	private final String jdbcUrl;
	private final String username;
	private final String password;

	private PostgresDatabaseUrl(String jdbcUrl, String username, String password) {
		this.jdbcUrl = jdbcUrl;
		this.username = username;
		this.password = password;
	}

	public static PostgresDatabaseUrl parse(String databaseUrl) {
		if (databaseUrl == null || databaseUrl.isBlank()) {
			throw new IllegalArgumentException("DATABASE_URL must not be blank");
		}

		String uriValue = databaseUrl.regionMatches(true, 0, "jdbc:", 0, 5)
				? databaseUrl.substring(5)
				: databaseUrl;
		URI uri;
		try {
			uri = URI.create(uriValue);
		} catch (IllegalArgumentException exception) {
			throw new IllegalArgumentException("DATABASE_URL must be a valid PostgreSQL URI");
		}

		if (!"postgresql".equalsIgnoreCase(uri.getScheme())) {
			throw new IllegalArgumentException("DATABASE_URL must use the postgresql scheme");
		}

		String rawUserInfo = uri.getRawUserInfo();
		int separator = rawUserInfo == null ? -1 : rawUserInfo.indexOf(':');
		if (separator <= 0 || separator == rawUserInfo.length() - 1) {
			throw new IllegalArgumentException("DATABASE_URL must contain username and password");
		}
		if (uri.getHost() == null || uri.getRawPath() == null || uri.getRawPath().length() < 2) {
			throw new IllegalArgumentException("DATABASE_URL must contain a host and database name");
		}
		if (uri.getRawFragment() != null) {
			throw new IllegalArgumentException("DATABASE_URL must not contain a fragment");
		}

		String username = decode(rawUserInfo.substring(0, separator));
		String password = decode(rawUserInfo.substring(separator + 1));
		if (username.isBlank() || password.isBlank()) {
			throw new IllegalArgumentException("DATABASE_URL must contain username and password");
		}

		StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
		if (uri.getPort() != -1) {
			jdbcUrl.append(':').append(uri.getPort());
		}
		jdbcUrl.append(uri.getRawPath());
		if (uri.getRawQuery() != null) {
			jdbcUrl.append('?').append(uri.getRawQuery());
		}

		return new PostgresDatabaseUrl(jdbcUrl.toString(), username, password);
	}

	public String jdbcUrl() {
		return jdbcUrl;
	}

	public String username() {
		return username;
	}

	public String password() {
		return password;
	}

	private static String decode(String component) {
		return URLDecoder.decode(component.replace("+", "%2B"), StandardCharsets.UTF_8);
	}
}
