package pl.kursywalut.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.kursywalut.backend.model.CurrencyRate;

import java.time.LocalDate;
import java.util.List;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    List<CurrencyRate> findByRateDateOrderByCurrencyCodeAsc(LocalDate rateDate);

    List<CurrencyRate> findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(
            LocalDate from, LocalDate to);
}