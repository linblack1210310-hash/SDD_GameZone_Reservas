package com.gamezone.reservas;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "salas")
public class Room {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String name;

	@Column(nullable = false)
	private String platform;

	@Column(nullable = false)
	private int capacity;

	@Column(name = "tarifa_hora", nullable = false, precision = 10, scale = 2)
	private BigDecimal hourlyRate;

	@Column(nullable = false)
	private boolean active;

	protected Room() {
	}

	public Room(String name, String platform, int capacity, BigDecimal hourlyRate, boolean active) {
		this.name = name;
		this.platform = platform;
		this.capacity = capacity;
		this.hourlyRate = hourlyRate;
		this.active = active;
	}

	public Long getId() {
		return id;
	}

	@JsonProperty("nombre")
	public String getName() {
		return name;
	}

	@JsonProperty("plataforma")
	public String getPlatform() {
		return platform;
	}

	@JsonProperty("capacidad")
	public int getCapacity() {
		return capacity;
	}

	@JsonProperty("tarifaHora")
	public BigDecimal getHourlyRate() {
		return hourlyRate;
	}

	@JsonProperty("activa")
	public boolean isActive() {
		return active;
	}
}
