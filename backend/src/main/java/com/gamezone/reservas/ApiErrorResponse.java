package com.gamezone.reservas;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ApiErrorResponse(@JsonProperty("mensaje") String message) {
}
