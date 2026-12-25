import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { CartService } from '../../core/cart.service';
import { CartSuggestion, ChatMessage } from '../../core/models';

/**
 * Assistant d'achat IA (panneau flottant).
 * Les suggestions de l'agent ne sont ajoutées au panier qu'après un clic de l'utilisateur.
 */
@Component({
  selector: 'app-chat-panel',
  imports: [FormsModule],
  styles: `
    :host { position: fixed; right: 1rem; bottom: 1rem; z-index: 10; }
    .panel { width: 360px; max-height: 70vh; display: flex; flex-direction: column;
             background: #fff; border: 1px solid #ddd; border-radius: 12px; box-shadow: 0 8px 24px #0002; }
    .messages { flex: 1; overflow-y: auto; padding: .75rem; display: flex; flex-direction: column; gap: .5rem; }
    .msg { padding: .5rem .75rem; border-radius: 10px; white-space: pre-wrap; }
    .user { align-self: flex-end; background: #2a4bd7; color: #fff; }
    .assistant { align-self: flex-start; background: #f1f2f6; }
    form { display: flex; gap: .5rem; padding: .5rem; border-top: 1px solid #eee; }
    form input { flex: 1; }
    .fab { border-radius: 999px; padding: .75rem 1rem; }
  `,
  template: `
    @if (open()) {
      <section class="panel" aria-label="Assistant d'achat">
        <header class="row" style="padding:.5rem .75rem;border-bottom:1px solid #eee">
          <strong>Assistant Shop</strong>
          <button class="link" (click)="open.set(false)" aria-label="Fermer">✕</button>
        </header>
        <div class="messages">
          @if (!auth.isLoggedIn()) {
            <p class="muted">Connectez-vous pour discuter avec l'assistant.</p>
          }
          @for (m of messages(); track $index) {
            <div class="msg" [class]="m.role">{{ m.text }}</div>
            @for (s of m.suggestions ?? []; track s.sku) {
              <button (click)="accept(s)">Ajouter {{ s.quantity }} × {{ s.sku }}</button>
            }
          }
          @if (thinking()) { <div class="msg assistant">…</div> }
        </div>
        <form (ngSubmit)="send()">
          <input name="draft" [(ngModel)]="draft" placeholder="Ex. un casque sans fil à moins de 200 €"
                 [disabled]="!auth.isLoggedIn() || thinking()" />
          <button type="submit" [disabled]="!draft.trim() || thinking()">Envoyer</button>
        </form>
      </section>
    } @else {
      <button class="fab" (click)="open.set(true)">💬 Assistant</button>
    }
  `,
})
export class ChatPanel {
  private readonly api = inject(ApiService);
  private readonly cart = inject(CartService);
  protected readonly auth = inject(AuthService);

  private readonly conversationId = crypto.randomUUID();
  protected readonly open = signal(false);
  protected readonly thinking = signal(false);
  protected readonly messages = signal<ChatMessage[]>([
    { role: 'assistant', text: 'Bonjour ! Que cherchez-vous aujourd’hui ?' },
  ]);
  protected draft = '';

  send(): void {
    const text = this.draft.trim();
    if (!text) return;
    this.draft = '';
    this.messages.update(m => [...m, { role: 'user', text }]);
    this.thinking.set(true);

    this.api.chat(this.conversationId, text).subscribe({
      next: res => {
        this.messages.update(m => [...m, { role: 'assistant', text: res.reply, suggestions: res.suggestions }]);
        this.thinking.set(false);
      },
      error: () => {
        this.messages.update(m => [...m, { role: 'assistant', text: 'Désolé, une erreur est survenue.' }]);
        this.thinking.set(false);
      },
    });
  }

  accept(s: CartSuggestion): void {
    // On recharge le produit depuis le catalogue : le prix affiché vient toujours du backend.
    this.api.getProduct(s.sku).subscribe(p => this.cart.add(p, s.quantity));
  }
}
