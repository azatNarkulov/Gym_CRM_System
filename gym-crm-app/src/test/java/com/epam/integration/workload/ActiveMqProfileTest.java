package com.epam.integration.workload;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ActiveMqProfileTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer());

    @Test
    public void shouldUseLocalBrokerByDefault() {
        contextRunner.run(context ->
                assertEquals("tcp://localhost:61616", context.getEnvironment().getProperty("spring.activemq.broker-url")));
    }

    @Test
    public void shouldUseComposeBrokerForDockerProfile() {
        contextRunner.withPropertyValues("spring.profiles.active=docker").run(context ->
                assertEquals("tcp://activemq:61616", context.getEnvironment().getProperty("spring.activemq.broker-url")));
    }

    @Test
    public void shouldAllowBrokerAddressOverride() {
        contextRunner.withPropertyValues("spring.profiles.active=docker", "ACTIVEMQ_BROKER_URL=tcp://example:61616")
                .run(context -> assertEquals("tcp://example:61616",
                        context.getEnvironment().getProperty("spring.activemq.broker-url")));
    }
}
