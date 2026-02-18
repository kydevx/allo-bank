package allo.bank.strategy;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class SupportedCurrenciesFetcher implements IDRDataFetcher {

  private final WebClient webClient;

  public SupportedCurrenciesFetcher(WebClient webClient) {
    this.webClient = webClient;
  }

  @Override
  public Object fetchData() {
    @SuppressWarnings("unchecked")
    Map<String, String> response = webClient.get()
        .uri("/currencies")
        .retrieve()
        .bodyToMono(Map.class)
        .block();

    if (response == null) {
      throw new RuntimeException("Failed to fetch supported currencies");
    }

    return transformToList(response);
  }

  private List<Map<String, String>> transformToList(Map<String, String> currencies) {
    List<Map<String, String>> result = new ArrayList<>();

    currencies.forEach((code, name) -> {
      Map<String, String> entry = new HashMap<>();
      entry.put("code", code);
      entry.put("name", name);
      result.add(entry);
    });

    return result;
  }

  @Override
  public String getResourceType() {
    return "supported_currencies";
  }
}
