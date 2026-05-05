package org.example.model;

import java.time.LocalDateTime;
import java.util.Map;

public class ExchangeRate {
    private String baseCurrency;
    private Map<String, Double> rates;
    private LocalDateTime timestamp;

    public String getBaseCurrency() { return baseCurrency; }
    public void setBaseCurrency(String baseCurrency) { this.baseCurrency = baseCurrency; }
    public Map<String, Double> getRates() { return rates; }
    public void setRates(Map<String, Double> rates) { this.rates = rates; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}