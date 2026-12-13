import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { parseError } from '../../core/api';
import { AuthService } from '../../core/auth.service';
import { Conference, ConferenceService } from '../../core/conference.service';

@Component({
  selector: 'app-conference-list',
  imports: [RouterLink],
  template: `
    <div class="toolbar">
      <h1>Conferences</h1>
      @if (auth.isOrganiser()) {
        <a class="button" routerLink="/conferences/new">New conference</a>
      }
    </div>

    @if (error()) {
      <div class="alert error">{{ error() }}</div>
    }

    <div class="card">
      @if (loading()) {
        <p>Loading...</p>
      } @else if (conferences().length === 0 && !error()) {
        <p>No conferences yet.</p>
      } @else {
        <table>
          <thead>
            <tr>
              <th>Code</th>
              <th>Title</th>
              <th>Venue</th>
              <th>Start date</th>
              @if (auth.isOrganiser()) {
                <th></th>
              }
            </tr>
          </thead>
          <tbody>
            @for (c of conferences(); track c.id) {
              <tr>
                <td>{{ c.code }}</td>
                <td>
                  <strong>{{ c.title }}</strong>
                  @if (c.description) {
                    <div class="hint">{{ c.description }}</div>
                  }
                </td>
                <td>{{ c.venue }}</td>
                <td>{{ c.startDate }}</td>
                @if (auth.isOrganiser()) {
                  <td><a [routerLink]="['/conferences', c.id, 'edit']">Edit</a></td>
                }
              </tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
})
export class ConferenceListPage {
  protected readonly auth = inject(AuthService);
  private readonly service = inject(ConferenceService);

  protected readonly conferences = signal<Conference[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');

  constructor() {
    this.service.list().subscribe({
      next: (list) => {
        this.conferences.set(list);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(parseError(err).message);
        this.loading.set(false);
      },
    });
  }
}
