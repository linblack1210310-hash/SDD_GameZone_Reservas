import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ReservationService } from './reservation.service';

describe('ReservationService', () => {
  let service: ReservationService;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(ReservationService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('posts contract field names and maps the created reservation', () => {
    let result: unknown;
    service.createReservation({
      roomId: 2,
      playerName: 'Juan',
      playerEmail: 'juan@example.com',
      date: '2026-12-07',
      startTime: '16:00',
      endTime: '18:00'
    }).subscribe((reservation) => result = reservation);

    const request = httpTesting.expectOne('/api/reservas');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      salaId: 2,
      jugadorNombre: 'Juan',
      jugadorEmail: 'juan@example.com',
      fecha: '2026-12-07',
      horaInicio: '16:00',
      horaFin: '18:00'
    });
    request.flush({
      id: 8,
      salaId: 2,
      salaNombre: 'PS5',
      jugadorNombre: 'Juan',
      jugadorEmail: 'juan@example.com',
      fecha: '2026-12-07',
      horaInicio: '16:00',
      horaFin: '18:00',
      estado: 'CONFIRMADA',
      notificacionEnviada: true,
      mensaje: 'Reserva confirmada y correo enviado.'
    });

    expect(result).toEqual({
      id: 8,
      roomId: 2,
      roomName: 'PS5',
      playerName: 'Juan',
      playerEmail: 'juan@example.com',
      date: '2026-12-07',
      startTime: '16:00',
      endTime: '18:00',
      status: 'CONFIRMADA',
      notificationSent: true,
      message: 'Reserva confirmada y correo enviado.'
    });
  });

  it('maps a saved reservation when the email was not sent', () => {
    let notificationSent: boolean | undefined;
    service.createReservation({
      roomId: 2,
      playerName: 'Juan',
      playerEmail: 'juan@example.com',
      date: '2026-12-07',
      startTime: '16:00',
      endTime: '18:00'
    }).subscribe((reservation) => notificationSent = reservation.notificationSent);

    httpTesting.expectOne('/api/reservas').flush({
      id: 8,
      salaId: 2,
      salaNombre: 'PS5',
      jugadorNombre: 'Juan',
      jugadorEmail: 'juan@example.com',
      fecha: '2026-12-07',
      horaInicio: '16:00',
      horaFin: '18:00',
      estado: 'CONFIRMADA',
      notificacionEnviada: false,
      mensaje: 'Reserva confirmada, pero no se pudo enviar el correo.'
    });

    expect(notificationSent).toBe(false);
  });

  it('propagates backend errors to the form', () => {
    let errorMessage: string | undefined;
    service.createReservation({
      roomId: 2,
      playerName: 'Juan',
      playerEmail: 'juan@example.com',
      date: '2026-12-07',
      startTime: '16:00',
      endTime: '18:00'
    }).subscribe({
      error: (error: { error: { mensaje: string } }) => errorMessage = error.error.mensaje
    });

    httpTesting.expectOne('/api/reservas').flush(
      { mensaje: 'El horario solicitado se cruza con una reserva confirmada.' },
      { status: 409, statusText: 'Conflict' }
    );

    expect(errorMessage).toBe('El horario solicitado se cruza con una reserva confirmada.');
  });

  it('lists reservations with an optional date filter and maps contract fields', () => {
    let reservations: unknown;
    service.listReservations('2026-12-07').subscribe((result) => reservations = result);

    const request = httpTesting.expectOne('/api/reservas?fecha=2026-12-07');
    expect(request.request.method).toBe('GET');
    request.flush([{
      id: 8,
      salaId: 2,
      salaNombre: 'PS5',
      jugadorNombre: 'Juan',
      jugadorEmail: 'juan@example.com',
      fecha: '2026-12-07',
      horaInicio: '16:00',
      horaFin: '18:00',
      estado: 'CANCELADA'
    }]);

    expect(reservations).toEqual([{
      id: 8,
      roomId: 2,
      roomName: 'PS5',
      playerName: 'Juan',
      playerEmail: 'juan@example.com',
      date: '2026-12-07',
      startTime: '16:00',
      endTime: '18:00',
      status: 'CANCELADA'
    }]);
  });

  it('lists all reservations without adding a date query parameter', () => {
    service.listReservations().subscribe();

    const request = httpTesting.expectOne('/api/reservas');
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });

  it('cancels a reservation and maps notification details', () => {
    let result: unknown;
    service.cancelReservation(8).subscribe((response) => result = response);

    const request = httpTesting.expectOne('/api/reservas/8/cancelar');
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toBeNull();
    request.flush({
      id: 8,
      salaId: 2,
      salaNombre: 'PS5',
      jugadorNombre: 'Juan',
      jugadorEmail: 'juan@example.com',
      fecha: '2026-12-07',
      horaInicio: '16:00',
      horaFin: '18:00',
      estado: 'CANCELADA',
      notificacionEnviada: false,
      mensaje: 'Reserva cancelada, pero no se pudo enviar el correo de cancelación.'
    });

    expect(result).toEqual({
      id: 8,
      roomId: 2,
      roomName: 'PS5',
      playerName: 'Juan',
      playerEmail: 'juan@example.com',
      date: '2026-12-07',
      startTime: '16:00',
      endTime: '18:00',
      status: 'CANCELADA',
      notificationSent: false,
      message: 'Reserva cancelada, pero no se pudo enviar el correo de cancelación.'
    });
  });
});
