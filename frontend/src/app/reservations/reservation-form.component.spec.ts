import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReservationFormComponent } from './reservation-form.component';
import { Room } from '../rooms/room';

describe('ReservationFormComponent', () => {
  let httpTesting: HttpTestingController;
  const rooms: Room[] = [{
    id: 2,
    name: 'PS5',
    platform: 'PlayStation 5',
    capacity: 4,
    hourlyRate: 20000,
    active: true
  }];

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ReservationFormComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('does not send an invalid email and prevents an invalid time range', () => {
    const fixture = TestBed.createComponent(ReservationFormComponent);
    fixture.componentRef.setInput('rooms', rooms);
    fixture.detectChanges();
    fillRequiredFields(fixture, 'not-an-email', '16:00', '18:00');
    fixture.detectChanges();

    const button = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    expect(button.disabled).toBe(true);
    submit(fixture);
    httpTesting.expectNone('/api/reservas');

    setInput(fixture, '#reservation-player-email', 'player@example.com');
    setInput(fixture, '#reservation-end', '16:00');
    fixture.detectChanges();
    expect(button.disabled).toBe(true);
    submit(fixture);
    httpTesting.expectNone('/api/reservas');
  });

  it('shows that the reservation is confirmed when notification delivery fails', () => {
    const fixture = TestBed.createComponent(ReservationFormComponent);
    fixture.componentRef.setInput('rooms', rooms);
    fixture.detectChanges();
    fillRequiredFields(fixture, 'player@example.com', '16:00', '18:00');
    fixture.detectChanges();
    submit(fixture);

    const request = httpTesting.expectOne('/api/reservas');
    expect(request.request.method).toBe('POST');
    expect(request.request.body.salaId).toBe(2);
    request.flush({
      id: 10,
      salaId: 2,
      salaNombre: 'PS5',
      jugadorNombre: 'Juan',
      jugadorEmail: 'player@example.com',
      fecha: localDate(1),
      horaInicio: '16:00',
      horaFin: '18:00',
      estado: 'CONFIRMADA',
      notificacionEnviada: false,
      mensaje: 'Reserva confirmada, pero no se pudo enviar el correo.'
    });
    fixture.detectChanges();

    const status = fixture.nativeElement.querySelector('[role="status"]')?.textContent as string;
    expect(status).toContain('Notificación: correo no enviado.');
    expect(status).toContain('Reserva confirmada, pero no se pudo enviar el correo.');
  });

  it('shows when Resend accepts the confirmation notification', () => {
    const fixture = TestBed.createComponent(ReservationFormComponent);
    fixture.componentRef.setInput('rooms', rooms);
    fixture.detectChanges();
    fillRequiredFields(fixture, 'player@example.com', '16:00', '18:00');
    fixture.detectChanges();
    submit(fixture);

    httpTesting.expectOne('/api/reservas').flush({
      id: 11,
      salaId: 2,
      salaNombre: 'PS5',
      jugadorNombre: 'Juan',
      jugadorEmail: 'player@example.com',
      fecha: localDate(1),
      horaInicio: '16:00',
      horaFin: '18:00',
      estado: 'CONFIRMADA',
      notificacionEnviada: true,
      mensaje: 'Reserva confirmada y correo enviado.'
    });
    fixture.detectChanges();

    const status = fixture.nativeElement.querySelector('[role="status"]')?.textContent as string;
    expect(status).toContain('Notificación: correo aceptado por Resend.');
    expect(status).toContain('Reserva confirmada y correo enviado.');
  });

  it('shows a clear backend conflict message', () => {
    const fixture = TestBed.createComponent(ReservationFormComponent);
    fixture.componentRef.setInput('rooms', rooms);
    fixture.detectChanges();
    fillRequiredFields(fixture, 'player@example.com', '16:00', '18:00');
    fixture.detectChanges();
    submit(fixture);

    httpTesting.expectOne('/api/reservas').flush(
      { mensaje: 'El horario solicitado se cruza con una reserva confirmada.' },
      { status: 409, statusText: 'Conflict' }
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('El horario solicitado se cruza con una reserva confirmada.');
  });
});

function fillRequiredFields(
  fixture: ComponentFixture<ReservationFormComponent>,
  email: string,
  startTime: string,
  endTime: string
): void {
  const roomSelect = fixture.nativeElement.querySelector('#reservation-room') as HTMLSelectElement;
  roomSelect.selectedIndex = 1;
  roomSelect.dispatchEvent(new Event('change'));
  setInput(fixture, '#reservation-date', localDate(1));
  setInput(fixture, '#reservation-start', startTime);
  setInput(fixture, '#reservation-end', endTime);
  setInput(fixture, '#reservation-player-name', 'Juan');
  setInput(fixture, '#reservation-player-email', email);
  fixture.detectChanges();
}

function setInput(
  fixture: ComponentFixture<ReservationFormComponent>,
  selector: string,
  value: string
): void {
  const element = fixture.nativeElement.querySelector(selector) as HTMLInputElement;
  element.value = value;
  element.dispatchEvent(new Event('input'));
  element.dispatchEvent(new Event('change'));
}

function submit(
  fixture: ComponentFixture<ReservationFormComponent>
): void {
  fixture.nativeElement.querySelector('form')?.dispatchEvent(
    new Event('submit', { bubbles: true, cancelable: true })
  );
  fixture.detectChanges();
}

function localDate(daysFromToday: number): string {
  const date = new Date();
  date.setDate(date.getDate() + daysFromToday);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
}
