import { Routes } from '@angular/router';

/** Central route table. Every page is lazy loaded, so the initial bundle only contains the shell. */
export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'NexoTracker',
    loadComponent: () => import('./features/home/home-page').then((m) => m.HomePage),
  },
  {
    path: 'profile/:server/:gameName/:tag',
    title: 'Perfil · NexoTracker',
    loadComponent: () => import('./features/summoner/summoner-page').then((m) => m.SummonerPage),
  },
  {
    path: 'match/:matchId',
    title: 'Partida · NexoTracker',
    loadComponent: () => import('./features/match/match-page').then((m) => m.MatchPage),
  },
  {
    path: 'champion/:championName',
    title: 'Campeón · NexoTracker',
    loadComponent: () => import('./features/champion/champion-page').then((m) => m.ChampionPage),
  },
  {
    path: 'rankings',
    title: 'Rankings · NexoTracker',
    loadComponent: () => import('./features/rankings/rankings-page').then((m) => m.RankingsPage),
  },
  {
    path: '**',
    title: 'Página no encontrada · NexoTracker',
    loadComponent: () => import('./features/not-found/not-found-page').then((m) => m.NotFoundPage),
  },
];
