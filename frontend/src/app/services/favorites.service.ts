import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, effect, inject, signal, untracked } from '@angular/core';
import { Router } from '@angular/router';

import { Favorite, favoriteKey } from '../models/favorite';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class FavoritesService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly items = signal<Favorite[]>([]);
  private readonly keys = computed(() => new Set(this.items().map(favoriteKey)));

  readonly favorites = this.items.asReadonly();
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      const user = this.auth.user();
      untracked(() => (user ? this.reload() : this.clear()));
    });
  }

  reload(): void {
    this.loading.set(true);
    this.error.set(null);
    this.http.get<Favorite[]>('/api/favorites').subscribe({
      next: (items) => {
        this.items.set(items);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.error.set(message(error, 'Favoritele nu au putut fi încărcate.'));
      },
    });
  }

  isFavorite(item: Pick<Favorite, 'type' | 'sport' | 'id'>): boolean {
    return this.keys().has(favoriteKey(item));
  }

  toggle(item: Favorite): void {
    if (!this.auth.isAuthenticated()) {
      void this.router.navigate(['/login'], {
        queryParams: { returnUrl: this.router.url, reason: 'favorites' },
      });
      return;
    }
    if (this.isFavorite(item)) this.remove(item);
    else this.add(item);
  }

  remove(item: Favorite): void {
    const before = this.items();
    this.items.set(before.filter((existing) => favoriteKey(existing) !== favoriteKey(item)));
    this.error.set(null);
    this.http.delete<void>(`/api/favorites/${path(item)}`).subscribe({
      error: (error: HttpErrorResponse) => {
        this.items.set(before);
        this.error.set(message(error, 'Favoritul nu a putut fi eliminat.'));
      },
    });
  }

  private add(item: Favorite): void {
    const before = this.items();
    this.items.set([...before, item]);
    this.error.set(null);
    this.http
      .put<Favorite>(`/api/favorites/${path(item)}`, { name: item.name, logo: item.logo })
      .subscribe({
        error: (error: HttpErrorResponse) => {
          this.items.set(before);
          this.error.set(message(error, 'Favoritul nu a putut fi salvat.'));
        },
      });
  }

  private clear(): void {
    this.items.set([]);
    this.error.set(null);
  }
}

function path(item: Favorite): string {
  return `${item.type}/${item.sport}/${item.id}`;
}

function message(error: HttpErrorResponse, fallback: string): string {
  return typeof error.error?.detail === 'string' ? error.error.detail : fallback;
}
