package com.epam.component;

import com.epam.integration.workload.TrainerWorkloadJmsClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.spring.CucumberContextConfiguration;
import io.cucumber.spring.ScenarioScope;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

@CucumberContextConfiguration
@SpringBootTest(properties = {
        "JWT_SECRET=Z3ltLWNybS10ZXN0LXNlY3JldC1rZXktMDEyMzQ1Njc4OQ=="
})
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {

    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @MockitoBean
    private TrainerWorkloadJmsClient workloadJmsClient;

    @TestConfiguration
    static class ComponentTestBeans {

        @Bean
        ApiClient createApiClient(MockMvc mockMvc, ObjectMapper objectMapper) {
            return new ApiClient(mockMvc, objectMapper);
        }

        @Bean
        @ScenarioScope
        ApiContext createApiContext() {
            return new ApiContext();
        }
    }
}
