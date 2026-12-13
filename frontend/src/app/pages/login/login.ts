import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { parseError } from '../../core/api';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="card narrow">
      <h1>Log in</h1>

      @if (expired) {
        <div class="alert info">Your session expired. Please log in again.</div>
      }
      @if (error()) {
        <div class="alert error">{{ error() }}</div>
      }

      <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <label for="email">Email</label>
        <input id="email" type="email" formControlName="email" autocomplete="username"
               [class.invalid]="form.controls.email.invalid && form.controls.email.touched" />
        @if (form.controls.email.invalid && form.controls.email.touched) {
          <div class="field-error">Email is required</div>
        }

        <label for="password">Password</label>
        <input id="password" type="password" formControlName="password" autocomplete="current-password"
               [class.invalid]="form.controls.password.invalid && form.controls.password.touched" />
        @if (form.controls.password.invalid && form.controls.password.touched) {
          <div class="field-error">Password is required</div>
        }

        <div class="actions">
          <button class="primary" type="submit" [disabled]="busy()">
            {{ busy() ? 'Logging in...' : 'Log in' }}
          </button>
          <a routerLink="/register">Create an account</a>
        </div>
      </form>
    </div>
  `,
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly expired = inject(ActivatedRoute).snapshot.queryParamMap.has('expired');
  protected readonly busy = signal(false);
  protected readonly error = signal('');

  protected readonly form = new FormGroup({
    email: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  protected submit(): void {
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.busy.set(true);
    const { email, password } = this.form.getRawValue();
    this.auth.login(email, password).subscribe({
      next: () => {
        this.busy.set(false);
        this.router.navigate(['/conferences']);
      },
      error: (err) => {
        this.busy.set(false);
        // Same message for wrong password and unknown email (comes from the backend).
        this.error.set(parseError(err).message);
      },
    });
  }
}
