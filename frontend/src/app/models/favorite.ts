import { Sport } from './sport';

export type FavoriteType = 'team' | 'competition';

export interface Favorite {
  type: FavoriteType;
  sport: Sport;
  id: number;
  name: string;
  logo: string | null;
}

export function favoriteKey(item: Pick<Favorite, 'type' | 'sport' | 'id'>): string {
  return `${item.type}:${item.sport}:${item.id}`;
}
