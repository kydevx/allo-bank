package allo.bank.integration;

import allo.bank.service.FinanceDataService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DataInitializationIntegrationTest {

  @Autowired
  private FinanceDataService financeDataService;

  @Test
  void testDataIsLoadedAtStartup() {
    Map<String, Object> allData = financeDataService.getAllData();

    assertNotNull(allData);
    assertEquals(3, allData.size());
    assertTrue(allData.containsKey("latest_idr_rates"));
    assertTrue(allData.containsKey("historical_idr_usd"));
    assertTrue(allData.containsKey("supported_currencies"));
  }

  @Test
  void testLatestIDRRatesData() {
    Object data = financeDataService.getData("latest_idr_rates");

    assertNotNull(data);
    assertTrue(data instanceof Map);
    @SuppressWarnings("unchecked")
    Map<String, Object> dataMap = (Map<String, Object>) data;

    assertTrue(dataMap.containsKey("base"));
    assertTrue(dataMap.containsKey("rates"));
    assertTrue(dataMap.containsKey("USD_BuySpread_IDR"));
    assertTrue(dataMap.containsKey("spread_factor"));
  }

  @Test
  void testHistoricalIDRUSDData() {
    Object data = financeDataService.getData("historical_idr_usd");

    assertNotNull(data);
    assertTrue(data instanceof java.util.List);
  }

  @Test
  void testSupportedCurrenciesData() {
    Object data = financeDataService.getData("supported_currencies");

    assertNotNull(data);
    assertTrue(data instanceof java.util.List);
  }

  @Test
  void testInvalidResourceType() {
    assertThrows(IllegalArgumentException.class, () -> {
      financeDataService.getData("invalid_resource");
    });
  }
}
