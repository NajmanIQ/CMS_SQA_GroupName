import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { parseError } from '../../core/api';
import { ConferenceService } from '../../core/conference.service';

type FieldName = 'code' | 'title' | 'description' | 'venue' | 'startDate';

/** One page used for both "create" (no id in the URL) and "edit" (id in the URL). */
@Component({
  selector: 'app-conference-form',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="card">
      <h1>{{ id ? 'Edit conference' : 'New conference' }}</h1>

      @if (success()) {
        <div class="alert success">
          {{ success() }} <a routerLink="/conferences">Back to the list</a>
        </div>
      }
      @if (formError()) {
        <div class="alert error">{{ formError() }}</div>
      }

      @if (loading()) {
        <p>Loading...</p>
      } @else {
        <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
          <label for="code">Conference code</label>
          <input id="code" formControlName="code" [class.invalid]="showError('code')" />
          @if (!id) {
            <div class="hint">3 to 20 letters, digits, or hyphens. It is saved in capitals and must be unique.</div>
          }
          @if (showError('code')) {
            <div class="field-error">{{ errorFor('code') }}</div>
          }

          <label for="title">Title</label>
          <input id="title" formControlName="title" [class.invalid]="showError('title')" />
          @if (showError('title')) {
            <div class="field-error">{{ errorFor('title') }}</div>
          }

          <label for="description">Description (optional)</label>
          <textarea id="description" rows="4" formControlName="description"
                    [class.invalid]="showError('description')"></textarea>
          @if (showError('description')) {
            <div class="field-error">{{ errorFor('description') }}</div>
          }

          <label for="venue">Venue</label>
          <input id="venue" formControlName="venue" [class.invalid]="showError('venue')" />
          @if (showError('venue')) {
            <div class="field-error">{{ errorFor('venue') }}</div>
          }

          <label for="startDate">Start date</label>
          <input id="startDate" type="date" formControlName="startDate" [class.invalid]="showError('startDate')" />
          @if (showError('startDate')) {
            <div class="field-error">{{ errorFor('startDate') }}</div>
          }

          <div class="actions">
            <button class="primary" type="submit" [disabled]="busy()">
              {{ busy() ? 'Saving...' : id ? 'Save changes' : 'Create conference' }}
            </button>
            <a class="button secondary" routerLink="/conferences">Cancel</a>
          </div>
        </form>
      }
    </div>
  `,
})
export class ConferenceFormPage {
  private readonly service = inject(ConferenceService);

  /** null when creating, the conference id when editing. */
  protected readonly id: string | null = inject(ActivatedRoute).snapshot.paramMap.get('id');

  protected readonly loading = signal(false);
  protected readonly busy = signal(false);
  protected readonly formError = signal('');
  protected readonly success = signal('');
  private readonly serverErrors = signal<Record<string, string>>({});

  protected readonly form = new FormGroup({
    code: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^[A-Za-z0-9-]{3,20}$/)],
    }),
    title: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(150)] }),
    description: new FormControl('', { nonNullable: true, validators: [Validators.maxLength(2000)] }),
    venue: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(200)] }),
    startDate: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  constructor() {
    if (this.id) {
      // The code cannot be changed after creation.
      this.form.controls.code.disable();
      this.loading.set(true);
      this.service.get(this.id).subscribe({
        next: (c) => {
          this.form.patchValue({
            code: c.code,
            title: c.title,
            description: c.description ?? '',
            venue: c.venue,
            startDate: c.startDate,
          });
          this.loading.set(false);
        },
        error: (err) => {
          this.formError.set(parseError(err).message);
          this.loading.set(false);
        },
      });
    }
  }

  protected showError(name: FieldName): boolean {
    const c = this.form.controls[name];
    return (c.invalid && (c.touched || c.dirty)) || !!this.serverErrors()[name];
  }

  protected errorFor(name: FieldName): string {
    const server = this.serverErrors()[name];
    if (server) {
      return server;
    }
    const e = this.form.controls[name].errors;
    if (!e) {
      return '';
    }
    if (e['required']) {
      const labels: Record<FieldName, string> = {
        code: 'Conference code is required',
        title: 'Title is required',
        description: '',
        venue: 'Venue is required',
        startDate: 'Start date is required',
      };
      return labels[name];
    }
    if (e['pattern']) {
      return 'Code must be 3 to 20 letters, digits, or hyphens';
    }
    if (e['maxlength']) {
      return 'Too long';
    }
    return 'Invalid value';
  }

  protected submit(): void {
    this.success.set('');
    this.formError.set('');
    this.serverErrors.set({});
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.busy.set(true);
    const v = this.form.getRawValue(); // getRawValue also includes the disabled code field
    const startDate = v.startDate || null;

    const request = this.id
      ? this.service.update(this.id, {
          title: v.title,
          description: v.description,
          venue: v.venue,
          startDate,
        })
      : this.service.create({
          code: v.code,
          title: v.title,
          description: v.description,
          venue: v.venue,
          startDate,
        });

    request.subscribe({
      next: (res) => {
        this.busy.set(false);
        this.success.set(res.message + '.');
        if (!this.id) {
          this.form.reset();
        }
      },
      error: (err) => {
        this.busy.set(false);
        const e = parseError(err);
        this.serverErrors.set(e.fieldErrors);
        // 409 duplicate code, 403 not an organiser, etc. are shown at the top.
        if (Object.keys(e.fieldErrors).length === 0) {
          this.formError.set(e.message);
        }
      },
    });
  }
}
