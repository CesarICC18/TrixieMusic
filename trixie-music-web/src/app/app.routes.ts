import { Routes } from '@angular/router';
import { MainLayout } from './layouts/main-layout/main-layout';
import { AdminLayout } from './layouts/admin-layout/admin-layout';
import { adminGuard } from './core/guards/admin-guard';
import { authGuard } from './core/guards/auth-guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login').then(m => m.Login)
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register').then(m => m.Register)
  },
  {
    path: 'forgot-password',
    loadComponent: () => import('./features/auth/forgot-password/forgot-password').then(m => m.ForgotPassword)
  },
  {
    path: 'reset-password',
    loadComponent: () => import('./features/auth/reset-password/reset-password').then(m => m.ResetPassword)
  },
  {
    path: 'admin',
    component: AdminLayout,
    canActivate: [adminGuard],
    loadChildren: () => import('./features/admin/admin.routes').then(m => m.ADMIN_ROUTES)
  },
  {
    path: '',
    component: MainLayout,
    children: [
      {
        path: '',
        loadComponent: () => import('./features/home/home').then(m => m.Home)
      },
      {
        path: 'search',
        loadComponent: () => import('./features/search/search').then(m => m.Search)
      },
      {
        path: 'artist/:id',
        loadComponent: () => import('./features/artist-profile/artist-profile').then(m => m.ArtistProfile)
      },
      {
        path: 'playlist/:id',
        loadComponent: () => import('./features/playlist-detail/playlist-detail').then(m => m.PlaylistDetail)
      },
      {
        path: 'album/:id',
        loadComponent: () => import('./features/album-detail/album-detail').then(m => m.AlbumDetail)
      },
            {
        path: 'profile',
        canActivate: [authGuard],
        loadComponent: () => import('./features/profile/profile').then(m => m.Profile)
      }
    ]
  },
  { path: '**', redirectTo: '' }
];
