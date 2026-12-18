import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { parseError } from '../core/api';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  template: `
    <section class="panel">
      <h1>Create an account</h1>

      @if (success()) {
        <p class="alert success" role="status">{{ success() }}</p>
        <p><a class="btn" routerLink="/login">Go to log in</a></p>
      } @else {
        @if (error()) {
          <p class="alert error" role="alert">{{ error() }}</p>
        }

        <form (ngSubmit)="submit()" novalidate>
          <div class="field">
            <label for="fullName">Full name</label>
            <input id="fullName" name="fullName" type="text" autocomplete="name" [(ngModel)]="fullName" />
            @if (fieldErrors()['fullName']) {
              <small class="error-text">{{ fieldErrors()['fullName'] }}</small>
            }
          </div>

          <div class="field">
            <label for="email">Email</label>
            <input id="email" name="email" type="email" autocomplete="email" [(ngModel)]="email" />
            @if (fieldErrors()['email']) {
              <small class="error-text">{{ fieldErrors()['email'] }}</small>
            }
          </div>

          <div class="field">
            <label for="password">Password</label>
            <input id="password" name="password" type="password" autocomplete="new-password" [(ngModel)]="password" />
            <small class="muted">At least 8 characters, with a letter and a digit.</small>
            @if (fieldErrors()['password']) {
              <small class="error-text">{{ fieldErrors()['password'] }}</small>
            }
          </div>

          <button class="btn" type="submit" [disabled]="busy()">
            {{ busy() ? 'Creating account…' : 'Register' }}
          </button>
        </form>

        <p class="muted">Already have an account? <a routerLink="/login">Log in</a></p>
      }
    </section>
  `,
})
export class RegisterPage {
  private readonly auth = inject(AuthService);

  protected fullName = '';
  protected email = '';
  protected password = '';

  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly success = signal('');
  protected readonly fieldErrors = signal<Record<string, string>>({});

  protected submit(): void {
    this.busy.set(true);
    this.error.set('');
    this.fieldErrors.set({});

    this.auth.register(this.fullName, this.email, this.password).subscribe({
      next: (result) => {
        this.password = '';
        this.success.set(`${result.message}. You can log in now.`);
        this.busy.set(false);
      },
      error: (err: unknown) => {
        const parsed = parseError(err);
        this.error.set(parsed.fieldErrors && Object.keys(parsed.fieldErrors).length ? '' : parsed.message);
        this.fieldErrors.set(parsed.fieldErrors);
        this.busy.set(false);
      },
    });
  }
}
