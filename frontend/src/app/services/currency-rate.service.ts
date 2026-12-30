import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CurrencyRate } from '../models/currency-rate';

@Injectable({
  providedIn: 'root'
})
export class CurrencyRateService {

  private http = inject(HttpClient);
  private apiUrl = '/api/currencies';

  getCurrencies() {
    return this.http.get<string[]>(this.apiUrl);
  }

  getRatesByDate(date: string) {
    return this.http.get<CurrencyRate[]>(`${this.apiUrl}/${date}`);
  }

  getRatesByRange(from: string, to: string) {
    return this.http.get<CurrencyRate[]>(`${this.apiUrl}/range`, {
      params: { from, to }
    });
  }

  fetchRates(from: string, to: string) {
    return this.http.post<{ saved: number }>(
      `${this.apiUrl}/fetch`, null, {
        params: { from, to }
      }
    );
  }
}
