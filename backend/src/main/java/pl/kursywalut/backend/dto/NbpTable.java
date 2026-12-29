package pl.kursywalut.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NbpTable(
        LocalDate effectiveDate,
        List<NbpRate> rates
) {
}