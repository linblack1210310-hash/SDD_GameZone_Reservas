import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators
} from '@angular/forms';
import { Room } from '../rooms/room';
import { ReservationResult } from './reservation';
import { ReservationService } from './reservation.service';

const timeRangeValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const startTime: unknown = control.get('startTime')?.value;
  const endTime: unknown = control.get('endTime')?.value;

  if (typeof startTime !== 'string' || typeof endTime !== 'string' || !startTime || !endTime) {
    return null;
  }
  return endTime > startTime ? null : { invalidTimeRange: true };
};

const notPastDateValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const value: unknown = control.value;
  if (typeof value !== 'string' || !value) {
    return null;
  }
  return value >= getLocalDate(0) ? null : { pastDate: true };
};

const getLocalDate = (daysFromToday: number): string => {
  const date = new Date();
  date.setDate(date.getDate() + daysFromToday);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

const getApiErrorMessage = (error: unknown): string | null => {
  if (!(error instanceof HttpErrorResponse)) {
    return null;
  }
  const body: unknown = error.error;
  if (typeof body !== 'object' || body === null || !('mensaje' in body)) {
    return null;
  }
  return typeof body.mensaje === 'string' ? body.mensaje : null;
};

@Component({
  selector: 'app-reservation-form',
  imports: [ReactiveFormsModule],
  templateUrl: './reservation-form.component.html',
  styleUrl: './reservation-form.component.css'
})
export class ReservationFormComponent {
  private readonly reservationService = inject(ReservationService);

  readonly rooms = input<Room[]>([]);
  protected readonly minDate = getLocalDate(0);
  protected readonly submitting = signal(false);
  protected readonly result = signal<ReservationResult | null>(null);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly form = new FormGroup({
    roomId: new FormControl<number | null>(null, Validators.required),
    date: new FormControl(getLocalDate(1), {
      nonNullable: true,
      validators: [Validators.required, notPastDateValidator]
    }),
    startTime: new FormControl('', { nonNullable: true, validators: Validators.required }),
    endTime: new FormControl('', { nonNullable: true, validators: Validators.required }),
    playerName: new FormControl('', { nonNullable: true, validators: Validators.required }),
    playerEmail: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.email]
    })
  }, { validators: timeRangeValidator });

  protected submit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    if (value.roomId === null) {
      return;
    }

    this.submitting.set(true);
    this.errorMessage.set(null);
    this.result.set(null);

    this.reservationService.createReservation({
      roomId: value.roomId,
      playerName: value.playerName,
      playerEmail: value.playerEmail,
      date: value.date,
      startTime: value.startTime,
      endTime: value.endTime
    }).subscribe({
      next: (reservation) => {
        this.result.set(reservation);
        this.submitting.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(
          getApiErrorMessage(error) ?? 'No se pudo crear la reserva. Inténtalo nuevamente.'
        );
        this.submitting.set(false);
      }
    });
  }
}
