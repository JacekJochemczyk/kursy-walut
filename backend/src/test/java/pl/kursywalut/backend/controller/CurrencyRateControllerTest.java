package pl.kursywalut.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pl.kursywalut.backend.model.CurrencyRate;
import pl.kursywalut.backend.service.CurrencyRateService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CurrencyRateController.class)
class CurrencyRateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CurrencyRateService service;

    private final LocalDate from = LocalDate.of(2026, 1, 2);
    private final LocalDate to = LocalDate.of(2026, 1, 5);

    private final CurrencyRate rate = new CurrencyRate(
            "EUR", "euro", new BigDecimal("4.20"), from
    );

    @Test
    void shouldReturnCurrencies() throws Exception {

        // Given
        given(service.getCurrencies())
                .willReturn(List.of("EUR", "USD"));

        // When
        ResultActions result = mockMvc.perform(get("/currencies"));

        // Then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("EUR"))
                .andExpect(jsonPath("$[1]").value("USD"));
    }

    @Test
    void shouldReturnRatesByDate() throws Exception {

        // Given
        given(service.getRatesByDate(from))
                .willReturn(List.of(rate));

        // When
        ResultActions result = mockMvc.perform(
                get("/currencies/2026-01-02"));

        // Then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].currencyCode").value("EUR"))
                .andExpect(jsonPath("$[0].rateDate").value("2026-01-02"));
    }

    @Test
    void shouldReturnRatesByRange() throws Exception {

        // Given
        given(service.getRatesByRange(from, to))
                .willReturn(List.of(rate));

        // When
        ResultActions result = mockMvc.perform(
                get("/currencies/range")
                        .param("from", from.toString())
                        .param("to", to.toString()));

        // Then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].currencyCode").value("EUR"));
    }

    @Test
    void shouldFetchRates() throws Exception {

        // Given
        given(service.fetchRates(from, to)).willReturn(32);

        // When
        ResultActions result = mockMvc.perform(
                post("/currencies/fetch")
                        .param("from", from.toString())
                        .param("to", to.toString()));

        // Then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(32));
    }

    @Test
    void shouldRejectInvalidDate() throws Exception {

        // When
        ResultActions result = mockMvc.perform(
                get("/currencies/abc"));

        // Then
        result.andExpect(status().isBadRequest());
    }
}