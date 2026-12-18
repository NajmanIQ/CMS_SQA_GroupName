import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly auth = inject(AuthService);

  constructor() {
    // After a page refresh the token is restored, but the profile (name, role) must be loaded again.
    if (this.auth.isLoggedIn()) {
      this.auth.ensureProfile().subscribe();
    }
  }

  protected logout(): void {
    this.auth.logout();
  }
}
