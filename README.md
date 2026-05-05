# Exchange Proxy - Application temps reel

## Important : migration Spring Boot

Le projet utilise une seule application Spring Boot pour le producer et le consumer.

## Objectif du projet

Exchange Proxy centralise les appels a l'API de taux de change pour eviter que plusieurs equipes interrogent directement le fournisseur.

Le pipeline fait ceci :

1. Un scheduler Spring appelle l'API `https://api.exchangerate-api.com/v4/latest/USD`.
2. Il publie le JSON brut dans Kafka sur le topic `exchange-rates`.
3. Un consumer Spring Kafka lit ce topic.
4. Les donnees sont indexees dans Elasticsearch dans l'index `forex-data`.
5. Kibana permet la visualisation.

## Lancement rapide

```powershell
docker compose up -d
mvn spring-boot:run
```

Endpoints utiles :

- `http://localhost:8080/`
- `http://localhost:8080/actuator/health`
- `http://localhost:5601`
