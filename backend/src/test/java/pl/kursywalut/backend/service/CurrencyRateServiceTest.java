package pl.kursywalut.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import pl.kursywalut.backend.client.NbpClient;
import pl.kursywalut.backend.dto.NbpRate;
import pl.kursywalut.backend.dto.NbpTable;
import pl.kursywalut.backend.model.CurrencyRate;
import pl.kursywalut.backend.repository.CurrencyRateRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.*;
import static org.mockito.ArgumentMatchers.anyList;

@ExtendWith(MockitoExtension.class)
class CurrencyRateServiceTest {

    @Mock
    private NbpClient nbpClient;

    @Mock
    private CurrencyRateRepository repository;

    @InjectMocks
    private CurrencyRateService service;

    @Test
    void shouldSaveNewRates() {

        // Given
        LocalDate date = LocalDate.of(2025, 1, 2);

        NbpRate rate = new NbpRate(
                "euro", "EUR", new BigDecimal("4.25")
        );

        NbpTable table = new NbpTable(date, List.of(rate));

        given(repository
                .findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(date, date))
                .willReturn(List.of());

        given(nbpClient.fetchRates(date, date))
                .willReturn(new NbpTable[]{table});

        // When
        int saved = service.fetchRates(date, date);

        // Then
        assertEquals(1, saved);
        then(repository).should().saveAll(anyList());
    }

    @Test
    void shouldSkipExistingRates() {

        // Given
        LocalDate date = LocalDate.of(2025, 1, 2);

        CurrencyRate existing = new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.25"), date
        );

        NbpTable table = new NbpTable(date, List.of(
                new NbpRate("euro", "EUR", new BigDecimal("4.25"))
        ));

        given(repository
                .findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(date, date))
                .willReturn(List.of(existing));

        given(nbpClient.fetchRates(date, date))
                .willReturn(new NbpTable[]{table});

        // When
        int saved = service.fetchRates(date, date);

        // Then
        assertEquals(0, saved);
        then(repository).should().saveAll(List.of());
    }

    @Test
    void shouldRejectInvalidRange() {

        // Given
        LocalDate from = LocalDate.of(2025, 2, 1);
        LocalDate to = LocalDate.of(2025, 1, 1);

        // When
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.fetchRates(from, to)
        );

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        then(nbpClient).shouldHaveNoInteractions();
        then(repository).shouldHaveNoInteractions();
    }

    @Test
    void shouldSplitLongRangeIntoChunks() {

        // Given
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 4, 10);

        LocalDate firstEnd = from.plusDays(92);
        LocalDate secondStart = firstEnd.plusDays(1);

        given(repository
                .findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(from, to))
                .willReturn(List.of());

        given(nbpClient.fetchRates(from, firstEnd))
                .willReturn(new NbpTable[0]);

        given(nbpClient.fetchRates(secondStart, to))
                .willReturn(new NbpTable[0]);

        // When
        int saved = service.fetchRates(from, to);

        // Then
        assertEquals(0, saved);
        then(nbpClient).should().fetchRates(from, firstEnd);
        then(nbpClient).should().fetchRates(secondStart, to);
        then(nbpClient).shouldHaveNoMoreInteractions();
    }
}