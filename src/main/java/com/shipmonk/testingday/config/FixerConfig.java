package com.shipmonk.testingday.config;

import com.shipmonk.testingday.domain.exchangerates.fixer.DummyFixerClient;
import com.shipmonk.testingday.domain.exchangerates.fixer.FixerClient;
import com.shipmonk.testingday.domain.exchangerates.fixer.HttpFixerClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(FixerProperties.class)
public class FixerConfig {

    @Bean
    @ConditionalOnProperty(prefix = "fixer", name = "enabled", havingValue = "true")
    public RestClient fixerRestClient(FixerProperties fixerProperties) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setReadTimeout(fixerProperties.readTimeout());
        requestFactory.setConnectTimeout(fixerProperties.connectionTimeout());

        return RestClient.builder()
            .requestFactory(requestFactory)
            .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
            .build();
    }

    @Bean
    @ConditionalOnProperty(prefix = "fixer", name = "enabled", havingValue = "true")
    public FixerClient httpFixerClient(RestClient restClient, FixerProperties fixerProperties) {
        return new HttpFixerClient(restClient, fixerProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "fixer", name = "enabled", havingValue = "false")
    public FixerClient dummyFixerClient() {
        return new DummyFixerClient();
    }

}
