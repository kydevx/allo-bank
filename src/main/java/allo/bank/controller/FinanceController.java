package allo.bank.controller;

import allo.bank.service.FinanceDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

  private final FinanceDataService financeDataService;

  public FinanceController(FinanceDataService financeDataService) {
    this.financeDataService = financeDataService;
  }

  @GetMapping("/data/{resourceType}")
  public ResponseEntity<Object> getData(@PathVariable String resourceType) {
    try {
      Object data = financeDataService.getData(resourceType);
      return ResponseEntity.ok(data);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(Map.of(
          "error", e.getMessage(),
          "supported_types", new String[] {
              "latest_idr_rates",
              "historical_idr_usd",
              "supported_currencies"
          }));
    } catch (Exception e) {
      return ResponseEntity.internalServerError().body(Map.of(
          "error", "Internal server error",
          "message", e.getMessage()));
    }
  }

  private static class Map {
    public static java.util.Map<String, Object> of(String k1, Object v1, String k2, Object v2) {
      java.util.Map<String, Object> map = new java.util.HashMap<>();
      map.put(k1, v1);
      map.put(k2, v2);
      return map;
    }
  }
}
