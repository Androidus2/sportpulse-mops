import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ApiUsageReport } from '../models/api-usage';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  getApiUsage(): Observable<ApiUsageReport> {
    return this.http.get<ApiUsageReport>('/api/admin/api-usage');
  }
}
