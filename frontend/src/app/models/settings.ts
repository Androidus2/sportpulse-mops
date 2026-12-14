import { Sport } from './sport';

export interface SiteSettings {
  sports: { id: Sport; enabled: boolean }[];
  popularCompetitions: { sport: Sport; id: number; name: string }[];
}
