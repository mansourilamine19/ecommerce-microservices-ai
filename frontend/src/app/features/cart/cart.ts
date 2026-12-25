import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { CartService } from '../../core/cart.service';

@Component({
  selector: 'app-cart',
  imports: [CurrencyPipe, RouterLink],
  template: `
    <h2>Mon panier</h2>
    @if (cart.items().length === 0) {
      <p>Votre panier est vide. <a routerLink="/">Voir le catalogue</a></p>
    } @else {
      <table>
        <tr><th>Produit</th><th>Prix</th><th>Qté</th><th>Sous-total</th></tr>
        @for (i of cart.items(); track i.product.sku) {
          <tr>
            <td>{{ i.product.name }}</td>
            <td>{{ i.product.price | currency: 'EUR' : 'symbol' : '1.2-2' : 'fr' }}</td>
            <td>
              <input type="number" min="0" [value]="i.quantity"
                     (change)="cart.setQuantity(i.product.sku, +$any($event.target).value)" />
            </td>
            <td>{{ i.product.price * i.quantity | currency: 'EUR' : 'symbol' : '1.2-2' : 'fr' }}</td>
          </tr>
        }
      </table>
      <p class="total">Total : {{ cart.total() | currency: 'EUR' : 'symbol' : '1.2-2' : 'fr' }}</p>
      @if (error()) { <p class="error">{{ error() }}</p> }
      <button [disabled]="submitting()" (click)="checkout()">Commander</button>
    }
  `,
})
export class Cart {
  protected readonly cart = inject(CartService);
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  checkout(): void {
    if (!this.auth.isLoggedIn()) {
      this.router.navigate(['/login']);
      return;
    }
    this.submitting.set(true);
    const items = this.cart.items().map(i => ({ sku: i.product.sku, quantity: i.quantity }));
    this.api.placeOrder(items).subscribe({
      next: () => {
        this.cart.clear();
        this.router.navigate(['/orders']);
      },
      error: () => {
        this.error.set('La commande a échoué, réessayez.');
        this.submitting.set(false);
      },
    });
  }
}
