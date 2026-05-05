package org.example.scheduler;

import org.example.producer.ExchangeRateProducer;
import org.example.service.ExchangeRateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ExchangeRateScheduler {
    private static final Logger log = LoggerFactory.getLogger(ExchangeRateScheduler.class);

    private final ExchangeRateProducer producer;
    private final ExchangeRateService exchangeRateService;

    @Value("${exchange.scheduler.enabled:true}")
    private boolean schedulerEnabled;

    public ExchangeRateScheduler(ExchangeRateProducer producer, ExchangeRateService exchangeRateService) {
        this.producer = producer;
        this.exchangeRateService = exchangeRateService;
    }

    @Scheduled(fixedRateString = "${exchange.fetch.interval}")
    public void fetchAndPublish() {
        if (!schedulerEnabled) {
            return;
        }

        try {
            var exchangeRate = exchangeRateService.fetchLatestRates();
            producer.send(exchangeRate);
            log.info("Fetched and published {} exchange rates", exchangeRate.getRates().size());
        } catch (Exception exception) {
            log.error("Failed to fetch exchange rates", exception);
        }
    }
}
