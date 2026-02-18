package allo.bank.config;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class WebClientFactoryBean implements FactoryBean<WebClient> {

  private final FrankfurterApiProperties properties;

  public WebClientFactoryBean(FrankfurterApiProperties properties) {
    this.properties = properties;
  }

  @Override
  public WebClient getObject() {
    return WebClient.builder()
        .baseUrl(properties.getBaseUrl())
        .defaultHeader("Accept", "application/json")
        .codecs(configurer -> configurer
            .defaultCodecs()
            .maxInMemorySize(1024 * 1024))
        .build();
  }

  @Override
  public Class<?> getObjectType() {
    return WebClient.class;
  }

  @Override
  public boolean isSingleton() {
    return true;
  }
}
