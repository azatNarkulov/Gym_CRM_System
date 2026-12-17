package com.epam.workload.component;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.autoconfigure.jms.activemq.ActiveMQConnectionFactoryCustomizer;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.activemq.ActiveMQContainer;
import org.testcontainers.containers.MongoDBContainer;

@CucumberContextConfiguration
@SpringBootTest(properties = {
        "JWT_SECRET=" + TestJwt.SECRET,
        "spring.jms.template.receive-timeout=10s"
})
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {

    @ServiceConnection
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0");

    @ServiceConnection
    static final ActiveMQContainer ACTIVEMQ = new ActiveMQContainer("apache/activemq-classic:6.2.0");

    static {
        MONGO.start();
        ACTIVEMQ.start();
    }

    @TestConfiguration
    static class ComponentTestBeans {

        @Bean
        ActiveMQConnectionFactoryCustomizer sendFailedMessagesStraightToDeadLetterQueue() {
            return connectionFactory -> connectionFactory.getRedeliveryPolicy().setMaximumRedeliveries(0);
        }
    }
}
