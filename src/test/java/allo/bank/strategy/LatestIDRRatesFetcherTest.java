package allo.bank.strategy;

import allo.bank.config.AppProperties;
import allo.bank.dto.LatestRatesResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class LatestIDRRatesFetcherTest {

  @Mock
  private WebClient webClient;

  @Mock
  private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

  @Mock
  private WebClient.ResponseSpec responseSpec;

  private AppProperties appProperties;
  private LatestIDRRatesFetcher fetcher;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    appProperties = new AppProperties();
    appProperties.setGithubUsername("testuser");
    fetcher = new LatestIDRRatesFetcher(webClient, appProperties);
  }

  @Test
  void testFetchData_Success() {
    LatestRatesResponse mockResponse = new LatestRatesResponse();
    mockResponse.setBase("IDR");
    mockResponse.setDate("2024-01-15");
    Map<String, Double> rates = new HashMap<>();
    rates.put("USD", 0.000063);
    rates.put("EUR", 0.000058);
    mockResponse.setRates(rates);

    when(webClient.get()).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
    when(responseSpec.bodyToMono(LatestRatesResponse.class)).thenReturn(Mono.just(mockResponse));

    Object result = fetcher.fetchData();

    assertNotNull(result);
    assertTrue(result instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, Object> resultMap = (Map<String, Object>) result;
    assertEquals("IDR", resultMap.get("base"));
    assertEquals("2024-01-15", resultMap.get("date"));
    assertNotNull(resultMap.get("USD_BuySpread_IDR"));
    assertNotNull(resultMap.get("spread_factor"));
  }

  @Test
  void testGetResourceType() {
    assertEquals("latest_idr_rates", fetcher.getResourceType());
  }

  @Test
  void testSpreadFactorCalculation() {
    LatestRatesResponse mockResponse = new LatestRatesResponse();
    mockResponse.setBase("IDR");
    mockResponse.setDate("2024-01-15");
    Map<String, Double> rates = new HashMap<>();
    rates.put("USD", 0.000063);
    mockResponse.setRates(rates);

    when(webClient.get()).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
    when(responseSpec.bodyToMono(LatestRatesResponse.class)).thenReturn(Mono.just(mockResponse));

    Object result1 = fetcher.fetchData();
    Object result2 = fetcher.fetchData();

    @SuppressWarnings("unchecked")
    Map<String, Object> map1 = (Map<String, Object>) result1;
    @SuppressWarnings("unchecked")
    Map<String, Object> map2 = (Map<String, Object>) result2;

    assertEquals(map1.get("spread_factor"), map2.get("spread_factor"));
  }
}
