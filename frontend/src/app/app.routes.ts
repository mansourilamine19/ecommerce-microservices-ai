import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./features/products/product-list').then(m => m.ProductList) },
  { path: 'cart', loadComponent: () => import('./features/cart/cart').then(m => m.Cart) },
  {
    path: 'orders',
    canActivate: [authGuard],
    loadComponent: () => import('./features/orders/orders').then(m => m.Orders),
  },
  { path: 'login', loadComponent: () => import('./features/auth/login').then(m => m.Login) },
  { path: '**', redirectTo: '' },
];
