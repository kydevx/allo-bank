package allo.bank.runner;

import allo.bank.service.FinanceDataService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializationRunner implements ApplicationRunner {

  private final FinanceDataService financeDataService;

  public DataInitializationRunner(FinanceDataService financeDataService) {
    this.financeDataService = financeDataService;
  }

  @Override
  public void run(ApplicationArguments args) {
    System.out.println("Starting data initialization from Frankfurter API...");

    try {
      financeDataService.loadAllData();
      System.out.println("Data initialization completed successfully!");
    } catch (Exception e) {
      System.err.println("Failed to initialize data: " + e.getMessage());
      throw new RuntimeException("Application startup failed due to data initialization error", e);
    }
  }
}
