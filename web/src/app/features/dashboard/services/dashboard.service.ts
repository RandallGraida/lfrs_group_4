import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DashboardMetrics, TrendMetrics } from '../../../core/models/models';
import { environment } from '../../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  constructor(private readonly http: HttpClient) {}

  getMetrics(params?: Record<string, string | number>): Observable<DashboardMetrics> {
    let url = `${environment.apiBaseUrl}/api/items/dashboard-metrics`;
    if (params) {
      const queryParams = new URLSearchParams();
      Object.entries(params).forEach(([key, val]) => {
        if (val !== undefined && val !== null) {
          queryParams.append(key, val.toString());
        }
      });
      if (queryParams.toString()) {
        url += `?${queryParams.toString()}`;
      }
    }
    return this.http.get<DashboardMetrics>(url);
  }

  getTrends(reporterId?: number): Observable<TrendMetrics> {
    const url = reporterId 
      ? `${environment.apiBaseUrl}/api/reports/trends?reporterId=${reporterId}`
      : `${environment.apiBaseUrl}/api/reports/trends`;
    return this.http.get<TrendMetrics>(url);
  }
}
