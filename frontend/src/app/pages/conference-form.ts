import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { parseError } from '../core/api';
import { ConferenceService } from '../core/conference.service';

/** One page for both "create" (/conferences/new) and "edit" (/conferences/:id/edit). */
@Component({
  selector: 'app-conference-form',
  imports: [FormsModule, RouterLink],
  template: `
    <section class="panel wide">
      <h1>{{ isEdit ? 'Edit conference' : 'New conference' }}</h1>

      @if (error()) {
        <p class="alert error" role="alert">{{ error() }}</p>
      }

      @if (loading()) {
        <p class="muted">Loading…</p>
      } @else {
        <form (ngSubmit)="submit()" novalidate>
          <div class="field">
            <label for="code">Conference code</label>
            <input id="code" name="code" type="text" [readOnly]="isEdit" [(ngModel)]="code" />
            @if (isEdit) {
              <small class="muted">The code identifies the conference and cannot be changed.</small>
            } @else {
              <small class="muted">3 to 20 letters, digits or hyphens. Must be unique.</small>
            }
            @if (fieldErrors()['code']) {
              <small class="error-text">{{ fieldErrors()['code'] }}</small>
            }
          </div>

          <div class="field">
            <label for="title">Title</label>
            <input id="title" name="title" type="text" [(ngModel)]="title" />
            @if (fieldErrors()['title']) {
              <small class="error-text">{{ fieldErrors()['title'] }}</small>
            }
          </div>

          <div class="field">
            <label for="venue">Venue</label>
            <input id="venue" name="venue" type="text" [(ngModel)]="venue" />
            @if (fieldErrors()['venue']) {
              <small class="error-text">{{ fieldErrors()['venue'] }}</small>
            }
          </div>

          <div class="field">
            <label for="startDate">Start date</label>
            <input id="startDate" name="startDate" type="date" [(ngModel)]="startDate" />
            @if (fieldErrors()['startDate']) {
              <small class="error-text">{{ fieldErrors()['startDate'] }}</small>
            }
          </div>

          <div class="field">
            <label for="description">Description (optional)</label>
            <textarea id="description" name="description" [(ngModel)]="description"></textarea>
            @if (fieldErrors()['description']) {
              <small class="error-text">{{ fieldErrors()['description'] }}</small>
            }
          </div>

          @if (isEdit) {
            <div class="field inline">
              <input id="registrationOpen" name="registrationOpen" type="checkbox" [(ngModel)]="registrationOpen" />
              <label for="registrationOpen">Registration is open</label>
            </div>
          }

          <div class="actions">
            <button class="btn" type="submit" [disabled]="busy()">
              {{ busy() ? 'Saving…' : isEdit ? 'Save changes' : 'Create conference' }}
            </button>
            <a class="btn secondary" routerLink="/conferences">Cancel</a>
          </div>
        </form>
      }
    </section>
  `,
})
export class ConferenceFormPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly api = inject(ConferenceService);

  protected readonly id: string | null = this.route.snapshot.paramMap.get('id');
  protected readonly isEdit = this.id !== null;

  protected code = '';
  protected title = '';
  protected venue = '';
  protected startDate = '';
  protected description = '';
  protected registrationOpen = true;

  protected readonly loading = signal(this.isEdit);
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly fieldErrors = signal<Record<string, string>>({});

  ngOnInit(): void {
    if (this.id === null) {
      return;
    }
    this.api.get(this.id).subscribe({
      next: (c) => {
        this.code = c.code;
        this.title = c.title;
        this.venue = c.venue;
        this.startDate = c.startDate;
        this.description = c.description ?? '';
        this.registrationOpen = c.registrationOpen;
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(parseError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected submit(): void {
    this.busy.set(true);
    this.error.set('');
    this.fieldErrors.set({});

    const startDate = this.startDate || null; // empty -> null, so the server says "Start date is required"
    const request =
      this.id === null
        ? this.api.create({
            code: this.code,
            title: this.title,
            description: this.description,
            venue: this.venue,
            startDate,
          })
        : this.api.update(this.id, {
            title: this.title,
            description: this.description,
            venue: this.venue,
            startDate,
            registrationOpen: this.registrationOpen,
          });

    request.subscribe({
      next: (result) => {
        this.busy.set(false);
        this.router.navigate(['/conferences'], { state: { message: result.message } });
      },
      error: (err: unknown) => {
        const parsed = parseError(err);
        this.error.set(Object.keys(parsed.fieldErrors).length ? '' : parsed.message);
        this.fieldErrors.set(parsed.fieldErrors);
        this.busy.set(false);
      },
    });
  }
}
