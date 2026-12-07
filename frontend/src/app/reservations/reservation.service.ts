import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import {
  CreateReservation,
  ReservationApiRequest,
  ReservationApiResponse,
  ReservationResult
} from './reservation';

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private readonly http = inject(HttpClient);

  createReservation(reservation: CreateReservation): Observable<ReservationResult> {
    const request: ReservationApiRequest = {
      salaId: reservation.roomId,
      jugadorNombre: reservation.playerName,
      jugadorEmail: reservation.playerEmail,
      fecha: reservation.date,
      horaInicio: reservation.startTime,
      horaFin: reservation.endTime
    };

    return this.http.post<ReservationApiResponse>('/api/reservas', request).pipe(
      map((response) => ({
        id: response.id,
        roomId: response.salaId,
        roomName: response.salaNombre,
        playerName: response.jugadorNombre,
        playerEmail: response.jugadorEmail,
        date: response.fecha,
        startTime: response.horaInicio,
        endTime: response.horaFin,
        status: response.estado,
        notificationSent: response.notificacionEnviada,
        message: response.mensaje
      }))
    );
  }
}
