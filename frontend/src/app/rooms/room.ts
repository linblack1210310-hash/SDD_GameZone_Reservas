export interface Room {
  id: number;
  name: string;
  platform: string;
  capacity: number;
  hourlyRate: number;
  active: boolean;
}

export interface RoomApiResponse {
  id: number;
  nombre: string;
  plataforma: string;
  capacidad: number;
  tarifaHora: number;
  activa: boolean;
}
