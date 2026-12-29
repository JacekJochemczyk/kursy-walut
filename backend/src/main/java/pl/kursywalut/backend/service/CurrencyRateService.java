package pl.kursywalut.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.kursywalut.backend.client.NbpClient;
import pl.kursywalut.backend.dto.NbpRate;
import pl.kursywalut.backend.dto.NbpTable;
import pl.kursywalut.backend.model.CurrencyRate;
import pl.kursywalut.backend.repository.CurrencyRateRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CurrencyRateService {

    private final NbpClient nbpClient;
    private final CurrencyRateRepository repository;

    public CurrencyRateService(NbpClient nbpClient,
                               CurrencyRateRepository repository) {
        this.nbpClient = nbpClient;
        this.repository = repository;
    }

    public int fetchRates(LocalDate from, LocalDate to) {

        if (from.isAfter(to)
                || from.isBefore(LocalDate.of(2002, 1, 2))
                || to.isAfter(LocalDate.now(ZoneId.of("Europe/Warsaw")))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nieprawidlowy zakres dat."
            );
        }

        Set<String> existing = new HashSet<>();

        for (CurrencyRate rate :
                repository.findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(from, to)) {
            existing.add(rate.getRateDate() + ":" + rate.getCurrencyCode());
        }

        List<CurrencyRate> newRates = new ArrayList<>();
        LocalDate current = from;

        while (!current.isAfter(to)) {

            LocalDate end = current.plusDays(92);

            if (end.isAfter(to)) {
                end = to;
            }

            NbpTable[] tables = nbpClient.fetchRates(current, end);

            if (tables != null) {
                for (NbpTable table : tables) {
                    for (NbpRate rate : table.rates()) {

                        String key = table.effectiveDate() + ":" + rate.code();

                        if (existing.add(key)) {
                            newRates.add(new CurrencyRate(
                                    rate.code(),
                                    rate.currency(),
                                    rate.mid(),
                                    table.effectiveDate()
                            ));
                        }
                    }
                }
            }

            current = end.plusDays(1);
        }

        repository.saveAll(newRates);

        return newRates.size();
    }
    public List<String> getCurrencies() {
        return repository.findDistinctCurrencyCodes();
    }

    public List<CurrencyRate> getRatesByDate(LocalDate date) {
        return repository.findByRateDateOrderByCurrencyCodeAsc(date);
    }

    public List<CurrencyRate> getRatesByRange(LocalDate from, LocalDate to) {

        if (from.isAfter(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nieprawidlowy zakres dat."
            );
        }

        return repository
                .findByRateDateBetweenOrderByRateDateAscCurrencyCodeAsc(from, to);
    }
}