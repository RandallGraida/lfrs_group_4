import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ItemModel } from '../models/item.model';
import { PaginatedResponseModel } from '../../../shared/models/paginated-response.model';
import { environment } from '../../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ItemsService {
  constructor(private readonly http: HttpClient) {}

  list(page = 1, size = 10): Observable<PaginatedResponseModel<ItemModel>> {
    return this.http.get<PaginatedResponseModel<ItemModel>>(
      `${environment.apiBaseUrl}/api/items?page=${page}&size=${size}`,
    );
  }
}
