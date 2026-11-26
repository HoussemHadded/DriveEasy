import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', loadComponent: () => import('./pages/dashboard.component').then(m => m.DashboardComponent) },
  { path: 'vehicules', loadComponent: () => import('./pages/vehicles.component').then(m => m.VehiclesComponent) },
  { path: 'vehicules/new', loadComponent: () => import('./pages/vehicle-form.component').then(m => m.VehicleFormComponent) },
  { path: 'vehicules/:id/edit', loadComponent: () => import('./pages/vehicle-form.component').then(m => m.VehicleFormComponent) },
  { path: 'clients', loadComponent: () => import('./pages/clients.component').then(m => m.ClientsComponent) },
  { path: 'clients/new', loadComponent: () => import('./pages/client-form.component').then(m => m.ClientFormComponent) },
  { path: 'clients/:id/edit', loadComponent: () => import('./pages/client-form.component').then(m => m.ClientFormComponent) },
  { path: 'clients/:id', loadComponent: () => import('./pages/client-details.component').then(m => m.ClientDetailsComponent) },
  { path: 'locations', loadComponent: () => import('./pages/rentals.component').then(m => m.RentalsComponent) },
  { path: 'locations/new', loadComponent: () => import('./pages/new-rental.component').then(m => m.NewRentalComponent) },
  { path: 'locations/:id/retour', loadComponent: () => import('./pages/return.component').then(m => m.ReturnComponent) },
  { path: '**', redirectTo: 'dashboard' }
];
