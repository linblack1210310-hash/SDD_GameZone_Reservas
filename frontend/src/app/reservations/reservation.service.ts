import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import {
  CreateReservation,
  CancellationApiResponse,
  CancellationResult,
  ReservationApiRequest,
  ReservationApiResponse,
  ReservationApiView,
  ReservationResult,
  ReservationView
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

  listReservations(date?: string): Observable<ReservationView[]> {
    const request = date
      ? this.http.get<ReservationApiView[]>('/api/reservas', { params: { fecha: date } })
      : this.http.get<ReservationApiView[]>('/api/reservas');
    return request.pipe(map((reservations) => reservations.map((reservation) => this.mapReservation(reservation))));
  }

  cancelReservation(id: number): Observable<CancellationResult> {
    return this.http.patch<CancellationApiResponse>(`/api/reservas/${id}/cancelar`, null).pipe(
      map((response) => ({
        ...this.mapReservation(response),
        notificationSent: response.notificacionEnviada,
        message: response.mensaje
      }))
    );
  }

  private mapReservation(reservation: ReservationApiView): ReservationView {
    return {
      id: reservation.id,
      roomId: reservation.salaId,
      roomName: reservation.salaNombre,
      playerName: reservation.jugadorNombre,
      playerEmail: reservation.jugadorEmail,
      date: reservation.fecha,
      startTime: reservation.horaInicio,
      endTime: reservation.horaFin,
      status: reservation.estado
    };
  }
}
