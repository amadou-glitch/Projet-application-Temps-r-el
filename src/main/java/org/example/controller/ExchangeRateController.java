package org.example.controller;

import org.example.model.ExchangeRate;
import org.example.model.ExchangeRateEventDocument;
import org.example.producer.ExchangeRateProducer;
import org.example.service.ExchangeRateService;
import org.example.service.ExchangeRateStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/exchange-rates")
public class ExchangeRateController {
    private final ExchangeRateService exchangeRateService;
    private final ExchangeRateProducer exchangeRateProducer;
    private final ExchangeRateStorageService exchangeRateStorageService;

    public ExchangeRateController(
            ExchangeRateService exchangeRateService,
            ExchangeRateProducer exchangeRateProducer,
            ExchangeRateStorageService exchangeRateStorageService
    ) {
        this.exchangeRateService = exchangeRateService;
        this.exchangeRateProducer = exchangeRateProducer;
        this.exchangeRateStorageService = exchangeRateStorageService;
    }

    @GetMapping("/latest")
    public ExchangeRate getLatestRates() {
        return exchangeRateService.getLatestSnapshot()
                .orElseGet(exchangeRateService::fetchLatestRates);
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ExchangeRate refreshRates() {
        ExchangeRate exchangeRate = exchangeRateService.fetchLatestRates();
        exchangeRateProducer.send(exchangeRate);
        return exchangeRate;
    }

    @GetMapping("/currency/{currency}")
    public List<ExchangeRateEventDocument> findByCurrency(@PathVariable String currency) {
        return exchangeRateStorageService.findByCurrency(currency);
    }
}
