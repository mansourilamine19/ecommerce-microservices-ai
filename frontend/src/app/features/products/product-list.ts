import { CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { CartService } from '../../core/cart.service';
import { Product } from '../../core/models';

@Component({
  selector: 'app-product-list',
  imports: [FormsModule, CurrencyPipe],
  template: `
    <form class="search" (ngSubmit)="search()">
      <input name="q" [(ngModel)]="query" placeholder="Rechercher un produit…" />
      <select name="category" [(ngModel)]="category">
        <option value="">Toutes catégories</option>
        @for (c of categories; track c) { <option [value]="c">{{ c }}</option> }
      </select>
      <button type="submit">Rechercher</button>
    </form>

    @if (loading()) { <p>Chargement…</p> }

    <div class="grid">
      @for (p of products(); track p.sku) {
        <article class="card">
          <h3>{{ p.name }}</h3>
          <p class="muted">{{ p.category }} · {{ p.sku }}</p>
          <p>{{ p.description }}</p>
          <div class="row">
            <strong>{{ p.price | currency: 'EUR' : 'symbol' : '1.2-2' : 'fr' }}</strong>
            <button (click)="cart.add(p)">Ajouter au panier</button>
          </div>
        </article>
      } @empty {
        @if (!loading()) { <p>Aucun produit trouvé.</p> }
      }
    </div>
  `,
})
export class ProductList {
  private readonly api = inject(ApiService);
  protected readonly cart = inject(CartService);

  protected readonly categories = ['informatique', 'audio', 'maison', 'bagagerie'];
  protected query = '';
  protected category = '';
  protected readonly products = signal<Product[]>([]);
  protected readonly loading = signal(false);

  constructor() {
    this.search();
  }

  search(): void {
    this.loading.set(true);
    this.api.searchProducts(this.query, this.category).subscribe({
      next: list => this.products.set(list),
      complete: () => this.loading.set(false),
      error: () => this.loading.set(false),
    });
  }
}
