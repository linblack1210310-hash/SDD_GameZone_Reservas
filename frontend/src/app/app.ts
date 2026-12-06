import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly http = inject(HttpClient);

  protected readonly title = signal('GameZone');
  protected readonly apiStatus = signal('API: checking');

  constructor() {
    this.http.get<{ status: string }>('/api/health').subscribe({
      next: (response) => this.apiStatus.set(`API: ${response.status}`),
      error: () => this.apiStatus.set('API: unavailable')
    });
  }
}
