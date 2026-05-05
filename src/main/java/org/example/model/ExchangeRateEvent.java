package org.example.model;

import java.time.LocalDateTime;

public record ExchangeRateEvent(
        String baseCurrency,
        String currency,
        Double rate,
        LocalDateTime timestamp
) {
}
