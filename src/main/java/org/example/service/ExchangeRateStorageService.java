package org.example.service;

import org.example.model.ExchangeRateEvent;
import org.example.model.ExchangeRateEventDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ExchangeRateStorageService {
    private static final Logger log = LoggerFactory.getLogger(ExchangeRateStorageService.class);
    private static final DateTimeFormatter ID_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final ElasticsearchOperations elasticsearchOperations;

    public ExchangeRateStorageService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public void store(ExchangeRateEvent event) {
        ExchangeRateEventDocument document = new ExchangeRateEventDocument();
        document.setId(buildId(event));
        document.setBaseCurrency(event.baseCurrency());
        document.setCurrency(event.currency().toUpperCase(Locale.ROOT));
        document.setRate(event.rate());
        document.setTimestamp(event.timestamp());
        try {
            elasticsearchOperations.save(document);
        } catch (Exception exception) {
            log.error("Failed to index exchange rate event in Elasticsearch", exception);
        }
    }

    public List<ExchangeRateEventDocument> findByCurrency(String currency) {
        try {
            NativeQuery query = NativeQuery.builder()
                    .withQuery(q -> q.term(t -> t.field("currency").value(currency.toUpperCase(Locale.ROOT))))
                    .withPageable(PageRequest.of(0, 100))
                    .build();

            List<ExchangeRateEventDocument> documents = new ArrayList<>();
            for (SearchHit<ExchangeRateEventDocument> hit : elasticsearchOperations.search(query, ExchangeRateEventDocument.class)) {
                documents.add(hit.getContent());
            }
            return documents;
        } catch (Exception exception) {
            log.error("Failed to query Elasticsearch for currency {}", currency, exception);
            return List.of();
        }
    }

    private String buildId(ExchangeRateEvent event) {
        return event.baseCurrency()
                + "-"
                + event.currency().toUpperCase(Locale.ROOT)
                + "-"
                + event.timestamp().format(ID_FORMATTER);
    }
}
