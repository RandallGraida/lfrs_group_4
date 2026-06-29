import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AiChatResponse, AiParseSearchResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class AiService {
  constructor(private readonly http: HttpClient) {}

  chat(message: string, history: { role: 'user' | 'model'; content: string }[] = []): Observable<AiChatResponse> {
    return this.http.post<AiChatResponse>(`${environment.apiBaseUrl}/api/ai/chat`, {
      message,
      recentMessages: history,
    });
  }

  parseSearch(query: string): Observable<AiParseSearchResponse> {
    return this.http.post<AiParseSearchResponse>(`${environment.apiBaseUrl}/api/ai/parse-search`, { query });
  }
}
