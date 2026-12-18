import { Routes } from '@angular/router';
import { authGuard, organiserGuard } from './core/auth.guard';
import { ConferenceFormPage } from './pages/conference-form';
import { ConferenceListPage } from './pages/conference-list';
import { LoginPage } from './pages/login';
import { RegisterPage } from './pages/register';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'conferences' },
  { path: 'login', component: LoginPage },
  { path: 'register', component: RegisterPage },
  { path: 'conferences', component: ConferenceListPage, canActivate: [authGuard] },
  { path: 'conferences/new', component: ConferenceFormPage, canActivate: [organiserGuard] },
  { path: 'conferences/:id/edit', component: ConferenceFormPage, canActivate: [organiserGuard] },
  { path: '**', redirectTo: 'conferences' },
];
