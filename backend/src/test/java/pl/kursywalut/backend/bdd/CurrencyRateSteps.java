package pl.kursywalut.backend.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import pl.kursywalut.backend.client.NbpClient;
import pl.kursywalut.backend.dto.NbpRate;
import pl.kursywalut.backend.dto.NbpTable;
import pl.kursywalut.backend.model.CurrencyRate;
import pl.kursywalut.backend.repository.CurrencyRateRepository;
import pl.kursywalut.backend.service.CurrencyRateService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.BDDMockito.given;

public class CurrencyRateSteps {

    private final NbpClient nbpClient = mock(NbpClient.class);

    private final CurrencyRateRepository repository =
            mock(CurrencyRateRepository.class);

    private final CurrencyRateService service =
            new CurrencyRateService(nbpClient, repository);

    private final LocalDate date = LocalDate.of(2025, 1, 2);

    private int saved;
    private List<CurrencyRate> ratesToSave;

    @Given("w bazie nie ma kursu EUR")
    public void emptyDatabase() {
        given(repository
                .findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(date, date))
                .willReturn(List.of());
    }

    @Given("w bazie znajduje się kurs EUR")
    public void existingRate() {
        CurrencyRate rate = new CurrencyRate(
                "EUR", "euro", new BigDecimal("4.25"), date
        );

        given(repository
                .findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(date, date))
                .willReturn(List.of(rate));
    }

    @Given("NBP udostępnia kurs EUR")
    public void nbpReturnsRate() {
        NbpRate rate = new NbpRate(
                "euro", "EUR", new BigDecimal("4.25")
        );

        NbpTable table = new NbpTable(date, List.of(rate));

        given(nbpClient.fetchRates(date, date))
                .willReturn(new NbpTable[]{table});

        given(repository.saveAll(anyList()))
                .willAnswer(invocation -> {
                    ratesToSave = invocation.getArgument(0);
                    return ratesToSave;
                });
    }

    @When("użytkownik pobiera kursy walut")
    public void fetchRates() {
        saved = service.fetchRates(date, date);
    }

    @Then("liczba nowych kursów wynosi {int}")
    public void checkResult(int expected) {
        assertEquals(expected, saved);
        assertEquals(expected, ratesToSave.size());
    }
}