package com.gamezone.reservas;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getAllErrors().stream()
				.map(error -> error.getDefaultMessage())
				.filter(Objects::nonNull)
				.findFirst()
				.orElse("Los datos de la reserva no son válidos.");
		return ResponseEntity.badRequest().body(new ApiErrorResponse(message));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleUnreadableRequest() {
		return ResponseEntity.badRequest()
				.body(new ApiErrorResponse("La solicitud contiene un formato inválido."));
	}

	@ExceptionHandler(ReservationInputException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidReservation(ReservationInputException exception) {
		return ResponseEntity.badRequest().body(new ApiErrorResponse(exception.getMessage()));
	}

	@ExceptionHandler(ReservationConflictException.class)
	public ResponseEntity<ApiErrorResponse> handleReservationConflict(ReservationConflictException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ApiErrorResponse(exception.getMessage()));
	}

	@ExceptionHandler(ReservationNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleReservationNotFound(ReservationNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new ApiErrorResponse(exception.getMessage()));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidParameter(MethodArgumentTypeMismatchException exception) {
		String message = "fecha".equals(exception.getName())
				? "fecha debe tener formato YYYY-MM-DD"
				: "El parámetro indicado no es válido.";
		return ResponseEntity.badRequest().body(new ApiErrorResponse(message));
	}
}
