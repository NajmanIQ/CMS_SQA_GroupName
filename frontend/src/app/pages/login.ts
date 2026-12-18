import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { parseError } from '../core/api';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  template: `
    <section class="panel">
      <h1>Log in</h1>

      @if (expired) {
        <p class="alert error" role="alert">Your session has ended. Please log in again.</p>
      }
      @if (error()) {
        <p class="alert error" role="alert">{{ error() }}</p>
      }

      <form (ngSubmit)="submit()" novalidate>
        <div class="field">
          <label for="email">Email</label>
          <input id="email" name="email" type="email" autocomplete="username" [(ngModel)]="email" />
          @if (fieldErrors()['email']) {
            <small class="error-text">{{ fieldErrors()['email'] }}</small>
          }
        </div>

        <div class="field">
          <label for="password">Password</label>
          <input id="password" name="password" type="password" autocomplete="current-password" [(ngModel)]="password" />
          @if (fieldErrors()['password']) {
            <small class="error-text">{{ fieldErrors()['password'] }}</small>
          }
        </div>

        <button class="btn" type="submit" [disabled]="busy()">
          {{ busy() ? 'Logging in…' : 'Log in' }}
        </button>
      </form>

      <p class="muted">No account yet? <a routerLink="/register">Register</a></p>
    </section>
  `,
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected email = '';
  protected password = '';
  protected readonly expired = this.route.snapshot.queryParamMap.get('expired') === '1';

  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly fieldErrors = signal<Record<string, string>>({});

  protected submit(): void {
    this.busy.set(true);
    this.error.set('');
    this.fieldErrors.set({});

    this.auth.login(this.email, this.password).subscribe({
      next: () => {
        this.busy.set(false);
        this.router.navigateByUrl('/conferences');
      },
      error: (err: unknown) => {
        const parsed = parseError(err);
        this.error.set(Object.keys(parsed.fieldErrors).length ? '' : parsed.message);
        this.fieldErrors.set(parsed.fieldErrors);
        this.password = '';
        this.busy.set(false);
      },
    });
  }
}
