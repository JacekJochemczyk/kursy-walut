package pl.kursywalut.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.kursywalut.backend.model.CurrencyRate;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    List<CurrencyRate> findByRateDateOrderByCurrencyCodeAsc(LocalDate rateDate);

    List<CurrencyRate> findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(
            LocalDate from, LocalDate to);

    @Query("SELECT DISTINCT r.currencyCode FROM CurrencyRate r ORDER BY r.currencyCode")
    List<String> findDistinctCurrencyCodes();
}