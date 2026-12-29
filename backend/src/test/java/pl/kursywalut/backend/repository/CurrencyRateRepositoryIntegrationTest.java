package pl.kursywalut.backend.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import pl.kursywalut.backend.model.CurrencyRate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class CurrencyRateRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    private CurrencyRateRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndReadRate() {

        // Given
        LocalDate date = LocalDate.of(2025, 1, 2);

        CurrencyRate rate = new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.25"), date
        );

        // When
        repository.saveAndFlush(rate);
        entityManager.clear();

        List<CurrencyRate> result =
                repository.findByRateDateOrderByCurrencyCodeAsc(date);

        // Then
        assertEquals(1, result.size());
        assertEquals("EUR", result.getFirst().getCurrencyCode());
        assertEquals(0, new BigDecimal("4.25")
                .compareTo(result.getFirst().getRate()));
    }

    @Test
    void shouldReturnRatesFromSelectedRange() {

        // Given
        LocalDate from = LocalDate.of(2025, 1, 2);
        LocalDate to = LocalDate.of(2025, 1, 3);

        repository.saveAndFlush(new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.25"), from
        ));

        repository.saveAndFlush(new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.30"), to
        ));

        repository.saveAndFlush(new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.35"), to.plusDays(3)
        ));

        // When
        List<CurrencyRate> result = repository
                .findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(from, to);

        // Then
        assertEquals(2, result.size());
        assertEquals(from, result.get(0).getRateDate());
        assertEquals(to, result.get(1).getRateDate());
    }

    @Test
    void shouldRejectDuplicateRates() {

        // Given
        LocalDate date = LocalDate.of(2025, 1, 2);

        repository.saveAndFlush(new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.25"), date
        ));

        CurrencyRate duplicate = new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.25"), date
        );

        // When / Then
        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(duplicate));
    }

    @Test
    void shouldReturnDistinctCurrencyCodes() {

        // Given
        LocalDate date = LocalDate.of(2025, 1, 2);

        repository.saveAndFlush(new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.25"), date
        ));

        repository.saveAndFlush(new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.30"), date.plusDays(1)
        ));

        repository.saveAndFlush(new CurrencyRate(
                "USD", "dolar", new BigDecimal("4.10"), date
        ));

        // When
        List<String> currencies = repository.findDistinctCurrencyCodes();

        // Then
        assertEquals(List.of("EUR", "USD"), currencies);
    }
}