package com.shipmonk.testingday.integrationtest.config;

import com.shipmonk.testingday.config.FixerProperties;
import com.shipmonk.testingday.domain.exchangerates.fixer.FixerClient;
import com.shipmonk.testingday.domain.exchangerates.fixer.HttpFixerClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration
public class IntegrationTestConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:18.3");
    }

    @Bean
    MockRestSupport mockRestSupport() {
        var restClientBuilder = RestClient.builder();
        var mockRestServiceServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        return new MockRestSupport(restClientBuilder, mockRestServiceServer);
    }

    @Bean
    FixerClient fixerClient(MockRestSupport mockRestSupport, FixerProperties fixerProperties) {
        return new HttpFixerClient(mockRestSupport.restClientBuilder().build(), fixerProperties);
    }

    @Bean
    MockRestServiceServer mockRestServiceServer(MockRestSupport mockRestSupport) {
        return mockRestSupport.mockRestServiceServer();
    }

    record MockRestSupport(
        RestClient.Builder restClientBuilder,
        MockRestServiceServer mockRestServiceServer
    ) {
    }
}
