import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { LineupsResponse, PlayerResponse, SquadResponse } from '../models/player';
import { Sport } from '../models/sport';

@Injectable({ providedIn: 'root' })
export class PlayersService {
  private readonly http = inject(HttpClient);

  getSquad(sport: Sport, teamId: number): Observable<SquadResponse> {
    return this.http.get<SquadResponse>(`/api/teams/${sport}/${teamId}/squad`);
  }

  getPlayer(sport: Sport, id: number, season: number | null): Observable<PlayerResponse> {
    const params = season === null ? undefined : new HttpParams().set('season', season);
    return this.http.get<PlayerResponse>(`/api/players/${sport}/${id}`, { params });
  }

  getLineups(sport: Sport, matchId: number): Observable<LineupsResponse> {
    return this.http.get<LineupsResponse>(`/api/matches/${sport}/${matchId}/lineups`);
  }
}
