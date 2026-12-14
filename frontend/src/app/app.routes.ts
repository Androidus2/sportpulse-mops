import { Routes } from '@angular/router';

import { adminGuard, authGuard } from './guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'SportPulse',
    loadComponent: () => import('./pages/home/home').then((m) => m.Home),
  },
  {
    path: 'matches/:id',
    redirectTo: 'matches/football/:id',
    pathMatch: 'full',
  },
  {
    path: 'matches/:sport/:id',
    title: 'Meci | SportPulse',
    loadComponent: () => import('./pages/match-details/match-details').then((m) => m.MatchDetails),
  },
  {
    path: 'teams/:sport/:id',
    title: 'Echipă | SportPulse',
    loadComponent: () => import('./pages/team/team').then((m) => m.Team),
  },
  {
    path: 'players/:sport/:id',
    title: 'Jucător | SportPulse',
    loadComponent: () => import('./pages/player/player').then((m) => m.Player),
  },
  {
    path: 'standings',
    title: 'Clasamente | SportPulse',
    loadComponent: () => import('./pages/standings/standings').then((m) => m.Standings),
  },
  {
    path: 'favorites',
    title: 'Favorite | SportPulse',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/favorites/favorites').then((m) => m.Favorites),
  },
  {
    path: 'admin/content',
    title: 'Sporturi și competiții | SportPulse',
    canActivate: [adminGuard],
    loadComponent: () =>
      import('./pages/admin-content/admin-content').then((m) => m.AdminContent),
  },
  {
    path: 'admin/api-usage',
    title: 'Consum API | SportPulse',
    canActivate: [adminGuard],
    loadComponent: () => import('./pages/api-usage/api-usage').then((m) => m.ApiUsage),
  },
  {
    path: 'login',
    title: 'Autentificare | SportPulse',
    loadComponent: () => import('./pages/login/login').then((m) => m.Login),
  },
  {
    path: '**',
    title: 'Pagină negăsită | SportPulse',
    loadComponent: () => import('./pages/not-found/not-found').then((m) => m.NotFound),
  },
];
