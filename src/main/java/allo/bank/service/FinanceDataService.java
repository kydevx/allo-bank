package allo.bank.service;

import allo.bank.strategy.IDRDataFetcher;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FinanceDataService {

  private final Map<String, IDRDataFetcher> fetcherMap;
  private final Map<String, Object> dataStore = new ConcurrentHashMap<>();

  public FinanceDataService(List<IDRDataFetcher> fetchers) {
    Map<String, IDRDataFetcher> tempMap = new HashMap<>();
    for (IDRDataFetcher fetcher : fetchers) {
      tempMap.put(fetcher.getResourceType(), fetcher);
    }
    this.fetcherMap = Collections.unmodifiableMap(tempMap);
  }

  public void loadAllData() {
    fetcherMap.forEach((resourceType, fetcher) -> {
      try {
        Object data = fetcher.fetchData();
        dataStore.put(resourceType, data);
      } catch (Exception e) {
        throw new RuntimeException("Failed to load data for resource: " + resourceType, e);
      }
    });
  }

  public Object getData(String resourceType) {
    if (!dataStore.containsKey(resourceType)) {
      throw new IllegalArgumentException("Unsupported resource type: " + resourceType);
    }
    return dataStore.get(resourceType);
  }

  public Map<String, Object> getAllData() {
    return Collections.unmodifiableMap(dataStore);
  }
}
