package pl.kursywalut.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "currency_rates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"currency_code", "rate_date"})
})
public class CurrencyRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "currency_name", nullable = false)
    private String currencyName;

    @Column(name = "exchange_rate", nullable = false, precision = 15, scale = 6)
    private BigDecimal rate;

    @Column(name = "rate_date", nullable = false)
    private LocalDate rateDate;

    protected CurrencyRate() {
    }

    public CurrencyRate(String currencyCode, String currencyName,
                        BigDecimal rate, LocalDate rateDate) {
        this.currencyCode = currencyCode;
        this.currencyName = currencyName;
        this.rate = rate;
        this.rateDate = rateDate;
    }

    public Long getId() {
        return id;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public LocalDate getRateDate() {
        return rateDate;
    }
}