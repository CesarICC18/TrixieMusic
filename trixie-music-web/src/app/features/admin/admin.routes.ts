import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'dashboard',
    loadComponent: () => import('./dashboard/dashboard').then(m => m.Dashboard)
  },
  {
    path: 'catalog',
    loadComponent: () => import('./catalog-artists/catalog-artists').then(m => m.CatalogArtists)
  },
  {
    path: 'catalog/artist/:id',
    loadComponent: () => import('./catalog-artist-detail/catalog-artist-detail').then(m => m.CatalogArtistDetail)
  },
  {
    path: 'categories',
    loadComponent: () => import('./categories/categories').then(m => m.Categories)
  },
  {
    path: 'users',
    loadComponent: () => import('./users/users').then(m => m.Users)
  },
  {
    path: 'audit',
    loadComponent: () => import('./audit/audit').then(m => m.Audit)
  }
];
