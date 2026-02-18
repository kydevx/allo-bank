package allo.bank.strategy;

import allo.bank.dto.HistoricalRatesResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class HistoricalIDRUSDFetcherTest {

  @Mock
  private WebClient webClient;

  @Mock
  private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

  @Mock
  private WebClient.ResponseSpec responseSpec;

  private HistoricalIDRUSDFetcher fetcher;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    fetcher = new HistoricalIDRUSDFetcher(webClient);
  }

  @Test
  void testFetchData_Success() {
    HistoricalRatesResponse mockResponse = new HistoricalRatesResponse();
    mockResponse.setBase("IDR");
    mockResponse.setStart_date("2024-01-01");
    mockResponse.setEnd_date("2024-01-05");

    Map<String, Map<String, Double>> rates = new HashMap<>();
    Map<String, Double> day1Rates = new HashMap<>();
    day1Rates.put("USD", 0.000063);
    rates.put("2024-01-01", day1Rates);

    Map<String, Double> day2Rates = new HashMap<>();
    day2Rates.put("USD", 0.000064);
    rates.put("2024-01-02", day2Rates);

    mockResponse.setRates(rates);

    when(webClient.get()).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
    when(responseSpec.bodyToMono(HistoricalRatesResponse.class)).thenReturn(Mono.just(mockResponse));

    Object result = fetcher.fetchData();

    assertNotNull(result);
    assertTrue(result instanceof List);
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> resultList = (List<Map<String, Object>>) result;
    assertEquals(2, resultList.size());
  }

  @Test
  void testGetResourceType() {
    assertEquals("historical_idr_usd", fetcher.getResourceType());
  }
}
