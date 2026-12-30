import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { CurrencyRateService } from './currency-rate.service';
import { CurrencyRate } from '../models/currency-rate';

describe('CurrencyRateService', () => {

  let service: CurrencyRateService;
  let httpMock: HttpTestingController;

  const rate: CurrencyRate = {
    id: 1,
    currencyCode: 'EUR',
    currencyName: 'euro',
    rate: 4.25,
    rateDate: '2025-01-02'
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(CurrencyRateService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should return currencies', () => {

    // Given
    const currencies = ['EUR', 'USD'];
    let result: string[] = [];

    // When
    service.getCurrencies().subscribe(data => result = data);

    const request = httpMock.expectOne('/api/currencies');
    request.flush(currencies);

    // Then
    expect(request.request.method).toBe('GET');
    expect(result).toEqual(currencies);
  });

  it('should return rates by date', () => {

    // Given
    const date = '2025-01-02';
    let result: CurrencyRate[] = [];

    // When
    service.getRatesByDate(date).subscribe(data => result = data);

    const request = httpMock.expectOne(`/api/currencies/${date}`);
    request.flush([rate]);

    // Then
    expect(request.request.method).toBe('GET');
    expect(result).toEqual([rate]);
  });

  it('should return rates by range', () => {

    // Given
    const from = '2025-01-01';
    const to = '2025-01-31';
    let result: CurrencyRate[] = [];

    // When
    service.getRatesByRange(from, to).subscribe(data => result = data);

    const request = httpMock.expectOne(
      req => req.url === '/api/currencies/range'
    );

    request.flush([rate]);

    // Then
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('from')).toBe(from);
    expect(request.request.params.get('to')).toBe(to);
    expect(result).toEqual([rate]);
  });

  it('should fetch new rates', () => {

    // Given
    const from = '2025-01-01';
    const to = '2025-01-31';
    let saved = 0;

    // When
    service.fetchRates(from, to).subscribe(data => saved = data.saved);

    const request = httpMock.expectOne(
      req => req.url === '/api/currencies/fetch'
    );

    request.flush({ saved: 32 });

    // Then
    expect(request.request.method).toBe('POST');
    expect(request.request.params.get('from')).toBe(from);
    expect(request.request.params.get('to')).toBe(to);
    expect(saved).toBe(32);
  });
});
