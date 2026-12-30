import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { App } from './app';
import { CurrencyRate } from './models/currency-rate';
import { CurrencyRateService } from './services/currency-rate.service';

describe('App', () => {

  let fixture: ComponentFixture<App>;
  let app: App;
  let service: jasmine.SpyObj<CurrencyRateService>;

  const rate: CurrencyRate = {
    id: 1,
    currencyCode: 'EUR',
    currencyName: 'euro',
    rate: 4.25,
    rateDate: '2025-01-02'
  };

  beforeEach(async () => {

    service = jasmine.createSpyObj('CurrencyRateService', [
      'fetchRates',
      'getRatesByDate',
      'getRatesByRange'
    ]);

    service.fetchRates.and.returnValue(of({ saved: 1 }));
    service.getRatesByDate.and.returnValue(of([rate]));
    service.getRatesByRange.and.returnValue(of([rate]));

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        { provide: CurrencyRateService, useValue: service }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(App);
    app = fixture.componentInstance;

    app.today = '2026-01-01';
    app.date = '2025-01-02';

    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should fetch rates after clicking button', async () => {

    // Given
    const element = fixture.nativeElement as HTMLElement;
    const buttons = element.querySelectorAll<HTMLButtonElement>(
      '.filters button'
    );

    // When
    buttons[0].click();
    await fixture.whenStable();
    fixture.detectChanges();

    // Then
    expect(service.fetchRates).toHaveBeenCalledWith(
      '2025-01-02', '2025-01-02'
    );

    expect(element.textContent).toContain(
      'Zapisano nowych kursów: 1'
    );
  });

  it('should display rates in table', async () => {

    // Given
    app.selectPeriod('month');
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    const buttons = element.querySelectorAll<HTMLButtonElement>(
      '.filters button'
    );

    // When
    buttons[1].click();
    await fixture.whenStable();
    fixture.detectChanges();

    // Then
    expect(service.getRatesByRange).toHaveBeenCalledWith(
      '2025-01-01', '2025-01-31'
    );

    const rows = element.querySelectorAll('tbody tr');

    expect(rows.length).toBe(1);
    expect(rows[0].textContent).toContain('EUR');
    expect(rows[0].textContent).toContain('euro');
    expect(rows[0].textContent).toContain('4.25');
  });

  it('should calculate selected date ranges', () => {

    // Given
    app.date = '2025-05-15';

    // When
    app.selectPeriod('year');
    const year = app.getRange();

    app.selectPeriod('quarter');
    const quarter = app.getRange();

    app.selectPeriod('month');
    const month = app.getRange();

    app.selectPeriod('day');
    const day = app.getRange();

    // Then
    expect(year).toEqual({
      from: '2025-01-01',
      to: '2025-12-31'
    });

    expect(quarter).toEqual({
      from: '2025-04-01',
      to: '2025-06-30'
    });

    expect(month).toEqual({
      from: '2025-05-01',
      to: '2025-05-31'
    });

    expect(day).toEqual({
      from: '2025-05-15',
      to: '2025-05-15'
    });
  });
});
