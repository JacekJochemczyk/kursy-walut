import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyRate } from './models/currency-rate';
import { CurrencyRateService } from './services/currency-rate.service';

type Period = 'year' | 'quarter' | 'month' | 'day';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {

  private service = inject(CurrencyRateService);

  today = new Date().toLocaleDateString('sv-SE', {
    timeZone: 'Europe/Warsaw'
  });

  minDate = '2002-01-02';
  date = this.today;
  period: Period = 'day';

  rates = signal<CurrencyRate[]>([]);
  message = signal('');
  loading = signal(false);

  selectPeriod(period: Period) {
    this.period = period;
    this.clearResults();
  }

  clearResults() {
    this.rates.set([]);
    this.message.set('');
  }

  isDateValid() {
    return this.date >= this.minDate && this.date <= this.today;
  }

  getRange() {

    if (this.period === 'day') {
      return { from: this.date, to: this.date };
    }

    const [year, month] = this.date.split('-').map(Number);

    let startMonth = month - 1;
    let months = 1;

    if (this.period === 'year') {
      startMonth = 0;
      months = 12;
    }

    if (this.period === 'quarter') {
      startMonth = Math.floor(startMonth / 3) * 3;
      months = 3;
    }

    const from = new Date(Date.UTC(year, startMonth, 1))
      .toISOString().slice(0, 10);

    const to = new Date(Date.UTC(year, startMonth + months, 0))
      .toISOString().slice(0, 10);

    return {
      from: from < this.minDate ? this.minDate : from,
      to: to > this.today ? this.today : to
    };
  }

  showRates(message = '') {

    if (!this.isDateValid()) {
      this.message.set('Wybierz poprawną datę.');
      return;
    }

    this.loading.set(true);
    this.rates.set([]);

    const { from, to } = this.getRange();

    const request = this.period === 'day'
      ? this.service.getRatesByDate(this.date)
      : this.service.getRatesByRange(from, to);

    request.subscribe({
      next: rates => {
        this.rates.set(rates);
        this.message.set(message || `Liczba kursów: ${rates.length}`);
        this.loading.set(false);
      },
      error: () => {
        this.message.set('Nie udało się wyświetlić kursów.');
        this.loading.set(false);
      }
    });
  }

  fetchRates() {

    if (!this.isDateValid()) {
      this.message.set('Wybierz poprawną datę.');
      return;
    }

    this.loading.set(true);
    this.clearResults();

    const { from, to } = this.getRange();

    this.service.fetchRates(from, to).subscribe({
      next: result => {
        this.showRates(`Zapisano nowych kursów: ${result.saved}`);
      },
      error: () => {
        this.message.set('Nie udało się pobrać danych z NBP.');
        this.loading.set(false);
      }
    });
  }
}
