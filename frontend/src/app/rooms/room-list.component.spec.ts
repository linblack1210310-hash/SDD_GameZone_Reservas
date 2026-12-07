import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RoomListComponent } from './room-list.component';

describe('RoomListComponent', () => {
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RoomListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('renders five room cards with name, capacity, and hourly rate', () => {
    const fixture = TestBed.createComponent(RoomListComponent);
    fixture.detectChanges();

    httpTesting.expectOne('/api/salas').flush([
      { id: 1, nombre: 'VR', plataforma: 'VR', capacidad: 2, tarifaHora: 30000, activa: true },
      { id: 2, nombre: 'PC Gamer', plataforma: 'PC', capacidad: 1, tarifaHora: 15000, activa: true },
      { id: 3, nombre: 'PS5', plataforma: 'PlayStation 5', capacidad: 4, tarifaHora: 20000, activa: true },
      { id: 4, nombre: 'Xbox Series X', plataforma: 'Xbox Series X', capacidad: 4, tarifaHora: 20000, activa: true },
      { id: 5, nombre: 'Switch 2', plataforma: 'Nintendo Switch 2', capacidad: 4, tarifaHora: 18000, activa: true }
    ]);
    httpTesting.expectOne('/api/reservas').flush([]);
    fixture.detectChanges();

    const cards = fixture.nativeElement.querySelectorAll('.room-card');
    expect(cards.length).toBe(5);
    expect(cards[0].textContent).toContain('VR');
    expect(cards[0].textContent).toContain('Capacidad: 2');
    expect(cards[0].textContent).toContain('Tarifa: 30000 por hora');
    expect(fixture.nativeElement.textContent).toContain('Xbox Series X');
    expect(fixture.nativeElement.textContent).toContain('Switch 2');
  });

  it('shows an error when the catalog request fails', () => {
    const fixture = TestBed.createComponent(RoomListComponent);
    fixture.detectChanges();

    httpTesting.expectOne('/api/salas').flush('Unavailable', {
      status: 500,
      statusText: 'Server Error'
    });
    httpTesting.expectOne('/api/reservas').flush([]);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('No se pudo cargar el catálogo de salas.');
    expect(fixture.nativeElement.querySelectorAll('.room-card').length).toBe(0);
  });
});
