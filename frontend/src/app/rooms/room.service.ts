import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Room, RoomApiResponse } from './room';

@Injectable({ providedIn: 'root' })
export class RoomService {
  private readonly http = inject(HttpClient);

  getRooms(): Observable<Room[]> {
    return this.http.get<RoomApiResponse[]>('/api/salas').pipe(
      map((rooms) => rooms.map((room) => ({
        id: room.id,
        name: room.nombre,
        platform: room.plataforma,
        capacity: room.capacidad,
        hourlyRate: room.tarifaHora,
        active: room.activa
      })))
    );
  }
}
