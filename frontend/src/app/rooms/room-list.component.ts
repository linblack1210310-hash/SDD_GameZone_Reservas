import { Component, inject, OnInit, signal } from '@angular/core';
import { Room } from './room';
import { RoomService } from './room.service';
import { ReservationFormComponent } from '../reservations/reservation-form.component';
import { ReservationsListComponent } from '../reservations/reservations-list.component';

@Component({
  selector: 'app-room-list',
  imports: [ReservationFormComponent, ReservationsListComponent],
  templateUrl: './room-list.component.html',
  styleUrl: './room-list.component.css'
})
export class RoomListComponent implements OnInit {
  private readonly roomService = inject(RoomService);

  protected readonly rooms = signal<Room[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.roomService.getRooms().subscribe({
      next: (rooms) => {
        this.rooms.set(rooms);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el catálogo de salas.');
        this.loading.set(false);
      }
    });
  }
}
