package com.epam.workload.component;

import com.epam.workload.repository.TrainerSummaryRepository;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@CucumberContextConfiguration
@SpringBootTest(properties = {
        "JWT_SECRET=" + TestJwt.SECRET,
        "spring.jms.listener.auto-startup=false",
        "management.health.jms.enabled=false",
        "management.health.mongo.enabled=false",
        "spring.data.mongodb.auto-index-creation=false"
})
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {

    @MockitoBean
    private TrainerSummaryRepository repository;
}
