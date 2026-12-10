import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ReservationsListComponent } from './reservations-list.component';

const confirmedReservation = {
  id: 8,
  salaId: 2,
  salaNombre: 'PS5',
  jugadorNombre: 'Juan',
  jugadorEmail: 'juan@example.com',
  fecha: '2026-12-07',
  horaInicio: '16:00',
  horaFin: '18:00',
  estado: 'CONFIRMADA'
};

const cancelledReservation = {
  ...confirmedReservation,
  estado: 'CANCELADA'
};

describe('ReservationsListComponent', () => {
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ReservationsListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('renders reservation rows and only offers cancellation for confirmed reservations', () => {
    const fixture = TestBed.createComponent(ReservationsListComponent);
    fixture.detectChanges();

    httpTesting.expectOne('/api/reservas').flush([
      confirmedReservation,
      { ...cancelledReservation, id: 9, jugadorNombre: 'Ana' }
    ]);
    fixture.detectChanges();

    const rows = fixture.nativeElement.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('CONFIRMADA');
    expect(rows[0].querySelector('button')?.textContent).toContain('Cancelar');
    expect(rows[1].textContent).toContain('CANCELADA');
    expect(rows[1].querySelector('button')).toBeNull();
  });

  it('filters by date and updates a cancelled row even when notification fails', () => {
    const fixture = TestBed.createComponent(ReservationsListComponent);
    fixture.detectChanges();
    httpTesting.expectOne('/api/reservas').flush([confirmedReservation]);
    fixture.detectChanges();

    const dateInput = fixture.nativeElement.querySelector('#reservation-date') as HTMLInputElement;
    dateInput.value = '2026-12-07';
    dateInput.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    fixture.nativeElement.querySelector('.filter button').click();

    httpTesting.expectOne('/api/reservas?fecha=2026-12-07').flush([confirmedReservation]);
    fixture.detectChanges();
    fixture.nativeElement.querySelector('tbody button').click();

    const cancelRequest = httpTesting.expectOne('/api/reservas/8/cancelar');
    expect(cancelRequest.request.method).toBe('PATCH');
    cancelRequest.flush({
      ...cancelledReservation,
      notificacionEnviada: false,
      mensaje: 'Reserva cancelada, pero no se pudo enviar el correo de cancelación.'
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('tbody').textContent).toContain('CANCELADA');
    const status = fixture.nativeElement.querySelector('[role="status"]').textContent as string;
    expect(status).toContain('Notificación: correo no enviado.');
    expect(status).toContain('no se pudo enviar el correo');
    expect(fixture.nativeElement.querySelector('tbody button')).toBeNull();
  });

  it('shows when Resend accepts the cancellation notification', () => {
    const fixture = TestBed.createComponent(ReservationsListComponent);
    fixture.detectChanges();
    httpTesting.expectOne('/api/reservas').flush([confirmedReservation]);
    fixture.detectChanges();
    fixture.nativeElement.querySelector('tbody button').click();

    httpTesting.expectOne('/api/reservas/8/cancelar').flush({
      ...cancelledReservation,
      notificacionEnviada: true,
      mensaje: 'Reserva cancelada y correo de cancelación enviado.'
    });
    fixture.detectChanges();

    const status = fixture.nativeElement.querySelector('[role="status"]').textContent as string;
    expect(status).toContain('Notificación: correo aceptado por Resend.');
    expect(status).toContain('Reserva cancelada y correo de cancelación enviado.');
  });

  it('shows an error when loading reservations fails', () => {
    const fixture = TestBed.createComponent(ReservationsListComponent);
    fixture.detectChanges();

    httpTesting.expectOne('/api/reservas').flush('Unavailable', {
      status: 500,
      statusText: 'Server Error'
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('No se pudieron cargar las reservas.');
  });

  it('shows cancellation errors without changing reservation state', () => {
    const fixture = TestBed.createComponent(ReservationsListComponent);
    fixture.detectChanges();
    httpTesting.expectOne('/api/reservas').flush([confirmedReservation]);
    fixture.detectChanges();
    fixture.nativeElement.querySelector('tbody button').click();

    httpTesting.expectOne('/api/reservas/8/cancelar').flush('Unavailable', {
      status: 500,
      statusText: 'Server Error'
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('tbody').textContent).toContain('CONFIRMADA');
    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('No se pudo cancelar la reserva.');
  });
});
