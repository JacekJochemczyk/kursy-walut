package pl.kursywalut.backend.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import pl.kursywalut.backend.dto.NbpTable;

import java.time.LocalDate;

@Component
public class NbpClient {

    private final RestClient restClient =
            RestClient.create("https://api.nbp.pl");

    public NbpTable[] fetchRates(LocalDate from, LocalDate to) {
        try {
            return restClient.get()
                    .uri("/api/exchangerates/tables/a/{from}/{to}/?format=json",
                            from, to)
                    .retrieve()
                    .body(NbpTable[].class);

        } catch (HttpClientErrorException.NotFound e) {
            return new NbpTable[0];

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Nie udalo sie pobrac danych z NBP."
            );
        }
    }
}