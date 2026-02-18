package allo.bank.strategy;

import allo.bank.dto.HistoricalRatesResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class HistoricalIDRUSDFetcher implements IDRDataFetcher {

  private final WebClient webClient;

  public HistoricalIDRUSDFetcher(WebClient webClient) {
    this.webClient = webClient;
  }

  @Override
  public Object fetchData() {
    HistoricalRatesResponse response = webClient.get()
        .uri("/2024-01-01..2024-01-05?from=IDR&to=USD")
        .retrieve()
        .bodyToMono(HistoricalRatesResponse.class)
        .block();

    if (response == null) {
      throw new RuntimeException("Failed to fetch historical IDR to USD rates");
    }

    return transformToList(response);
  }

  private List<Map<String, Object>> transformToList(HistoricalRatesResponse response) {
    List<Map<String, Object>> result = new ArrayList<>();

    if (response.getRates() != null) {
      response.getRates().forEach((date, rates) -> {
        Map<String, Object> entry = new HashMap<>();
        entry.put("date", date);
        entry.put("base", response.getBase());
        entry.put("rates", rates);
        result.add(entry);
      });
    }

    return result;
  }

  @Override
  public String getResourceType() {
    return "historical_idr_usd";
  }
}
