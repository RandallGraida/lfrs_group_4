import { Routes } from '@angular/router';
import { adminGuard } from './core/guards/admin.guard';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./layouts/admin-layout/admin-layout.component').then((m) => m.AdminLayoutComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        loadChildren: () => import('./features/dashboard/routes').then((m) => m.dashboardRoutes),
      },
      {
        path: 'items',
        loadChildren: () => import('./features/items/routes').then((m) => m.itemsRoutes),
      },
      {
        path: 'profile',
        canActivate: [authGuard],
        loadChildren: () => import('./features/profile/routes').then((m) => m.profileRoutes),
      },
      {
        path: 'archive',
        canActivate: [adminGuard],
        loadChildren: () => import('./features/archive/routes').then((m) => m.archiveRoutes),
      },
    ],
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/pages/login-page/login-page.component').then((m) => m.LoginPageComponent),
  },
  {
    path: 'signup',
    loadComponent: () =>
      import('./features/auth/pages/signup-page/signup-page.component').then((m) => m.SignupPageComponent),
  },
  { path: '**', redirectTo: '' },
];
