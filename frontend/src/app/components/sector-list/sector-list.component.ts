import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SectorService } from '../../services/sector.service';
import { Sector } from '../../models/sector.model';

@Component({
  selector: 'app-sector-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './sector-list.component.html',
  styleUrls: ['./sector-list.component.css'],
})
export class SectorListComponent {
  private readonly api = inject(SectorService);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  sectors: Sector[] = [];

  constructor() {
    this.api.list().subscribe({
      next: (data) => { this.sectors = data; this.loading.set(false); },
      error: (err) => { this.error.set(err?.message ?? 'Failed to load'); this.loading.set(false); },
    });
  }
}
