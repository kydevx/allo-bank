package allo.bank.strategy;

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

class SupportedCurrenciesFetcherTest {

  @Mock
  private WebClient webClient;

  @Mock
  private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

  @Mock
  private WebClient.ResponseSpec responseSpec;

  private SupportedCurrenciesFetcher fetcher;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    fetcher = new SupportedCurrenciesFetcher(webClient);
  }

  @Test
  void testFetchData_Success() {
    Map<String, String> mockResponse = new HashMap<>();
    mockResponse.put("USD", "United States Dollar");
    mockResponse.put("EUR", "Euro");
    mockResponse.put("IDR", "Indonesian Rupiah");

    when(webClient.get()).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
    when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
    when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(mockResponse));

    Object result = fetcher.fetchData();

    assertNotNull(result);
    assertTrue(result instanceof List);
    @SuppressWarnings("unchecked")
    List<Map<String, String>> resultList = (List<Map<String, String>>) result;
    assertEquals(3, resultList.size());

    Map<String, String> firstCurrency = resultList.get(0);
    assertTrue(firstCurrency.containsKey("code"));
    assertTrue(firstCurrency.containsKey("name"));
  }

  @Test
  void testGetResourceType() {
    assertEquals("supported_currencies", fetcher.getResourceType());
  }
}
