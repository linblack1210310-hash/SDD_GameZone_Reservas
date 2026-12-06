import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { RoomService } from './room.service';

describe('RoomService', () => {
  let service: RoomService;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(RoomService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('gets rooms from the API and maps the response to the frontend model', () => {
    let result: unknown;
    service.getRooms().subscribe((rooms) => result = rooms);

    const request = httpTesting.expectOne('/api/salas');
    expect(request.request.method).toBe('GET');
    request.flush([{
      id: 1,
      nombre: 'VR',
      plataforma: 'VR',
      capacidad: 2,
      tarifaHora: 30000,
      activa: true
    }]);

    expect(result).toEqual([{
      id: 1,
      name: 'VR',
      platform: 'VR',
      capacity: 2,
      hourlyRate: 30000,
      active: true
    }]);
  });
});
