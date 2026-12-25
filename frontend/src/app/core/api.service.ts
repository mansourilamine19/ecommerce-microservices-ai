import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { ChatResponse, Order, Product } from './models';

/** Tous les appels passent par l'API Gateway (/api/**). */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  searchProducts(q = '', category = '') {
    const params = new HttpParams().set('q', q).set('category', category);
    return this.http.get<Product[]>('/api/products', { params });
  }

  getProduct(sku: string) {
    return this.http.get<Product>(`/api/products/${encodeURIComponent(sku)}`);
  }

  placeOrder(items: { sku: string; quantity: number }[]) {
    return this.http.post<Order>('/api/orders', { items });
  }

  myOrders() {
    return this.http.get<Order[]>('/api/orders');
  }

  chat(conversationId: string, message: string) {
    return this.http.post<ChatResponse>('/api/ai/chat', { conversationId, message });
  }
}
