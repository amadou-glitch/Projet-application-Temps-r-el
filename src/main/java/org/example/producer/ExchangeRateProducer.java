package org.example.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.ExchangeRate;
import org.example.model.ExchangeRateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class ExchangeRateProducer {
    private static final Logger log = LoggerFactory.getLogger(ExchangeRateProducer.class);

    @Value("${exchange.topic}")
    private String topic;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public ExchangeRateProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void send(ExchangeRate rate) {
        CompletableFuture.runAsync(() -> publishRates(rate))
                .exceptionally(exception -> {
                    log.error("Failed to publish exchange rates to Kafka", exception);
                    return null;
                });
    }

    private void publishRates(ExchangeRate rate) {
        rate.getRates().forEach((currency, value) -> {
            ExchangeRateEvent event = new ExchangeRateEvent(
                    rate.getBaseCurrency(),
                    currency,
                    value,
                    rate.getTimestamp()
            );
            kafkaTemplate.send(topic, currency, toJson(event));
        });
        log.info("Published {} rates to topic {}", rate.getRates().size(), topic);
    }

    private String toJson(ExchangeRateEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize exchange rate event", exception);
        }
    }
}
