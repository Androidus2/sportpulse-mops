import { Component, computed, inject, input } from '@angular/core';

import { FavoriteType } from '../../models/favorite';
import { Sport } from '../../models/sport';
import { FavoritesService } from '../../services/favorites.service';

@Component({
  selector: 'app-favorite-star',
  template: `
    <button
      type="button"
      class="favorite-star"
      [class.active]="active()"
      [attr.aria-pressed]="active()"
      [attr.aria-label]="label()"
      [title]="label()"
      (click)="toggle($event)"
    >
      <span aria-hidden="true">{{ active() ? '★' : '☆' }}</span>
    </button>
  `,
  styles: `
    .favorite-star {
      display: inline-grid;
      width: 2rem;
      height: 2rem;
      place-items: center;
      border: 1px solid var(--border);
      border-radius: 999px;
      background: transparent;
      color: var(--muted);
      cursor: pointer;
      font-size: 1rem;
      line-height: 1;
      transition:
        color 160ms ease,
        border-color 160ms ease;
    }

    .favorite-star:hover,
    .favorite-star:focus-visible {
      border-color: var(--accent);
      color: var(--accent);
    }

    .favorite-star.active {
      border-color: var(--accent);
      color: var(--accent);
    }
  `,
})
export class FavoriteStar {
  private readonly favorites = inject(FavoritesService);

  readonly type = input.required<FavoriteType>();
  readonly sport = input.required<Sport>();
  readonly itemId = input.required<number>();
  readonly name = input.required<string>();
  readonly logo = input<string | null | undefined>(null);

  protected readonly active = computed(() =>
    this.favorites.isFavorite({ type: this.type(), sport: this.sport(), id: this.itemId() }),
  );
  protected readonly label = computed(() =>
    this.active() ? `Elimină ${this.name()} din favorite` : `Adaugă ${this.name()} la favorite`,
  );

  protected toggle(event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    this.favorites.toggle({
      type: this.type(),
      sport: this.sport(),
      id: this.itemId(),
      name: this.name(),
      logo: this.logo() ?? null,
    });
  }
}
