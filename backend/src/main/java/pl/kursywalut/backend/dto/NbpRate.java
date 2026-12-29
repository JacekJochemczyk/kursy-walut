package pl.kursywalut.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NbpRate(
        String currency,
        String code,
        BigDecimal mid
) {
}