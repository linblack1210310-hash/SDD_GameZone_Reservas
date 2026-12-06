package com.gamezone.reservas;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class PostgresDataSourceConfiguration {

	@Bean
	DataSource dataSource(Environment environment) {
		PostgresDatabaseUrl connection = PostgresDatabaseUrl.parse(
				environment.getRequiredProperty("DATABASE_URL"));

		return DataSourceBuilder.create()
				.driverClassName("org.postgresql.Driver")
				.url(connection.jdbcUrl())
				.username(connection.username())
				.password(connection.password())
				.build();
	}
}
