package com.epam.workload.messaging;

import jakarta.jms.ConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jms.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;

@Configuration
public class WorkloadJmsConfiguration {

    @Bean
    public DefaultJmsListenerContainerFactory workloadListenerContainerFactory(
            DefaultJmsListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            @Value("${trainer.workload.consumer-concurrency:2-10}") String concurrency) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        configurer.configure(factory, connectionFactory);

        String[] values = concurrency.split("-", 2);
        int consumers = Integer.parseInt(values[0].trim());
        factory.setConcurrency(consumers + "-" + (values.length == 2 ? values[1].trim() : values[0].trim()));
        return factory;
    }
}

