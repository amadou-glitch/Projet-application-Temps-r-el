package org.example.service;

import org.example.model.ExchangeRate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ExchangeRateService {
    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final AtomicReference<ExchangeRate> latestSnapshot = new AtomicReference<>();

    @Value("${exchange.api.url}")
    private String apiUrl;

    public ExchangeRate fetchLatestRates() {
        ExchangeRateApiResponse response = restTemplate.getForObject(apiUrl, ExchangeRateApiResponse.class);
        if (response == null || response.rates() == null || response.rates().isEmpty()) {
            throw new IllegalStateException("No exchange rates returned by provider API");
        }

        ExchangeRate exchangeRate = new ExchangeRate();
        exchangeRate.setBaseCurrency(response.base() == null ? "USD" : response.base());
        exchangeRate.setRates(new LinkedHashMap<>(response.rates()));
        exchangeRate.setTimestamp(LocalDateTime.now());

        latestSnapshot.set(exchangeRate);
        log.info("Fetched latest rates using base currency {}", exchangeRate.getBaseCurrency());
        return exchangeRate;
    }

    public Optional<ExchangeRate> getLatestSnapshot() {
        return Optional.ofNullable(latestSnapshot.get());
    }

    private record ExchangeRateApiResponse(String base, Map<String, Double> rates) {
    }
}
