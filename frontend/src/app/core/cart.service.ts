import { Injectable, computed, effect, signal } from '@angular/core';
import { CartItem, Product } from './models';

const CART_KEY = 'shop.cart';

/** Panier côté client, état géré par signals et persisté en localStorage. */
@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly _items = signal<CartItem[]>(JSON.parse(localStorage.getItem(CART_KEY) ?? '[]'));

  readonly items = this._items.asReadonly();
  readonly count = computed(() => this._items().reduce((n, i) => n + i.quantity, 0));
  readonly total = computed(() => this._items().reduce((s, i) => s + i.quantity * i.product.price, 0));

  constructor() {
    effect(() => localStorage.setItem(CART_KEY, JSON.stringify(this._items())));
  }

  add(product: Product, quantity = 1): void {
    this._items.update(items => {
      const existing = items.find(i => i.product.sku === product.sku);
      return existing
        ? items.map(i => (i === existing ? { ...i, quantity: i.quantity + quantity } : i))
        : [...items, { product, quantity }];
    });
  }

  setQuantity(sku: string, quantity: number): void {
    this._items.update(items =>
      quantity <= 0
        ? items.filter(i => i.product.sku !== sku)
        : items.map(i => (i.product.sku === sku ? { ...i, quantity } : i))
    );
  }

  clear(): void {
    this._items.set([]);
  }
}
