import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <h2>{{ registering() ? 'Créer un compte' : 'Connexion' }}</h2>
    <form class="stack" (ngSubmit)="submit()">
      @if (registering()) {
        <input name="fullName" [(ngModel)]="fullName" placeholder="Nom complet" />
      }
      <input name="email" type="email" [(ngModel)]="email" placeholder="Email" required />
      <input name="password" type="password" [(ngModel)]="password" placeholder="Mot de passe (8 caractères min.)" required />
      @if (error()) { <p class="error">{{ error() }}</p> }
      <button type="submit">{{ registering() ? "S'inscrire" : 'Se connecter' }}</button>
    </form>
    <button class="link" (click)="registering.set(!registering())">
      {{ registering() ? "J'ai déjà un compte" : 'Créer un compte' }}
    </button>
  `,
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected email = '';
  protected password = '';
  protected fullName = '';
  protected readonly registering = signal(false);
  protected readonly error = signal<string | null>(null);

  submit(): void {
    this.error.set(null);
    const login = () =>
      this.auth.login(this.email, this.password).subscribe({
        next: () => this.router.navigate(['/']),
        error: () => this.error.set('Identifiants invalides'),
      });

    if (this.registering()) {
      this.auth.register(this.email, this.password, this.fullName).subscribe({
        next: login,
        error: () => this.error.set('Inscription impossible (email déjà utilisé ?)'),
      });
    } else {
      login();
    }
  }
}
