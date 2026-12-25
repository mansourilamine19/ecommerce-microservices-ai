import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-orders',
  imports: [CurrencyPipe, DatePipe],
  template: `
    <h2>Mes commandes</h2>
    <p class="muted">Une commande passe de PENDING à CONFIRMED ou REJECTED une fois le stock réservé.</p>
    @for (o of orders(); track o.id) {
      <article class="card">
        <div class="row">
          <strong>Commande n° {{ o.id }}</strong>
          <span class="badge" [class]="o.status">{{ o.status }}</span>
        </div>
        <p class="muted">{{ o.createdAt | date: 'short' : undefined : 'fr' }}</p>
        <ul>
          @for (l of o.lines; track l.sku) { <li>{{ l.quantity }} × {{ l.productName }}</li> }
        </ul>
        @if (o.statusReason) { <p class="error">{{ o.statusReason }}</p> }
        <p>Total : {{ o.total | currency: 'EUR' : 'symbol' : '1.2-2' : 'fr' }}</p>
      </article>
    } @empty {
      <p>Aucune commande pour le moment.</p>
    }
  `,
})
export class Orders {
  protected readonly orders = toSignal(inject(ApiService).myOrders(), { initialValue: [] });
}
