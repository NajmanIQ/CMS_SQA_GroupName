import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { parseError } from '../core/api';
import { AuthService } from '../core/auth.service';
import { Conference, ConferenceService } from '../core/conference.service';
import { RegistrationService } from '../core/registration.service';

@Component({
  selector: 'app-conference-list',
  imports: [RouterLink],
  template: `
    <div class="page-head">
      <h1>Conferences</h1>
      @if (auth.isOrganiser()) {
        <a class="btn" routerLink="/conferences/new">New conference</a>
      }
    </div>

    @if (message()) {
      <p class="alert success" role="status">{{ message() }}</p>
    }
    @if (error()) {
      <p class="alert error" role="alert">{{ error() }}</p>
    }
    @if (loading()) {
      <p class="muted">Loading conferences…</p>
    } @else if (!error() && conferences().length === 0) {
      <p class="muted">No conferences yet.</p>
    }

    <div class="grid">
      @for (c of conferences(); track c.id) {
        <article class="card">
          <span class="code">{{ c.code }}</span>
          <h2>{{ c.title }}</h2>
          <p class="meta">{{ c.startDate }} · {{ c.venue }}</p>
          @if (c.description) {
            <p>{{ c.description }}</p>
          }

          <div class="actions">
            @if (registeredIds().has(c.id)) {
              <span class="badge ok">Registered ✓</span>
            } @else if (!c.registrationOpen) {
              <span class="badge closed">Registration closed</span>
            } @else {
              <button class="btn" type="button" [disabled]="busyId() === c.id" (click)="register(c)">
                {{ busyId() === c.id ? 'Registering…' : 'Register' }}
              </button>
            }
            @if (auth.isOrganiser()) {
              <a class="btn secondary" [routerLink]="['/conferences', c.id, 'edit']">Edit</a>
            }
          </div>
        </article>
      }
    </div>
  `,
})
export class ConferenceListPage implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly conferenceApi = inject(ConferenceService);
  private readonly registrationApi = inject(RegistrationService);

  protected readonly conferences = signal<Conference[]>([]);
  protected readonly registeredIds = signal<ReadonlySet<string>>(new Set<string>());
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly message = signal<string>(history.state?.message ?? '');
  protected readonly busyId = signal<string | null>(null);

  ngOnInit(): void {
    forkJoin({
      conferences: this.conferenceApi.list(),
      mine: this.registrationApi.mine(),
    }).subscribe({
      next: ({ conferences, mine }) => {
        this.conferences.set(conferences);
        this.registeredIds.set(new Set(mine.map((r) => r.conferenceId)));
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(parseError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected register(conference: Conference): void {
    this.busyId.set(conference.id);
    this.error.set('');
    this.message.set('');

    this.registrationApi.register(conference.id).subscribe({
      next: (result) => {
        this.registeredIds.update((ids) => new Set(ids).add(conference.id));
        this.message.set(`${result.message}: ${conference.title}`);
        this.busyId.set(null);
      },
      error: (err: unknown) => {
        const parsed = parseError(err);
        this.error.set(parsed.message);
        if (parsed.status === 409 && parsed.message.includes('already registered')) {
          this.registeredIds.update((ids) => new Set(ids).add(conference.id));
        }
        this.busyId.set(null);
      },
    });
  }
}
