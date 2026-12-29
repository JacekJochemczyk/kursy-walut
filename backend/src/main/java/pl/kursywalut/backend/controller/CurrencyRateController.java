package pl.kursywalut.backend.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import pl.kursywalut.backend.service.CurrencyRateService;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/currencies")
public class CurrencyRateController {

    private final CurrencyRateService service;

    public CurrencyRateController(CurrencyRateService service) {
        this.service = service;
    }

    @PostMapping("/fetch")
    public Map<String, Integer> fetch(
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,

            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        int saved = service.fetchRates(from, to);

        return Map.of("saved", saved);
    }
}