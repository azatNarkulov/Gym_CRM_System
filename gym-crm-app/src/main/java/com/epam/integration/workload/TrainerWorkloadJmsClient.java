package com.epam.integration.workload;

import com.epam.dto.request.WorkloadUpdateRequest;
import com.epam.filter.TransactionIdFilter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class TrainerWorkloadJmsClient implements TrainerWorkloadClient {

    private static final Logger LOG = LoggerFactory.getLogger(TrainerWorkloadJmsClient.class);
    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private final String queue;

    public TrainerWorkloadJmsClient(JmsTemplate jmsTemplate, ObjectMapper objectMapper,
            @Value("${trainer.workload.queue}") String queue) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper.copy()
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS);
        this.queue = queue;
    }

    @Override
    public void updateWorkload(WorkloadUpdateRequest request) {
        String transactionId = MDC.get(TransactionIdFilter.MDC_KEY);
        try {
            String json = objectMapper.writeValueAsString(request);
            jmsTemplate.convertAndSend(queue, json, message -> {
                message.setStringProperty("JMSXGroupID", request.trainerUsername());
                if (transactionId != null) {
                    message.setStringProperty("transactionId", transactionId);
                }
                return message;
            });
            LOG.info("Published workload message: trainer={} action={}", request.trainerUsername(), request.actionType());
        } catch (JsonProcessingException | JmsException e) {
            LOG.error("Unable to publish trainer workload message for trainer={}; main operation will continue",
                    request.trainerUsername(), e);
        }
    }
}
