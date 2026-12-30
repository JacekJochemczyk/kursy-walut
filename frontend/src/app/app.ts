import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyRate } from './models/currency-rate';
import { CurrencyRateService } from './services/currency-rate.service';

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

  date = this.today;

  rates = signal<CurrencyRate[]>([]);
  message = signal('');
  loading = signal(false);

  showRates(message = '') {

    if (!this.date || this.date < '2002-01-02' || this.date > this.today) {
      this.message.set('Wybierz poprawną datę.');
      return;
    }

    this.loading.set(true);
    this.rates.set([]);

    this.service.getRatesByDate(this.date).subscribe({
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

    if (!this.date || this.date < '2002-01-02' || this.date > this.today) {
      this.message.set('Wybierz poprawną datę.');
      return;
    }

    this.loading.set(true);

    this.service.fetchRates(this.date, this.date).subscribe({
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
