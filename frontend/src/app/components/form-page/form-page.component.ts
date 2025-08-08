import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { SectorService, SubmissionReq, SubmissionRes } from '../../services/sector.service';
import { Sector } from '../../models/sector.model';
import { toSignal } from '@angular/core/rxjs-interop';
import { map, startWith } from 'rxjs';

type FlatOption = { id: number; name: string; depth: number };

@Component({
  selector: 'app-form-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './form-page.component.html',
  styleUrls: ['./form-page.component.css'],
})
export class FormPageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(SectorService);

  sectors = signal<Sector[]>([]);
  loading = signal(true);
  saving = signal(false);
  error = signal<string | null>(null);
  ok = signal<string | null>(null);

  form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(200)]],
    sectors: this.fb.control<number[]>(
      [],
      [c => (c.value && c.value.length > 0 ? null : { required: true })]
    ),
    agree: [false, Validators.requiredTrue],
  });

  private sectorsCtrl = this.form.get('sectors')!;
  selectedIds = toSignal(
    this.sectorsCtrl.valueChanges.pipe(
      startWith(this.sectorsCtrl.value as number[] | null),
      map(v => v ?? [])
    ),
    { initialValue: [] as number[] }
  );

  flatOptions = computed<FlatOption[]>(() => {
    const all = this.sectors();
    const byParent = new Map<number | null, Sector[]>();
    for (const s of all) {
      const key = s.parentId ?? null;
      const arr = byParent.get(key) ?? [];
      arr.push(s);
      byParent.set(key, arr);
    }
    for (const arr of byParent.values()) arr.sort((a, b) => a.name.localeCompare(b.name));

    const out: FlatOption[] = [];
    const walk = (parentId: number | null, depth: number) => {
      const kids = byParent.get(parentId) ?? [];
      for (const k of kids) {
        out.push({ id: k.id, name: k.name, depth });
        walk(k.id, depth + 1);
      }
    };
    walk(null, 0);
    return out;
  });

  selectedSet = computed<Set<number>>(() => new Set<number>(this.selectedIds() ?? []));

  selectedNames = computed<string[]>(() => {
    const ids = this.selectedSet();
    return this.sectors().filter(s => ids.has(s.id)).map(s => s.name);
  });

  constructor() {
    this.api.list().subscribe({
      next: (data) => { this.sectors.set(data); this.loading.set(false); },
      error: (e) => { this.error.set(e?.message ?? 'Failed to load sectors'); this.loading.set(false); },
    });

    this.api.currentSubmission().subscribe({
      next: (res) => {
        if (res) {
          this.form.patchValue({
            name: res.name,
            sectors: (res.sectors ?? []).map(s => s.id),
            agree: res.agree,
          });
        }
      },
      error: () => {},
    });
  }

  invalid(ctrl: 'name' | 'sectors' | 'agree') {
    const c = this.form.get(ctrl);
    return !!(c && c.touched && c.invalid);
  }

  toggle(id: number) {
    const current = new Set<number>(this.sectorsCtrl.value ?? []);
    if (current.has(id)) current.delete(id); else current.add(id);
    this.sectorsCtrl.setValue(Array.from(current));
    this.sectorsCtrl.markAsTouched();
  }

  clearAll() {
    this.sectorsCtrl.setValue([]);
    this.sectorsCtrl.markAsTouched();
  }

  submit() {
    this.error.set(null); this.ok.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('All fields are mandatory.');
      return;
    }
    this.saving.set(true);
    const payload: SubmissionReq = {
      name: this.form.value.name!,
      sectorIds: (this.sectorsCtrl.value ?? []) as number[],
      agree: this.form.value.agree!,
    };
    this.api.saveSubmission(payload).subscribe({
      next: (res: SubmissionRes) => {
        this.form.patchValue({
          name: res.name,
          sectors: res.sectors.map(s => s.id),
          agree: res.agree,
        });
        this.ok.set('Saved.');
        this.saving.set(false);
      },
      error: (e) => {
        this.error.set(e?.error?.message ?? 'Save failed');
        this.saving.set(false);
      },
    });
  }
}
