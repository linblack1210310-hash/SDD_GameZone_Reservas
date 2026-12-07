package com.gamezone.reservas;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservas")
public class Reservation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "sala_id", nullable = false)
	private Room room;

	@Column(name = "jugador_nombre", nullable = false)
	private String playerName;

	@Column(name = "jugador_email", nullable = false)
	private String playerEmail;

	@Column(name = "fecha", nullable = false)
	private LocalDate date;

	@Column(name = "hora_inicio", nullable = false)
	private LocalTime startTime;

	@Column(name = "hora_fin", nullable = false)
	private LocalTime endTime;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private ReservationStatus status;

	protected Reservation() {
	}

	public Reservation(Room room, String playerName, String playerEmail, LocalDate date,
			LocalTime startTime, LocalTime endTime) {
		this.room = room;
		this.playerName = playerName;
		this.playerEmail = playerEmail;
		this.date = date;
		this.startTime = startTime;
		this.endTime = endTime;
		this.status = ReservationStatus.CONFIRMED;
	}

	@JsonProperty("id")
	public Long getId() {
		return id;
	}

	@JsonProperty("salaId")
	public Long getRoomId() {
		return room.getId();
	}

	@JsonProperty("salaNombre")
	public String getRoomName() {
		return room.getName();
	}

	@JsonProperty("jugadorNombre")
	public String getPlayerName() {
		return playerName;
	}

	@JsonProperty("jugadorEmail")
	public String getPlayerEmail() {
		return playerEmail;
	}

	@JsonProperty("fecha")
	public LocalDate getDate() {
		return date;
	}

	@JsonProperty("horaInicio")
	public LocalTime getStartTime() {
		return startTime;
	}

	@JsonProperty("horaFin")
	public LocalTime getEndTime() {
		return endTime;
	}

	@JsonProperty("estado")
	public String getEstado() {
		return status == ReservationStatus.CONFIRMED ? "CONFIRMADA" : "CANCELADA";
	}

	ReservationStatus getStatus() {
		return status;
	}

	void cancel() {
		status = ReservationStatus.CANCELLED;
	}
}
