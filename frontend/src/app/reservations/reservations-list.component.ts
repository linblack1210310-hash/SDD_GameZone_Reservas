import { Component, inject, OnInit, signal } from '@angular/core';
import { ReservationService } from './reservation.service';
import { CancellationResult, ReservationView } from './reservation';

@Component({
  selector: 'app-reservations-list',
  templateUrl: './reservations-list.component.html',
  styleUrl: './reservations-list.component.css'
})
export class ReservationsListComponent implements OnInit {
  private readonly reservationService = inject(ReservationService);

  protected readonly reservations = signal<ReservationView[]>([]);
  protected readonly date = signal('');
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly feedback = signal<CancellationResult | null>(null);
  protected readonly cancellingId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadReservations();
  }

  protected onDateChange(event: Event): void {
    this.date.set((event.target as HTMLInputElement).value);
  }

  protected clearDate(): void {
    this.date.set('');
    this.loadReservations();
  }

  protected loadReservations(): void {
    this.loading.set(true);
    this.error.set(null);
    this.feedback.set(null);
    this.reservationService.listReservations(this.date() || undefined).subscribe({
      next: (reservations) => {
        this.reservations.set(reservations);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar las reservas.');
        this.loading.set(false);
      }
    });
  }

  protected cancelReservation(reservation: ReservationView): void {
    if (reservation.status !== 'CONFIRMADA' || this.cancellingId() !== null) {
      return;
    }

    this.cancellingId.set(reservation.id);
    this.error.set(null);
    this.feedback.set(null);
    this.reservationService.cancelReservation(reservation.id).subscribe({
      next: (result) => {
        this.reservations.update((reservations) =>
          reservations.map((item) => item.id === result.id ? result : item)
        );
        this.feedback.set(result);
        this.cancellingId.set(null);
      },
      error: () => {
        this.error.set('No se pudo cancelar la reserva.');
        this.cancellingId.set(null);
      }
    });
  }
}
