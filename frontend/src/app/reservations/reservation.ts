export interface CreateReservation {
  roomId: number;
  playerName: string;
  playerEmail: string;
  date: string;
  startTime: string;
  endTime: string;
}

export interface ReservationApiRequest {
  salaId: number;
  jugadorNombre: string;
  jugadorEmail: string;
  fecha: string;
  horaInicio: string;
  horaFin: string;
}

export interface ReservationApiResponse {
  id: number;
  salaId: number;
  salaNombre: string;
  jugadorNombre: string;
  jugadorEmail: string;
  fecha: string;
  horaInicio: string;
  horaFin: string;
  estado: 'CONFIRMADA';
  notificacionEnviada: boolean;
  mensaje: string;
}

export interface ReservationResult {
  id: number;
  roomId: number;
  roomName: string;
  playerName: string;
  playerEmail: string;
  date: string;
  startTime: string;
  endTime: string;
  status: 'CONFIRMADA';
  notificationSent: boolean;
  message: string;
}
