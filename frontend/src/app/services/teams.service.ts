import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Sport } from '../models/sport';
import { TeamResponse } from '../models/team';

@Injectable({ providedIn: 'root' })
export class TeamsService {
  private readonly http = inject(HttpClient);

  getTeam(sport: Sport, id: number): Observable<TeamResponse> {
    return this.http.get<TeamResponse>(`/api/teams/${sport}/${id}`);
  }
}
