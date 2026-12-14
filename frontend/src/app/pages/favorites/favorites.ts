import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Favorite } from '../../models/favorite';
import { SPORTS } from '../../models/sport';
import { FavoritesService } from '../../services/favorites.service';

@Component({
  selector: 'app-favorites',
  imports: [RouterLink],
  templateUrl: './favorites.html',
  styleUrl: './favorites.scss',
})
export class Favorites {
  protected readonly favorites = inject(FavoritesService);
  protected readonly teams = computed(() =>
    this.favorites.favorites().filter((item) => item.type === 'team'),
  );
  protected readonly competitions = computed(() =>
    this.favorites.favorites().filter((item) => item.type === 'competition'),
  );

  protected sportLabel(sport: Favorite['sport']): string {
    return SPORTS.find((option) => option.id === sport)?.label ?? sport;
  }

  protected remove(item: Favorite): void {
    this.favorites.remove(item);
  }
}
