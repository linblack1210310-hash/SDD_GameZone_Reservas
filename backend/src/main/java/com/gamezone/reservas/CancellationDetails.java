package com.gamezone.reservas;

public record CancellationDetails(ReservationDetails reservation, boolean alreadyCancelled) {
}
