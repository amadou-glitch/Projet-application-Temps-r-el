package org.example.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.ExchangeRateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ExchangeRateConsumer {
    private static final Logger log = LoggerFactory.getLogger(ExchangeRateConsumer.class);

    private final ObjectMapper objectMapper;
    private final ExchangeRateStorageService exchangeRateStorageService;

    public ExchangeRateConsumer(
            ObjectMapper objectMapper,
            ExchangeRateStorageService exchangeRateStorageService
    ) {
        this.objectMapper = objectMapper;
        this.exchangeRateStorageService = exchangeRateStorageService;
    }

    @KafkaListener(topics = "${exchange.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String message) {
        try {
            ExchangeRateEvent event = objectMapper.readValue(message, ExchangeRateEvent.class);
            exchangeRateStorageService.store(event);
            log.info("Consumed exchange rate event for currency {}", event.currency());
        } catch (JsonProcessingException exception) {
            log.error("Invalid message received from Kafka: {}", message, exception);
        }
    }
}
