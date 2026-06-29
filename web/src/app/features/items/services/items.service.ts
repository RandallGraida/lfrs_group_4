import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Item, Category, ClaimSubmission } from '../../../core/models/models';
import { PaginatedResponseModel } from '../../../shared/models/paginated-response.model';
import { environment } from '../../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ItemsService {
  constructor(private readonly http: HttpClient) {}

  list(
    page = 1,
    size = 10,
    criteria?: Record<string, string | number | undefined>,
  ): Observable<PaginatedResponseModel<Item>> {
    let url = `${environment.apiBaseUrl}/api/items?page=${page}&size=${size}`;
    if (criteria) {
      const queryParams = new URLSearchParams();
      Object.entries(criteria).forEach(([key, val]) => {
        if (val !== undefined && val !== null && val !== '') {
          queryParams.append(key, val.toString());
        }
      });
      if (queryParams.toString()) {
        url += `&${queryParams.toString()}`;
      }
    }
    return this.http.get<PaginatedResponseModel<Item>>(url);
  }

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${environment.apiBaseUrl}/api/categories`);
  }

  getById(id: number): Observable<Item> {
    return this.http.get<Item>(`${environment.apiBaseUrl}/api/items/${id}`);
  }

  getMatches(id: number): Observable<Item[]> {
    return this.http.get<Item[]>(`${environment.apiBaseUrl}/api/items/${id}/matches`);
  }

  registerItem(item: Item): Observable<Item> {
    return this.http.post<Item>(`${environment.apiBaseUrl}/api/items`, item);
  }

  updateItem(item: Item): Observable<Item> {
    return this.http.put<Item>(`${environment.apiBaseUrl}/api/items`, item);
  }

  updateStatus(id: number, status: Item['status']): Observable<Item> {
    return this.http.put<Item>(`${environment.apiBaseUrl}/api/items/${id}/status`, { status });
  }

  updateClassification(id: number, highValue: boolean): Observable<Item> {
    return this.http.put<Item>(`${environment.apiBaseUrl}/api/items/${id}/classification`, { highValue });
  }

  getArchivedItems(page = 1, size = 20): Observable<PaginatedResponseModel<Item>> {
    return this.http.get<PaginatedResponseModel<Item>>(
      `${environment.apiBaseUrl}/api/archived-items?page=${page}&size=${size}`,
    );
  }

  submitClaim(submission: ClaimSubmission): Observable<void> {
    return this.http.post<void>(`${environment.apiBaseUrl}/api/claims`, submission);
  }
}
