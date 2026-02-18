package allo.bank.strategy;

import allo.bank.config.AppProperties;
import allo.bank.dto.LatestRatesResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class LatestIDRRatesFetcher implements IDRDataFetcher {

  private final WebClient webClient;
  private final AppProperties appProperties;

  public LatestIDRRatesFetcher(WebClient webClient, AppProperties appProperties) {
    this.webClient = webClient;
    this.appProperties = appProperties;
  }

  @Override
  public Object fetchData() {
    LatestRatesResponse response = webClient.get()
        .uri("/latest?base=IDR")
        .retrieve()
        .bodyToMono(LatestRatesResponse.class)
        .block();

    if (response == null || response.getRates() == null) {
      throw new RuntimeException("Failed to fetch latest IDR rates");
    }

    return transformWithSpread(response);
  }

  private Map<String, Object> transformWithSpread(LatestRatesResponse response) {
    Map<String, Object> result = new HashMap<>();
    result.put("base", response.getBase());
    result.put("date", response.getDate());
    result.put("rates", response.getRates());

    double spreadFactor = calculateSpreadFactor(appProperties.getGithubUsername());

    Double usdRate = response.getRates().get("USD");
    if (usdRate != null && usdRate > 0) {
      double usdBuySpreadIdr = (1.0 / usdRate) * (1.0 + spreadFactor);
      result.put("USD_BuySpread_IDR", usdBuySpreadIdr);
      result.put("spread_factor", spreadFactor);
      result.put("github_username", appProperties.getGithubUsername());
    }

    return result;
  }

  private double calculateSpreadFactor(String username) {
    if (username == null || username.isEmpty()) {
      return 0.0;
    }

    String lowerUsername = username.toLowerCase();
    int sum = 0;
    for (char c : lowerUsername.toCharArray()) {
      sum += (int) c;
    }

    return (sum % 1000) / 100000.0;
  }

  @Override
  public String getResourceType() {
    return "latest_idr_rates";
  }
}
