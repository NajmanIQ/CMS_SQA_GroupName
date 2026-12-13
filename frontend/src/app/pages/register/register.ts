import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { parseError } from '../../core/api';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="card narrow">
      <h1>Register</h1>

      @if (success()) {
        <div class="alert success">
          {{ success() }} You can now <a routerLink="/login">log in</a>.
        </div>
      }
      @if (formError()) {
        <div class="alert error">{{ formError() }}</div>
      }

      <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <label for="fullName">Full name</label>
        <input id="fullName" formControlName="fullName" autocomplete="name"
               [class.invalid]="showError('fullName')" />
        @if (showError('fullName')) {
          <div class="field-error">{{ errorFor('fullName') }}</div>
        }

        <label for="email">Email</label>
        <input id="email" type="email" formControlName="email" autocomplete="email"
               [class.invalid]="showError('email')" />
        @if (showError('email')) {
          <div class="field-error">{{ errorFor('email') }}</div>
        }

        <label for="password">Password</label>
        <input id="password" type="password" formControlName="password" autocomplete="new-password"
               [class.invalid]="showError('password')" />
        <div class="hint">8 to 72 characters, with at least one letter and one digit.</div>
        @if (showError('password')) {
          <div class="field-error">{{ errorFor('password') }}</div>
        }

        <div class="actions">
          <button class="primary" type="submit" [disabled]="busy()">
            {{ busy() ? 'Registering...' : 'Register' }}
          </button>
          <a routerLink="/login">Already have an account?</a>
        </div>
      </form>
    </div>
  `,
})
export class RegisterPage {
  private readonly auth = inject(AuthService);

  protected readonly busy = signal(false);
  protected readonly formError = signal('');
  protected readonly success = signal('');
  private readonly serverErrors = signal<Record<string, string>>({});

  protected readonly form = new FormGroup({
    fullName: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(100)] }),
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
    password: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.minLength(8),
        Validators.maxLength(72),
        Validators.pattern(/^(?=.*[A-Za-z])(?=.*\d).*$/),
      ],
    }),
  });

  protected showError(name: 'fullName' | 'email' | 'password'): boolean {
    const c = this.form.controls[name];
    return (c.invalid && (c.touched || c.dirty)) || !!this.serverErrors()[name];
  }

  protected errorFor(name: 'fullName' | 'email' | 'password'): string {
    const server = this.serverErrors()[name];
    if (server) {
      return server;
    }
    const e = this.form.controls[name].errors;
    if (!e) {
      return '';
    }
    if (e['required']) {
      return name === 'fullName' ? 'Full name is required' : name === 'email' ? 'Email is required' : 'Password is required';
    }
    if (e['email']) {
      return 'Email format is invalid';
    }
    if (e['minlength'] || e['maxlength']) {
      return name === 'password' ? 'Password must be between 8 and 72 characters' : 'Too long';
    }
    if (e['pattern']) {
      return 'Password must contain at least one letter and one digit';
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
    const { fullName, email, password } = this.form.getRawValue();
    this.auth.register(fullName, email, password).subscribe({
      next: (res) => {
        this.busy.set(false);
        this.success.set(res.message + '.');
        this.form.reset();
      },
      error: (err) => {
        this.busy.set(false);
        const e = parseError(err);
        this.serverErrors.set(e.fieldErrors);
        // A duplicate email (409) or other non-field problem is shown at the top.
        if (Object.keys(e.fieldErrors).length === 0) {
          this.formError.set(e.message);
        }
      },
    });
  }
}
