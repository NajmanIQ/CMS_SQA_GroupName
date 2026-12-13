import { Routes } from '@angular/router';
import { authGuard, organiserGuard } from './core/auth.guard';
import { ConferenceFormPage } from './pages/conference-form/conference-form';
import { ConferenceListPage } from './pages/conference-list/conference-list';
import { LoginPage } from './pages/login/login';
import { RegisterPage } from './pages/register/register';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'conferences' },
  { path: 'register', component: RegisterPage },
  { path: 'login', component: LoginPage },
  { path: 'conferences', component: ConferenceListPage, canActivate: [authGuard] },
  { path: 'conferences/new', component: ConferenceFormPage, canActivate: [organiserGuard] },
  { path: 'conferences/:id/edit', component: ConferenceFormPage, canActivate: [organiserGuard] },
  { path: '**', redirectTo: 'conferences' },
];
