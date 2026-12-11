package com.epam.component;

import com.epam.integration.workload.TrainerWorkloadJmsClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.spring.CucumberContextConfiguration;
import io.cucumber.spring.ScenarioScope;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@CucumberContextConfiguration
@SpringBootTest(properties = {
        "spring.profiles.active=component-test",
        "spring.datasource.url=jdbc:h2:mem:gym-crm-component;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "JWT_SECRET=Z3ltLWNybS10ZXN0LXNlY3JldC1rZXktMDEyMzQ1Njc4OQ=="
})
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {

    @MockitoBean
    private TrainerWorkloadJmsClient workloadJmsClient;

    @TestConfiguration
    static class ComponentTestBeans {

        @Bean
        ApiClient apiClient(MockMvc mockMvc, ObjectMapper objectMapper) {
            return new ApiClient(mockMvc, objectMapper);
        }

        @Bean
        @ScenarioScope
        ApiContext apiContext() {
            return new ApiContext();
        }
    }
}
